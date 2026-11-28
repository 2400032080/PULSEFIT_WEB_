package com.pulsefit.subscription.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.pulsefit.subscription.entity.Subscription;
import com.pulsefit.subscription.repository.SubscriptionRepository;

@RestController
@RequestMapping("/subscriptions")
public class SubscriptionController {

    @Autowired
    private SubscriptionRepository repository;

    @PostMapping
    public Subscription addSubscription(@RequestBody Subscription subscription) {
        return repository.save(subscription);
    }

    @GetMapping
    public List<Subscription> getAllSubscriptions() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Subscription getSubscription(@PathVariable Long id) {
        return repository.findById(id).orElse(null);
    }

    @PutMapping("/{id}")
    public Subscription updateSubscription(
            @PathVariable Long id,
            @RequestBody Subscription subscription) {

        Subscription existing = repository.findById(id).orElse(null);

        if (existing != null) {
            existing.setMemberId(subscription.getMemberId());
            existing.setPlan(subscription.getPlan());
            existing.setStartDate(subscription.getStartDate());
            existing.setEndDate(subscription.getEndDate());
            existing.setStatus(subscription.getStatus());

            return repository.save(existing);
        }

        return null;
    }
    @DeleteMapping("/{id}")
    public String deleteSubscription(@PathVariable Long id) {
        repository.deleteById(id);
        return "Subscription deleted successfully";
    }
}