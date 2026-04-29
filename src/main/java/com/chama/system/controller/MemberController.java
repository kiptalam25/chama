package com.chama.system.controller;

import com.chama.system.entity.*;
import com.chama.system.repository.SavingsRepository;
import com.chama.system.repository.UserRepository;
import com.chama.system.service.LoanService;
import com.chama.system.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/member")
@RequiredArgsConstructor
public class MemberController {
    private final UserRepository userRepository;
    private final TransactionService transactionService;
    private final LoanService loanService;
    private final SavingsRepository savingsRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByUsername(auth.getName()).orElseThrow();
        
        Savings savings = savingsRepository.findByUserId(user.getId()).orElse(new Savings());
        List<Transaction> transactions = transactionService.getTransactionsByUser(user.getId());
        List<Loan> loans = loanService.getLoansByUser(user.getId());
        List<User> otherMembers = userRepository.findByChamaId(user.getChama().getId());
        otherMembers.removeIf(m -> m.getId().equals(user.getId()));

        model.addAttribute("user", user);
        model.addAttribute("savings", savings);
        model.addAttribute("transactions", transactions);
        model.addAttribute("loans", loans);
        model.addAttribute("otherMembers", otherMembers);
        return "member/dashboard";
    }

    @PostMapping("/deposit")
    public String deposit(@RequestParam BigDecimal amount, @RequestParam String reference, @RequestParam(defaultValue = "false") boolean isCash) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByUsername(auth.getName()).orElseThrow();
        transactionService.deposit(user.getId(), amount, reference, isCash);
        return "redirect:/member/dashboard";
    }

    @PostMapping("/stk-push")
    public String stkPush(@RequestParam BigDecimal amount, @RequestParam String phoneNumber) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByUsername(auth.getName()).orElseThrow();
        transactionService.simulateStkPush(user.getId(), amount, phoneNumber);
        return "redirect:/member/dashboard?stk_success";
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestParam BigDecimal amount) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByUsername(auth.getName()).orElseThrow();
        transactionService.withdraw(user.getId(), amount);
        return "redirect:/member/dashboard";
    }

    @PostMapping("/transfer")
    public String transfer(@RequestParam Long recipientId, @RequestParam BigDecimal amount) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByUsername(auth.getName()).orElseThrow();
        transactionService.transfer(user.getId(), recipientId, amount);
        return "redirect:/member/dashboard";
    }

    @PostMapping("/apply-loan")
    public String applyLoan(@RequestParam BigDecimal amount, @RequestParam String purpose) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByUsername(auth.getName()).orElseThrow();
        loanService.applyForLoan(user.getId(), amount, purpose);
        return "redirect:/member/dashboard";
    }

    @PostMapping("/repay-loan/{id}")
    public String repayLoan(@PathVariable Long id, @RequestParam BigDecimal amount) {
        loanService.repayLoan(id, amount);
        return "redirect:/member/dashboard";
    }
}
