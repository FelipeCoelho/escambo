package com.escambo.application.port.in;

import com.escambo.domain.member.Member;
import com.escambo.domain.member.Role;

import java.util.List;

public interface IdentityUseCase {

    Session register(RegisterCommand command);

    Session login(String email, String password);

    Member me(String memberId);

    Member updateProfile(String memberId, ProfileCommand command);

    PublicProfile publicProfile(String memberId);

    void ensureAdmin(String email, String password, String name, Role role);

    record RegisterCommand(String email, String password, String name, String phone, String neighborhood,
                           List<String> skills) {
    }

    record ProfileCommand(String name, String phone, String neighborhood, List<String> skills) {
    }

    record Session(String accessToken, long expiresInSeconds, Member member) {
    }

    record PublicProfile(String id, String name, String neighborhood, List<String> skills, double averageRating,
                         int reviewCount) {
    }
}
