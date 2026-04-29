package com.chama.system.controller;

import com.chama.system.entity.User;
import com.chama.system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {
    private final UserRepository userRepository;

    @GetMapping("/dashboard")
    public String dashboard() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByUsername(auth.getName()).orElseThrow();

        if (user.getRoles().stream().anyMatch(r -> r.getName().equals("ROLE_ADMIN"))) {
            return "redirect:/admin/dashboard";
        } else if (user.getRoles().stream().anyMatch(r -> r.getName().equals("ROLE_CHAMA_ADMIN"))) {
            return "redirect:/chama-admin/dashboard";
        } else {
            return "redirect:/member/dashboard";
        }
    }
}
