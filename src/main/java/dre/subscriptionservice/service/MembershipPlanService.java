package dre.subscriptionservice.service;

import dre.subscriptionservice.dto.membership.CreateMembershipPlanRequest;
import dre.subscriptionservice.dto.membership.MembershipPlanDTO;
import dre.subscriptionservice.dto.membership.UpdateMembershipPlanRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MembershipPlanService {
    MembershipPlanDTO createMembershipPlan(CreateMembershipPlanRequest request);

    MembershipPlanDTO getMembershipPlanById(Long id);

    Page<MembershipPlanDTO> getAllMembershipPlans(Pageable pageable);

    MembershipPlanDTO updateMembershipPlan(Long id, UpdateMembershipPlanRequest request);

    void deleteMembershipPlan(Long id);
}
