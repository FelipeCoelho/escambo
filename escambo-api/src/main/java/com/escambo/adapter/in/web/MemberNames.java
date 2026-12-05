package com.escambo.adapter.in.web;

import com.escambo.application.port.in.IdentityUseCase;
import com.escambo.application.port.in.IdentityUseCase.PublicProfile;
import com.escambo.domain.shared.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Resolve nome e reputação para as respostas, com cache por requisição. */
@Component
@RequiredArgsConstructor
public class MemberNames {

    private static final PublicProfile UNAVAILABLE =
            new PublicProfile("", "Membro indisponível", "", List.of(), 0, 0);

    private final IdentityUseCase identity;

    public Lookup lookup() {
        return new Lookup(new HashMap<>());
    }

    public final class Lookup {

        private final Map<String, PublicProfile> cache;

        private Lookup(Map<String, PublicProfile> cache) {
            this.cache = cache;
        }

        public PublicProfile of(String memberId) {
            return cache.computeIfAbsent(memberId, id -> {
                try {
                    return identity.publicProfile(id);
                } catch (ResourceNotFoundException suspendedOrRemoved) {
                    return UNAVAILABLE;
                }
            });
        }
    }
}
