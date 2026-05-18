package com.hepsisepette.sepet.repository;

import com.hepsisepette.sepet.model.SepetItem;
import org.springframework.data.cassandra.repository.AllowFiltering;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SepetRepository extends CassandraRepository<SepetItem, UUID> {

    // Cassandra'da Primary Key olmayan bir sütuna göre arama yaparken @AllowFiltering şart.
    @AllowFiltering
    List<SepetItem> findByKullaniciId(int kullaniciId);
}