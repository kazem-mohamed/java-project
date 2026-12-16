package com.library.member;

import java.time.LocalDate;

public record MemberResponse(Long id, String name, String email, LocalDate joinedOn) {
    public static MemberResponse from(Member member) { return new MemberResponse(member.getId(), member.getName(), member.getEmail(), member.getJoinedOn()); }
}
