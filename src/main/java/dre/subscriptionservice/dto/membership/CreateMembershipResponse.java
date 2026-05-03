package dre.subscriptionservice.dto.membership;

import dre.subscriptionservice.model.MembershipStatus;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record CreateMembershipResponse(
        Long id,
        Long userId,
        Long membershipPlanId,
        Long invoiceId,
        MembershipStatus status,
        LocalDateTime startDate,
        LocalDateTime endDate,
        boolean autoRenew
) {
}
