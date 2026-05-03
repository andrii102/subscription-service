package dre.subscriptionservice.controller;

import dre.subscriptionservice.dto.PaginatedResponse;
import dre.subscriptionservice.dto.membership.CreateMembershipPlanRequest;
import dre.subscriptionservice.dto.membership.MembershipPlanDTO;
import dre.subscriptionservice.dto.membership.UpdateMembershipPlanRequest;
import dre.subscriptionservice.service.MembershipPlanService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/membership-plans")
@RequiredArgsConstructor
public class MembershipPlanController {

    private final MembershipPlanService membershipPlanService;

    @PostMapping
    public ResponseEntity<MembershipPlanDTO> createMembershipPlan(@Valid @RequestBody CreateMembershipPlanRequest request) {
        MembershipPlanDTO responseBody = membershipPlanService.createMembershipPlan(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseBody);
    }

    @GetMapping
    public ResponseEntity<PaginatedResponse<MembershipPlanDTO>> getAllMembershipPlans(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "price") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortOrder) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortOrder.equalsIgnoreCase("ASC") ? Sort.Direction.ASC : Sort.Direction.DESC, sortBy));

        Page<MembershipPlanDTO> planPage = membershipPlanService.getAllMembershipPlans(pageable);
        PaginatedResponse<MembershipPlanDTO> response = PaginatedResponse.<MembershipPlanDTO>builder()
                .content(planPage.getContent())
                .pageNumber(planPage.getNumber())
                .pageSize(planPage.getSize())
                .totalElements(planPage.getTotalElements())
                .totalPages(planPage.getTotalPages())
                .last(planPage.isLast())
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MembershipPlanDTO> getMembershipPlanById(
            @PathVariable @Positive(message = "Membership plan ID must be a positive number") Long id) {
        MembershipPlanDTO responseBody = membershipPlanService.getMembershipPlanById(id);
        return ResponseEntity.ok(responseBody);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MembershipPlanDTO> updateMembershipPlan(
            @PathVariable @Positive(message = "Membership plan ID must be a positive number") Long id,
            @Valid @RequestBody UpdateMembershipPlanRequest request) {
        MembershipPlanDTO updatedPlan = membershipPlanService.updateMembershipPlan(id, request);
        return ResponseEntity.ok(updatedPlan);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMembershipPlan(
            @PathVariable @Positive(message = "Membership plan ID must be a positive number") Long id) {
        membershipPlanService.deleteMembershipPlan(id);
        return ResponseEntity.noContent().build();
    }
}
