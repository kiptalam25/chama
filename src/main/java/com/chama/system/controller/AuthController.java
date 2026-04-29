package com.chama.system.controller;

import com.chama.system.entity.Chama;
import com.chama.system.entity.User;
import com.chama.system.repository.RoleRepository;
import com.chama.system.repository.UserRepository;
import com.chama.system.service.ChamaService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Set;

@Controller
@RequiredArgsConstructor
public class AuthController {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final ChamaService chamaService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("chama", new Chama());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user, @ModelAttribute Chama chama) {
        // Register Chama first
        Chama savedChama = chamaService.registerChama(chama);
        
        // Register User as Chama Admin
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setChama(savedChama);
        user.setRoles(Set.of(roleRepository.findByName("ROLE_CHAMA_ADMIN").get()));
        userRepository.save(user);
        
        return "redirect:/login?registered";
    }
}
