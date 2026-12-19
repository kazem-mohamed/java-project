package com.library.member;
import com.library.loan.LoanResponse;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/members")
public class MemberController {
    private final MemberService service;
    public MemberController(MemberService service) { this.service = service; }
    @GetMapping public List<MemberResponse> all() { return service.all(); }
    @GetMapping("/{id}") public MemberResponse one(@PathVariable Long id) { return service.one(id); }
    @GetMapping("/{id}/loans") public List<LoanResponse> loans(@PathVariable Long id) { return service.loans(id); }
    @PostMapping public ResponseEntity<MemberResponse> create(@Valid @RequestBody MemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }
    @PutMapping("/{id}") public MemberResponse update(@PathVariable Long id, @Valid @RequestBody MemberRequest request) { return service.update(id, request); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().header("X-Message", "Member deleted successfully").build();
    }
}
