package dre.subscriptionservice.controller;

import dre.subscriptionservice.dto.membership.CreateMembershipRequest;
import dre.subscriptionservice.dto.membership.CreateMembershipResponse;
import dre.subscriptionservice.dto.membership.MembershipDTO;
import dre.subscriptionservice.model.MembershipStatus;
import dre.subscriptionservice.service.MembershipService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/memberships")
@RequiredArgsConstructor
public class MembershipController {

    private final MembershipService membershipService;

    @PostMapping
    public ResponseEntity<CreateMembershipResponse> createMembership(@Valid @RequestBody CreateMembershipRequest request) {
        CreateMembershipResponse responseBody = membershipService.createMembership(request.userId(), request.planId());
        return ResponseEntity.status(HttpStatus.CREATED).body(responseBody);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MembershipDTO> getMembershipById(
            @PathVariable @Positive(message = "Membership ID must be a positive number") Long id) {
        MembershipDTO membership = membershipService.getMembershipById(id);
        return ResponseEntity.ok(membership);
    }

    @PatchMapping("/{id}/plan/{planId}")
    public ResponseEntity<MembershipDTO> changeMembershipPlan(
            @PathVariable @Positive(message = "Membership ID must be a positive number") Long id,
            @PathVariable @Positive(message = "Plan ID must be a positive number") Long planId) {
        MembershipDTO updatedMembership = membershipService.changeMembershipPlan(id, planId);
        return ResponseEntity.ok(updatedMembership);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MembershipDTO> setMembershipStatus(
            @PathVariable @Positive(message = "Membership ID must be a positive number") Long id, @RequestParam MembershipStatus status) {
        MembershipDTO canceledMembership = membershipService.setMembershipStatus(id, status);
        return ResponseEntity.ok(canceledMembership);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<MembershipDTO> setAutoRenew(
            @PathVariable @Positive(message = "Membership ID must be a positive number") Long id, @RequestParam boolean autoRenew) {
        MembershipDTO updatedMembership = membershipService.setAutoRenew(id, autoRenew);
        return ResponseEntity.ok(updatedMembership);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelMembership(
            @PathVariable @Positive(message = "Membership ID must be a positive number") Long id) {
        membershipService.cancelMembership(id);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMembership(
            @PathVariable @Positive(message = "Membership ID must be a positive number") Long id) {
        membershipService.deleteMembership(id);
        return ResponseEntity.noContent().build();
    }

}
