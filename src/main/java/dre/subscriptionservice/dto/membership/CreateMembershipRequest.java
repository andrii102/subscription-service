package dre.subscriptionservice.dto.membership;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateMembershipRequest(
        @NotNull(message = "User ID cannot be null")
        @Positive(message = "User ID must be a positive number")
        Long userId,

        @NotNull(message = "Plan ID cannot be null")
        @Positive(message = "Plan ID must be a positive number")
        Long planId
) {
}
