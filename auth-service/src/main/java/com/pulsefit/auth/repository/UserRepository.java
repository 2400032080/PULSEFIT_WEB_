package com.pulsefit.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pulsefit.auth.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    User findByEmail(String email);

}