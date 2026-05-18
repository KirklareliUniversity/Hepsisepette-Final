package com.hepsisepette.odeme.repository;

import com.hepsisepette.odeme.model.BakiyeHareket;
import org.springframework.data.cassandra.repository.CassandraRepository;
import java.util.UUID;
import java.util.List;

public interface BakiyeHareketRepository extends CassandraRepository<BakiyeHareket, UUID> {

    // Müşterinin hesap özetini getiren sihirli metot
    List<BakiyeHareket> findByMusteriId(int musteriId);
}