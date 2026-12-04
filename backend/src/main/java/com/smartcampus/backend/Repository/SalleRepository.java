package com.smartcampus.backend.Repository;

import com.smartcampus.backend.entity.Salle;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalleRepository extends JpaRepository<Salle, Long> {
    boolean existsByCode(String code);
}