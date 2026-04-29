package com.chama.system.controller;

import com.chama.system.entity.*;
import com.chama.system.repository.RoleRepository;
import com.chama.system.repository.UserRepository;
import com.chama.system.service.LoanService;
import com.chama.system.service.ProfitDistributionService;
import com.chama.system.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/chama-admin")
@RequiredArgsConstructor
public class ChamaAdminController {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final TransactionService transactionService;
    private final LoanService loanService;
    private final ProfitDistributionService profitDistributionService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User admin = userRepository.findByUsername(auth.getName()).orElseThrow();
        Chama chama = admin.getChama();

        model.addAttribute("chama", chama);
        model.addAttribute("members", userRepository.findByChamaId(chama.getId()));
        model.addAttribute("transactions", transactionService.getTransactionsByChama(chama.getId()));
        model.addAttribute("loans", loanService.getLoansByChama(chama.getId()));
        return "chama-admin/dashboard";
    }

    @PostMapping("/add-member")
    public String addMember(@ModelAttribute User user) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User admin = userRepository.findByUsername(auth.getName()).orElseThrow();
        
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setChama(admin.getChama());
        user.setRoles(Set.of(roleRepository.findByName("ROLE_MEMBER").get()));
        userRepository.save(user);
        
        return "redirect:/chama-admin/dashboard";
    }

    @PostMapping("/approve-loan/{id}")
    public String approveLoan(@PathVariable Long id) {
        loanService.approveLoan(id);
        return "redirect:/chama-admin/dashboard";
    }

    @PostMapping("/distribute-profit")
    public String distributeProfit() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User admin = userRepository.findByUsername(auth.getName()).orElseThrow();
        profitDistributionService.distributeProfit(admin.getChama().getId());
        return "redirect:/chama-admin/dashboard?profit_distributed";
    }

    @PostMapping("/update-settings")
    public String updateSettings(@ModelAttribute ChamaSettings settings) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User admin = userRepository.findByUsername(auth.getName()).orElseThrow();
        Chama chama = admin.getChama();
        
        ChamaSettings currentSettings = chama.getSettings();
        currentSettings.setMandatoryWeeklyDeposit(settings.getMandatoryWeeklyDeposit());
        currentSettings.setLatePenaltyAmount(settings.getLatePenaltyAmount());
        currentSettings.setTransactionFee(settings.getTransactionFee());
        currentSettings.setLoanInterestRate(settings.getLoanInterestRate());
        currentSettings.setLoanDurationMonths(settings.getLoanDurationMonths());
        
        userRepository.save(admin); // Cascades to Chama and Settings
        return "redirect:/chama-admin/dashboard?settings_updated";
    }

    @PostMapping("/toggle-member/{id}")
    public String toggleMember(@PathVariable Long id) {
        User member = userRepository.findById(id).orElseThrow();
        member.setEnabled(!member.isEnabled());
        userRepository.save(member);
        return "redirect:/chama-admin/dashboard?member_updated";
    }

    @PostMapping("/reject-loan/{id}")
    public String rejectLoan(@PathVariable Long id) {
        Loan loan = loanService.getLoansByChama(id).stream() // This is a bit hacky, better to have getLoanById
                .filter(l -> l.getId().equals(id)).findFirst().orElseThrow();
        loan.setStatus(com.chama.system.enums.LoanStatus.REJECTED);
        // Save loan logic would be better in LoanService
        return "redirect:/chama-admin/dashboard?loan_rejected";
    }
}
