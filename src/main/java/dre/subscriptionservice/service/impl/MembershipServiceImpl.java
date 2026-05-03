package dre.subscriptionservice.service.impl;

import dre.subscriptionservice.client.BillingServiceClient;
import dre.subscriptionservice.client.UserServiceClient;
import dre.subscriptionservice.dto.CreateInvoiceRequest;
import dre.subscriptionservice.dto.InvoiceDTO;
import dre.subscriptionservice.dto.InvoiceStatus;
import dre.subscriptionservice.dto.UserDTO;
import dre.subscriptionservice.dto.membership.CreateMembershipResponse;
import dre.subscriptionservice.dto.membership.MembershipDTO;
import dre.subscriptionservice.exception.EntityNotFound;
import dre.subscriptionservice.model.Membership;
import dre.subscriptionservice.model.MembershipPlan;
import dre.subscriptionservice.model.MembershipStatus;
import dre.subscriptionservice.repository.MembershipPlanRepository;
import dre.subscriptionservice.repository.MembershipRepository;
import dre.subscriptionservice.service.MembershipService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class MembershipServiceImpl implements MembershipService {

    private final MembershipRepository membershipRepository;
    private final UserServiceClient userServiceClient;
    private final MembershipPlanRepository planRepository;
    private final BillingServiceClient billingServiceClient;

    @Override
    public CreateMembershipResponse createMembership(Long userId, Long planId) {
        log.info("Creating membership for user ID: {} with plan ID: {}", userId, planId);

        // Call UserServiceClient to validate user exists
        log.info("Calling UserServiceClient to validate user with ID: {}", userId);
        UserDTO user = userServiceClient.getUserById(userId);
        log.info("USER RETRIEVED: {}", user);
        if (user == null) {
            log.info("User not found with ID: {}", userId);
            throw new EntityNotFound("User not found");
        }

        log.info("Looking for membership plan with ID: {}", planId);
        MembershipPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new EntityNotFound("Membership plan not found"));

        Membership membership = Membership.builder()
                .userId(userId)
                .plan(plan)
                .status(MembershipStatus.ACTIVE)
                .startDate(LocalDateTime.now())
                .endDate(LocalDateTime.now().plusDays(plan.getBillingCycleDays()))
                .autoRenew(true)
                .build();

        log.info("Saving membership for user ID: {} with plan ID: {}", userId, planId);
        Membership savedMembership = membershipRepository.save(membership);
        log.info("Membership created successfully with ID: {}", savedMembership.getId());

        CreateInvoiceRequest invoiceRequest = CreateInvoiceRequest.builder()
                .membershipId(membership.getId())
                .userId(userId)
                .subTotal(plan.getPrice())
                .totalAmount(plan.getPrice())
                .dueDate(LocalDateTime.now().plusDays(7))
                .status(InvoiceStatus.UNPAID)
                .paidDate(null)
                .description("DEFAULT INVOICE")
                .discount(BigDecimal.ZERO)
                .build();
        InvoiceDTO invoice = billingServiceClient.createInvoice(invoiceRequest);

        return CreateMembershipResponse.builder()
                .id(savedMembership.getId())
                .userId(savedMembership.getUserId())
                .membershipPlanId(savedMembership.getPlan().getId())
                .invoiceId(invoice.id())
                .status(savedMembership.getStatus())
                .startDate(savedMembership.getStartDate())
                .endDate(savedMembership.getEndDate())
                .autoRenew(savedMembership.isAutoRenew())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public MembershipDTO getMembershipById(Long membershipId) {
        log.info("Retrieving membership with ID: {}", membershipId);
        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> {
                    log.warn("Membership not found with ID: {}", membershipId);
                    return new EntityNotFound("Membership not found");
                });

        return mapToDTO(membership);
    }

    @Override
    public void cancelMembership(Long membershipId) {
        log.info("Cancelling membership with ID: {}", membershipId);
        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new EntityNotFound("Membership not found"));

        membership.setStatus(MembershipStatus.CANCELED);
        membership.setEndDate(LocalDateTime.now());
        membershipRepository.save(membership);
        log.info("Membership cancelled successfully");
    }

    @Override
    @Transactional(readOnly = true)
    public String getMembershipStatus(Long membershipId) {
        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new EntityNotFound("Membership not found"));
        return membership.getStatus().name();
    }

    @Override
    public MembershipDTO changeMembershipPlan(Long membershipId, Long newPlanId) {
        log.info("Updating membership {} with new plan {}", membershipId, newPlanId);
        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new EntityNotFound("Membership not found"));

        MembershipPlan newPlan = planRepository.findById(newPlanId)
                .orElseThrow(() -> new EntityNotFound("Membership plan not found"));

        membership.setPlan(newPlan);
        Membership updatedMembership = membershipRepository.save(membership);
        log.info("Membership plan updated successfully");
        return mapToDTO(updatedMembership);
    }

    @Override
    public void deleteMembership(Long membershipId) {
        log.info("Deleting membership with ID: {}", membershipId);
        if (!membershipRepository.existsById(membershipId)) {
            log.warn("Membership not found with ID: {}", membershipId);
            throw new EntityNotFound("Membership not found");
        }
        membershipRepository.deleteById(membershipId);
        log.info("Membership deleted successfully with ID: {}", membershipId);
    }

    private MembershipDTO mapToDTO(Membership membership) {
        return MembershipDTO.builder()
                .id(membership.getId())
                .userId(membership.getUserId())
                .membershipPlanId(membership.getPlan().getId())
                .status(membership.getStatus())
                .startDate(membership.getStartDate())
                .endDate(membership.getEndDate())
                .autoRenew(membership.isAutoRenew())
                .build();
    }
}
