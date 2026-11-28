
package com.pulsefit.performance.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.pulsefit.performance.entity.Performance;
import com.pulsefit.performance.repository.PerformanceRepository;

@RestController
@RequestMapping("/performance")
public class PerformanceController {

    @Autowired
    private PerformanceRepository repository;

    @PostMapping
    public Performance addPerformance(
            @RequestBody Performance performance) {

        return repository.save(performance);
    }

    @GetMapping
    public List<Performance> getAllPerformance() {
        return repository.findAll();
    }

    // Get performance by ID
    @GetMapping("/{id}")
    public ResponseEntity<Performance> getPerformanceById(
            @PathVariable Long id) {

        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public List<Performance> getUserPerformance(
            @PathVariable Long userId) {

        return repository.findByUserId(userId);
    }

    @GetMapping("/trainer/{trainerId}")
    public List<Performance> getTrainerPerformance(
            @PathVariable Long trainerId) {

        return repository.findByTrainerId(trainerId);
    }

    @PutMapping("/{id}")
    public Performance updatePerformance(
            @PathVariable Long id,
            @RequestBody Performance updatedPerformance) {

        Performance existing =
                repository.findById(id).orElse(null);

        if (existing == null) {
            return null;
        }

        existing.setUserId(updatedPerformance.getUserId());
        existing.setTrainerId(updatedPerformance.getTrainerId());
        existing.setDate(updatedPerformance.getDate());
        existing.setWeight(updatedPerformance.getWeight());
        existing.setWorkout(updatedPerformance.getWorkout());
        existing.setCalories(updatedPerformance.getCalories());
        existing.setNotes(updatedPerformance.getNotes());

        return repository.save(existing);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePerformance(
            @PathVariable Long id) {

        if (!repository.existsById(id)) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Performance record not found");
        }

        repository.deleteById(id);

        return ResponseEntity.ok("Performance record deleted");
    }
}
