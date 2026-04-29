package com.chama.system.controller;

import com.chama.system.entity.Chama;
import com.chama.system.service.ChamaService;
import com.chama.system.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    private final ChamaService chamaService;
    private final TransactionService transactionService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<Chama> chamas = chamaService.getAllChamas();
        model.addAttribute("chamas", chamas);
        model.addAttribute("pendingChamas", chamaService.getPendingChamas());
        model.addAttribute("transactions", transactionService.getAllTransactions());
        return "admin/dashboard";
    }

    @PostMapping("/approve-chama/{id}")
    public String approveChama(@PathVariable Long id) {
        chamaService.approveChama(id);
        return "redirect:/admin/dashboard";
    }
}
