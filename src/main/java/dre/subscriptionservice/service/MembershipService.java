package dre.subscriptionservice.service;

import dre.subscriptionservice.dto.membership.CreateMembershipResponse;
import dre.subscriptionservice.dto.membership.MembershipDTO;

public interface MembershipService {
        CreateMembershipResponse createMembership(Long userId, Long planId);
        MembershipDTO getMembershipById(Long membershipId);
        void cancelMembership(Long membershipId);
        MembershipDTO changeMembershipPlan(Long membershipId, Long newPlanId);
        String getMembershipStatus(Long membershipId);
        void deleteMembership(Long membershipId);
}
