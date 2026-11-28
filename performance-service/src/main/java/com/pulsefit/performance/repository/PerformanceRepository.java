package com.pulsefit.performance.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pulsefit.performance.entity.Performance;

public interface PerformanceRepository
        extends JpaRepository<Performance, Long> {

    List<Performance> findByUserId(Long userId);

    List<Performance> findByTrainerId(Long trainerId);
}