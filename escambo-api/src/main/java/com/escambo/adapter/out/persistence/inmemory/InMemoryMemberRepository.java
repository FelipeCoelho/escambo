package com.escambo.adapter.out.persistence.inmemory;

import com.escambo.application.port.out.MemberRepository;
import com.escambo.domain.member.EmailAddress;
import com.escambo.domain.member.Member;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Profile("inmemory")
public class InMemoryMemberRepository implements MemberRepository {

    private final Map<String, Member> store = new ConcurrentHashMap<>();

    @Override
    public Optional<Member> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<Member> findByEmail(EmailAddress email) {
        return store.values().stream().filter(member -> member.email().equals(email)).findFirst();
    }

    @Override
    public Member save(Member member) {
        store.put(member.id(), member);
        return member;
    }

    @Override
    public long count() {
        return store.size();
    }
}
