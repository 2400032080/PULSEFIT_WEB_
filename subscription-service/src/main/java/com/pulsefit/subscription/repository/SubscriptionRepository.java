package com.pulsefit.subscription.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.pulsefit.subscription.entity.Subscription;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

}
