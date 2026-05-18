package com.hepsisepette.odeme.repository;

import com.hepsisepette.odeme.model.Urun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UrunRepository extends JpaRepository<Urun, Integer> {
    List<Urun> findBySaticiId(int saticiId);
    List<Urun> findByUrunAdiContainingIgnoreCase(String urunAdi);
}