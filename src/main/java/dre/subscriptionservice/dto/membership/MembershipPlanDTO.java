package dre.subscriptionservice.dto.membership;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record MembershipPlanDTO (
        Long id,
        String name,
        String description,
        BigDecimal price,
        int billingCycleDays,
        String perks
)
{ }
