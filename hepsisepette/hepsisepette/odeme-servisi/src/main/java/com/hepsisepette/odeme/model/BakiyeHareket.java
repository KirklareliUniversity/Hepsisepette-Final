package com.hepsisepette.odeme.model;

import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.cql.Ordering;
import java.util.UUID;
import java.util.Date;
import org.springframework.data.cassandra.core.mapping.Column;

@Table("bakiye_gecmisi")
public class BakiyeHareket {

    // 1. Anahtar: Müşteri ID (Hangi müşterinin hesabı?)
    @PrimaryKeyColumn(name = "musteri_id", type = PrimaryKeyType.PARTITIONED)
    private int musteriId;

    @PrimaryKeyColumn(name = "islem_id", type = PrimaryKeyType.CLUSTERED, ordering = Ordering.DESCENDING)
    private UUID islemId;

    @Column("islem_tipi")
    private String islemTipi;
    private double tutar;
    private Date tarih;

    // Constructor (Yeni kayıt oluştururken kolaylık)
    public BakiyeHareket(int musteriId, String islemTipi, double tutar) {
        this.islemId = UUID.randomUUID();
        this.musteriId = musteriId;
        this.islemTipi = islemTipi;
        this.tutar = tutar;
        this.tarih = new Date();
    }

    // --- GETTER VE SETTER METOTLARI ---
    public UUID getIslemId() { return islemId; }
    public void setIslemId(UUID islemId) { this.islemId = islemId; }

    public int getMusteriId() { return musteriId; }
    public void setMusteriId(int musteriId) { this.musteriId = musteriId; }

    public String getIslemTipi() { return islemTipi; }
    public void setIslemTipi(String islemTipi) { this.islemTipi = islemTipi; }

    public double getTutar() { return tutar; }
    public void setTutar(double tutar) { this.tutar = tutar; }

    public Date getTarih() { return tarih; }
    public void setTarih(Date tarih) { this.tarih = tarih; }
}