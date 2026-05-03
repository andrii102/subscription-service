package dre.subscriptionservice.service.impl;

import dre.subscriptionservice.dto.membership.CreateMembershipPlanRequest;
import dre.subscriptionservice.dto.membership.MembershipPlanDTO;
import dre.subscriptionservice.dto.membership.UpdateMembershipPlanRequest;
import dre.subscriptionservice.exception.EntityNotFound;
import dre.subscriptionservice.model.MembershipPlan;
import dre.subscriptionservice.repository.MembershipPlanRepository;
import dre.subscriptionservice.service.MembershipPlanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class MembershipPlanServiceImpl implements MembershipPlanService {

    private final MembershipPlanRepository planRepository;

    @Override
    public MembershipPlanDTO createMembershipPlan(CreateMembershipPlanRequest request) {
        log.info("Creating new membership plan: {}", request.name());

        if (planRepository.existsByName(request.name())) {
            throw new IllegalArgumentException("Membership plan with this name already exists");
        }

        MembershipPlan plan = MembershipPlan.builder()
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .billingCycleDays(request.billingCycleDays())
                .perks(request.perks())
                .build();

        MembershipPlan savedPlan = planRepository.save(plan);
        log.info("Membership plan created successfully with ID: {}", savedPlan.getId());

        return mapToDTO(savedPlan);
    }

    @Override
    @Transactional(readOnly = true)
    public MembershipPlanDTO getMembershipPlanById(Long id) {
        log.info("Retrieving membership plan with id: {}", id);
        MembershipPlan plan = planRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Membership plan not found with ID: {}", id);
                    return new EntityNotFound("Membership plan not found");
                });
        return mapToDTO(plan);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MembershipPlanDTO> getAllMembershipPlans(Pageable pageable) {
        log.info("Retrieving all membership plans");
        return planRepository.findAll(pageable)
                .map(this::mapToDTO);
    }

    @Override
    public MembershipPlanDTO updateMembershipPlan(Long id, UpdateMembershipPlanRequest request) {
        log.info("Updating membership plan with ID: {}", id);
        MembershipPlan plan = planRepository.findById(id)
                .orElseThrow(() -> new EntityNotFound("Membership plan not found"));

        if (request.name() != null && !request.name().equals(plan.getName())) {
            if (planRepository.existsByName(request.name())) {
                throw new IllegalArgumentException("Membership plan with this name already exists");
            }
            plan.setName(request.name());
        }
        if (request.description() != null) {
            plan.setDescription(request.description());
        }
        if (request.price() != null) {
            plan.setPrice(request.price());
        }
        if (request.perks() != null) {
            plan.setPerks(request.perks());
        }
        plan.setBillingCycleDays(request.billingCycleDays());

        MembershipPlan updatedPlan = planRepository.save(plan);
        log.info("Membership plan updated successfully with ID: {}", id);
        return mapToDTO(updatedPlan);
    }

    @Override
    public void deleteMembershipPlan(Long id) {
        log.info("Deleting membership plan with ID: {}", id);
        if (!planRepository.existsById(id)) {
            log.warn("Membership plan not found with ID: {}", id);
            throw new EntityNotFound("Membership plan not found");
        }
        planRepository.deleteById(id);
        log.info("Membership plan deleted successfully with ID: {}", id);
    }

    private MembershipPlanDTO mapToDTO(MembershipPlan plan) {
        return MembershipPlanDTO.builder()
                .id(plan.getId())
                .name(plan.getName())
                .description(plan.getDescription())
                .price(plan.getPrice())
                .billingCycleDays(plan.getBillingCycleDays())
                .perks(plan.getPerks())
                .build();
    }
}
