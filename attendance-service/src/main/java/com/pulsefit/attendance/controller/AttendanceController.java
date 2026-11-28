package com.pulsefit.attendance.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import com.pulsefit.attendance.client.MemberClient;

import org.springframework.web.bind.annotation.*;

import com.pulsefit.attendance.entity.Attendance;
import com.pulsefit.attendance.repository.AttendanceRepository;

@RestController
@RequestMapping("/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceRepository repository;
    
    @Autowired
    private MemberClient memberClient;
    
    @GetMapping("/member/{memberId}")
    public Object getMember(@PathVariable Long memberId) {
        return memberClient.getMemberById(memberId);
    }

    @PostMapping
    public Attendance addAttendance(@RequestBody Attendance attendance) {
        return repository.save(attendance);
    }

    @GetMapping
    public List<Attendance> getAllAttendance() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Attendance getAttendance(@PathVariable Long id) {
        return repository.findById(id).orElse(null);
    }

    @PutMapping("/{id}")
    public Attendance updateAttendance(
            @PathVariable Long id,
            @RequestBody Attendance attendance) {

        Attendance existing = repository.findById(id).orElse(null);

        if (existing != null) {
            existing.setMemberId(attendance.getMemberId());
            existing.setDate(attendance.getDate());
            existing.setStatus(attendance.getStatus());

            return repository.save(existing);
        }

        return null;
    }

    @DeleteMapping("/{id}")
    public String deleteAttendance(@PathVariable Long id) {
        repository.deleteById(id);
        return "Attendance deleted successfully";
    }
    
}