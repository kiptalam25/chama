package com.chama.system.repository;

import com.chama.system.entity.Chama;
import com.chama.system.enums.ChamaStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChamaRepository extends JpaRepository<Chama, Long> {
    List<Chama> findByStatus(ChamaStatus status);
}
