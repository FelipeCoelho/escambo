package com.escambo.adapter.out.persistence.mongo;

import com.escambo.application.port.out.MemberRepository;
import com.escambo.domain.member.EmailAddress;
import com.escambo.domain.member.Member;
import com.escambo.domain.shared.ConflictException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Profile("!inmemory")
@RequiredArgsConstructor
class MongoMemberRepositoryAdapter implements MemberRepository {

    private final MemberMongoRepository repository;

    @Override
    public Optional<Member> findById(String id) {
        return repository.findById(id).map(MemberDocument::toDomain);
    }

    @Override
    public Optional<Member> findByEmail(EmailAddress email) {
        return repository.findByEmail(email.value()).map(MemberDocument::toDomain);
    }

    @Override
    public Member save(Member member) {
        try {
            return repository.save(MemberDocument.from(member)).toDomain();
        } catch (DuplicateKeyException duplicate) {
            throw new ConflictException("E-mail já cadastrado");
        }
    }

    @Override
    public long count() {
        return repository.count();
    }
}
