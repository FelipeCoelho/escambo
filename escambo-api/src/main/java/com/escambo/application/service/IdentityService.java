package com.escambo.application.service;

import com.escambo.application.port.in.IdentityUseCase;
import com.escambo.application.port.out.MemberRepository;
import com.escambo.application.port.out.PasswordHasher;
import com.escambo.application.port.out.ReviewRepository;
import com.escambo.application.port.out.TokenIssuer;
import com.escambo.domain.member.EmailAddress;
import com.escambo.domain.member.Member;
import com.escambo.domain.member.MemberStatus;
import com.escambo.domain.member.PasswordPolicy;
import com.escambo.domain.member.Role;
import com.escambo.domain.shared.AuthenticationFailedException;
import com.escambo.domain.shared.BusinessRuleException;
import com.escambo.domain.shared.ConflictException;
import com.escambo.domain.shared.Guards;
import com.escambo.domain.shared.Ids;
import com.escambo.domain.shared.ResourceNotFoundException;
import com.escambo.domain.trade.Review;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class IdentityService implements IdentityUseCase {

    private final MemberRepository members;
    private final ReviewRepository reviews;
    private final PasswordHasher passwordHasher;
    private final TokenIssuer tokenIssuer;
    private final Clock clock;

    @Override
    public Session register(RegisterCommand command) {
        var email = new EmailAddress(command.email());
        var password = PasswordPolicy.requireStrong(command.password());
        members.findByEmail(email).ifPresent(existing -> {
            throw new ConflictException("E-mail já cadastrado");
        });
        var member = members.save(new Member(Ids.newId(), email, passwordHasher.hash(password),
                Guards.requireText(command.name(), 60, "Nome"), command.phone(),
                Guards.requireText(command.neighborhood(), 60, "Bairro"), cleanSkills(command.skills()),
                Role.MEMBER, MemberStatus.ACTIVE, clock.instant()));
        return sessionFor(member);
    }

    @Override
    public Session login(String email, String password) {
        return parseEmail(email)
                .flatMap(members::findByEmail)
                .filter(Member::isActive)
                .filter(member -> passwordHasher.matches(password, member.passwordHash()))
                .map(this::sessionFor)
                .orElseThrow(AuthenticationFailedException::new);
    }

    @Override
    public Member me(String memberId) {
        return members.findById(memberId).orElseThrow(() -> new ResourceNotFoundException("Membro"));
    }

    @Override
    public Member updateProfile(String memberId, ProfileCommand command) {
        var updated = me(memberId).withProfile(Guards.requireText(command.name(), 60, "Nome"), command.phone(),
                Guards.requireText(command.neighborhood(), 60, "Bairro"), cleanSkills(command.skills()));
        return members.save(updated);
    }

    @Override
    public PublicProfile publicProfile(String memberId) {
        var member = members.findById(memberId)
                .filter(Member::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Membro"));
        var received = reviews.findByTarget(memberId);
        var average = received.stream().mapToInt(Review::rating).average().orElse(0);
        return new PublicProfile(member.id(), member.name(), member.neighborhood(), member.skills(),
                Math.round(average * 10) / 10.0, received.size());
    }

    @Override
    public void ensureAdmin(String email, String password, String name, Role role) {
        Optional.of(new EmailAddress(email))
                .filter(address -> members.findByEmail(address).isEmpty())
                .ifPresent(address -> members.save(new Member(Ids.newId(), address,
                        passwordHasher.hash(PasswordPolicy.requireStrong(password)), name, null, "Administração",
                        List.of(), role, MemberStatus.ACTIVE, clock.instant())));
    }

    private Session sessionFor(Member member) {
        var token = tokenIssuer.issue(member);
        return new Session(token.value(), token.expiresInSeconds(), member);
    }

    private static Optional<EmailAddress> parseEmail(String rawEmail) {
        try {
            return Optional.of(new EmailAddress(rawEmail));
        } catch (BusinessRuleException invalidFormat) {
            return Optional.empty();
        }
    }

    private static List<String> cleanSkills(List<String> skills) {
        return Optional.ofNullable(skills).orElse(List.of()).stream()
                .map(String::trim)
                .filter(skill -> !skill.isEmpty())
                .distinct()
                .limit(15)
                .toList();
    }
}
