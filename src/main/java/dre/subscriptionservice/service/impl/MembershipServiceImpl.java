package dre.subscriptionservice.service.impl;

import dre.subscriptionservice.client.BillingServiceClient;
import dre.subscriptionservice.client.UserServiceClient;
import dre.subscriptionservice.dto.CreateInvoiceRequest;
import dre.subscriptionservice.dto.InvoiceDTO;
import dre.subscriptionservice.dto.InvoiceStatus;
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
        var user = userServiceClient.getUserById(userId);
        if (user == null) {
            throw new EntityNotFound("User not found");
        }

        MembershipPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new EntityNotFound("Membership plan not found"));

        Membership membership = Membership.builder()
                .userId(userId)
                .plan(plan)
                .status(MembershipStatus.INACTIVE)
                .startDate(LocalDateTime.now())
                .endDate(LocalDateTime.now().plusDays(plan.getBillingCycleDays()))
                .autoRenew(true)
                .build();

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
    @Transactional
    public MembershipDTO getMembershipById(Long membershipId) {
        log.info("Retrieving membership with ID: {}", membershipId);
        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> {
                    log.warn("Membership not found with ID: {}", membershipId);
                    return new EntityNotFound("Membership not found");
                });

        // Auto-renew membership if it has expired and autoRenew is enabled
        if (membership.isAutoRenew() &&
            membership.getStatus() == MembershipStatus.ACTIVE &&
            membership.getEndDate() != null &&
            membership.getEndDate().isBefore(LocalDateTime.now())) {
            log.info("Auto-renewing membership with ID: {}", membershipId);
            renewMembership(membership);
            membershipRepository.save(membership);
        }

        return mapToDTO(membership);
    }

    @Override
    public MembershipDTO cancelMembership(Long membershipId) {
        log.info("Cancelling membership with ID: {}", membershipId);
        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new EntityNotFound("Membership not found"));

        membership.setStatus(MembershipStatus.CANCELED);
        membership.setEndDate(LocalDateTime.now());
        membershipRepository.save(membership);
        log.info("Membership cancelled successfully");
        return mapToDTO(membership);
    }

    @Override
    public MembershipDTO setMembershipStatus(Long membershipId, MembershipStatus status) {
        log.info("Setting membership status to {} for membership ID: {}", status, membershipId);
        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new EntityNotFound("Membership not found"));

        membership.setStatus(status);
        Membership updatedMembership = membershipRepository.save(membership);
        log.info("Membership status updated successfully to {}", status);
        return mapToDTO(updatedMembership);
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

    @Override
    public MembershipDTO setAutoRenew(Long membershipId, boolean autoRenew) {
         Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new EntityNotFound("Membership not found"));
        membership.setAutoRenew(autoRenew);
        return mapToDTO(membership);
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

    private void renewMembership(Membership membership) {
        log.info("Processing auto-renewal for membership ID: {}", membership.getId());

        // Calculate new dates
        LocalDateTime newStartDate = LocalDateTime.now();
        LocalDateTime newEndDate = newStartDate.plusDays(membership.getPlan().getBillingCycleDays());

        // Update membership dates
        membership.setStartDate(newStartDate);
        membership.setEndDate(newEndDate);

        // Create invoice for renewal
        CreateInvoiceRequest invoiceRequest = CreateInvoiceRequest.builder()
                .membershipId(membership.getId())
                .userId(membership.getUserId())
                .subTotal(membership.getPlan().getPrice())
                .totalAmount(membership.getPlan().getPrice())
                .dueDate(LocalDateTime.now().plusDays(7))
                .status(InvoiceStatus.UNPAID)
                .paidDate(null)
                .description("AUTO-RENEWAL INVOICE")
                .discount(BigDecimal.ZERO)
                .build();

        try {
            InvoiceDTO invoice = billingServiceClient.createInvoice(invoiceRequest);
            log.info("Renewal invoice created successfully with ID: {} for membership ID: {}", invoice.id(), membership.getId());
        } catch (Exception e) {
            log.error("Failed to create renewal invoice for membership ID: {}", membership.getId(), e);
            throw new RuntimeException("Failed to create renewal invoice", e);
        }
    }
}
