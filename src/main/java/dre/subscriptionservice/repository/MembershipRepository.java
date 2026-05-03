package dre.subscriptionservice.repository;

import dre.subscriptionservice.model.Membership;
import dre.subscriptionservice.model.MembershipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MembershipRepository extends JpaRepository<Membership, Long> {
    List<Membership> findByUserId(Long userId);
    List<Membership> findByUserIdAndStatus(Long userId, MembershipStatus status);
    Optional<Membership> findByUserIdAndPlanId(Long userId, Long planId);
}
