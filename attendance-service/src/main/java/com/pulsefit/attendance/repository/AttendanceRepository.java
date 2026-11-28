package com.pulsefit.attendance.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.pulsefit.attendance.entity.Attendance;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

}