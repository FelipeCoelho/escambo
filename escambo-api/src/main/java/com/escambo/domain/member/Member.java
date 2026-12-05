package com.escambo.domain.member;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Membro da rede: pode oferecer e contratar. Começa com saldo 0 (resumo, item 2). */
public record Member(
        String id,
        EmailAddress email,
        String passwordHash,
        String name,
        String phone,
        String neighborhood,
        List<String> skills,
        Role role,
        MemberStatus status,
        Instant createdAt) {

    public Member {
        skills = List.copyOf(Optional.ofNullable(skills).orElse(List.of()));
    }

    public boolean isActive() {
        return status == MemberStatus.ACTIVE;
    }

    public Member withProfile(String newName, String newPhone, String newNeighborhood, List<String> newSkills) {
        return new Member(id, email, passwordHash, newName, newPhone, newNeighborhood, newSkills, role, status,
                createdAt);
    }

    public Member withStatus(MemberStatus newStatus) {
        return new Member(id, email, passwordHash, name, phone, neighborhood, skills, role, newStatus, createdAt);
    }
}
