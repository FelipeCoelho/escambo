package com.escambo.adapter.in.web.identity;

import com.escambo.application.port.in.IdentityUseCase.PublicProfile;
import com.escambo.application.port.in.IdentityUseCase.Session;
import com.escambo.domain.member.Member;
import com.escambo.domain.member.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class IdentityDtos {

    private IdentityDtos() {
    }

    public record RegisterRequest(@NotBlank @Email String email, @NotBlank @Size(min = 10, max = 128) String password,
                                  @NotBlank @Size(max = 60) String name, @Size(max = 20) String phone,
                                  @NotBlank @Size(max = 60) String neighborhood,
                                  @Size(max = 15) List<@NotBlank @Size(max = 40) String> skills) {
    }

    public record LoginRequest(@NotBlank String email, @NotBlank String password) {
    }

    public record ProfileRequest(@NotBlank @Size(max = 60) String name, @Size(max = 20) String phone,
                                 @NotBlank @Size(max = 60) String neighborhood,
                                 @Size(max = 15) List<@NotBlank @Size(max = 40) String> skills) {
    }

    public record MeResponse(String id, String email, String name, String phone, String neighborhood,
                             List<String> skills, Role role) {

        static MeResponse from(Member member) {
            return new MeResponse(member.id(), member.email().value(), member.name(), member.phone(),
                    member.neighborhood(), member.skills(), member.role());
        }
    }

    public record SessionResponse(String accessToken, String tokenType, long expiresIn, MeResponse member) {

        static SessionResponse from(Session session) {
            return new SessionResponse(session.accessToken(), "Bearer", session.expiresInSeconds(),
                    MeResponse.from(session.member()));
        }
    }

    /** Perfil público: sem e-mail e sem telefone (RN15). */
    public record PublicProfileResponse(String id, String name, String neighborhood, List<String> skills,
                                        double averageRating, int reviewCount) {

        static PublicProfileResponse from(PublicProfile profile) {
            return new PublicProfileResponse(profile.id(), profile.name(), profile.neighborhood(), profile.skills(),
                    profile.averageRating(), profile.reviewCount());
        }
    }
}
