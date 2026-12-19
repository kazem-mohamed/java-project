package com.library.member;
import com.library.common.ConflictException;
import com.library.common.NotFoundException;
import com.library.loan.LoanRepository;
import com.library.loan.LoanResponse;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @Transactional
public class MemberService {
    private final MemberRepository members;
    private final LoanRepository loans;
    public MemberService(MemberRepository members, LoanRepository loans) { this.members = members; this.loans = loans; }
    @Transactional(readOnly = true) public List<MemberResponse> all() { return members.findAll().stream().map(MemberResponse::from).toList(); }
    @Transactional(readOnly = true) public MemberResponse one(Long id) { return MemberResponse.from(find(id)); }
    @Transactional(readOnly = true) public List<LoanResponse> loans(Long id) {
        find(id);
        return loans.findByMemberId(id).stream().map(LoanResponse::from).toList();
    }
    public MemberResponse create(MemberRequest request) {
        return MemberResponse.from(members.save(new Member(request.name(), request.email(), request.joinedOn())));
    }
    public MemberResponse update(Long id, MemberRequest request) {
        Member member = find(id);
        member.update(request.name(), request.email(), request.joinedOn());
        return MemberResponse.from(member);
    }
    public void delete(Long id) {
        Member member = find(id);
        if (loans.existsByMemberId(id)) throw new ConflictException("Cannot delete this member because one or more loans still reference them.");
        try { members.delete(member); members.flush(); }
        catch (DataIntegrityViolationException ex) { throw new ConflictException("Cannot delete this member because one or more loans still reference them."); }
    }
    public Member find(Long id) { return members.findById(id).orElseThrow(() -> new NotFoundException("Member", id)); }
}
