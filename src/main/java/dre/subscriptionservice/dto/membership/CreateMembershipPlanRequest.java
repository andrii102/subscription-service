package dre.subscriptionservice.dto.membership;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateMembershipPlanRequest (
        @NotBlank(message = "Plan name cannot be blank")
        @Size(min = 2, max = 100, message = "Plan name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Description cannot be blank")
        @Size(min = 10, max = 500, message = "Description must be between 10 and 500 characters")
        String description,

        @NotNull(message = "Price cannot be null")
        @DecimalMin(value = "0.01", message = "Price must be greater than 0")
        BigDecimal price,

        @Positive(message = "Billing cycle days must be a positive number")
        int billingCycleDays,

        @NotBlank(message = "Perks cannot be blank")
        String perks
)
{}
