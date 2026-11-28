
package com.pulsefit.member.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import com.pulsefit.member.entity.Member;
import com.pulsefit.member.repository.MemberRepository;

@RestController
@RequestMapping("/members")
public class MemberController {

    private static final Logger logger =
            LoggerFactory.getLogger(MemberController.class);

    @Value("${server.port}")
    private String serverPort;

    @Autowired
    private MemberRepository repository;

    @PostMapping
    public Member addMember(@RequestBody Member member) {
        return repository.save(member);
    }

    @GetMapping
    public List<Member> getMembers() {

        logger.info("Request handled by Member Service on port: {}",
                serverPort);

        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Member getMember(@PathVariable Long id) {
        return repository.findById(id).orElse(null);
    }

    @PutMapping("/{id}")
    public Member updateMember(
            @PathVariable Long id,
            @RequestBody Member updatedMember) {

        return repository.findById(id)
                .map(member -> {
                    member.setName(updatedMember.getName());
                    member.setEmail(updatedMember.getEmail());
                    member.setPhone(updatedMember.getPhone());
                    return repository.save(member);
                })
                .orElse(null);
    }

    @DeleteMapping("/{id}")
    public String deleteMember(@PathVariable Long id) {
        repository.deleteById(id);
        return "Member deleted successfully";
    }
}
