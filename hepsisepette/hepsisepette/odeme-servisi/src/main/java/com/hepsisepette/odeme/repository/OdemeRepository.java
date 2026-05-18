package com.hepsisepette.odeme.repository;

import com.hepsisepette.odeme.model.Odeme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OdemeRepository extends JpaRepository<Odeme, Long> {
    // Şimdilik ekstra bir özel sorguya ihtiyacımız yok, JpaRepository standart kaydetme işlemlerini halleder.
}