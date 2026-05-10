package dre.subscriptionservice.service;

import dre.subscriptionservice.dto.membership.CreateMembershipResponse;
import dre.subscriptionservice.dto.membership.MembershipDTO;
import dre.subscriptionservice.model.MembershipStatus;

public interface MembershipService {
        CreateMembershipResponse createMembership(Long userId, Long planId);
        MembershipDTO getMembershipById(Long membershipId);
        MembershipDTO cancelMembership(Long membershipId);
        MembershipDTO changeMembershipPlan(Long membershipId, Long newPlanId);
        MembershipDTO setMembershipStatus(Long membershipId, MembershipStatus status);
        MembershipDTO setAutoRenew(Long membershipId, boolean autoRenew);
        void deleteMembership(Long membershipId);
}
