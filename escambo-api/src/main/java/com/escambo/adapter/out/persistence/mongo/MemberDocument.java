package com.escambo.adapter.out.persistence.mongo;

import com.escambo.domain.member.EmailAddress;
import com.escambo.domain.member.Member;
import com.escambo.domain.member.MemberStatus;
import com.escambo.domain.member.Role;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document("members")
record MemberDocument(@Id String id, @Indexed(unique = true) String email, String passwordHash, String name,
                      String phone, String neighborhood, List<String> skills, Role role, MemberStatus status,
                      Instant createdAt) {

    static MemberDocument from(Member member) {
        return new MemberDocument(member.id(), member.email().value(), member.passwordHash(), member.name(),
                member.phone(), member.neighborhood(), member.skills(), member.role(), member.status(),
                member.createdAt());
    }

    Member toDomain() {
        return new Member(id, new EmailAddress(email), passwordHash, name, phone, neighborhood, skills, role, status,
                createdAt);
    }
}
