package com.escambo.application.port.out;

import com.escambo.domain.member.EmailAddress;
import com.escambo.domain.member.Member;

import java.util.Optional;

public interface MemberRepository {

    Optional<Member> findById(String id);

    Optional<Member> findByEmail(EmailAddress email);

    Member save(Member member);

    long count();
}
