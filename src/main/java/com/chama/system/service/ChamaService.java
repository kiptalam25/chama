package com.chama.system.service;

import com.chama.system.entity.Chama;
import com.chama.system.entity.ChamaSettings;
import com.chama.system.enums.ChamaStatus;
import com.chama.system.repository.ChamaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChamaService {
    private final ChamaRepository chamaRepository;

    @Transactional
    public Chama registerChama(Chama chama) {
        if (chama.getSettings() == null) {
            chama.setSettings(new ChamaSettings());
        }
        chama.setStatus(ChamaStatus.PENDING);
        return chamaRepository.save(chama);
    }

    @Transactional
    public Chama approveChama(Long chamaId) {
        Chama chama = chamaRepository.findById(chamaId)
                .orElseThrow(() -> new RuntimeException("Chama not found"));
        chama.setStatus(ChamaStatus.APPROVED);
        return chamaRepository.save(chama);
    }

    public List<Chama> getAllChamas() {
        return chamaRepository.findAll();
    }

    public List<Chama> getPendingChamas() {
        return chamaRepository.findByStatus(ChamaStatus.PENDING);
    }

    public Chama getChamaById(Long id) {
        return chamaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chama not found"));
    }
}
