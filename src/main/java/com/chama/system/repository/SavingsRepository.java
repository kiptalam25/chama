package com.chama.system.repository;

import com.chama.system.entity.Savings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SavingsRepository extends JpaRepository<Savings, Long> {
    Optional<Savings> findByUserId(Long userId);
    List<Savings> findByChamaId(Long chamaId);
}
