package com.hepsisepette.sepet.model;

import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Table("sepet_items")
public class SepetItem {

    @PrimaryKey("sepet_id")
    private UUID sepetId;

    @Column("kullanici_id")
    private int kullaniciId;

    @Column("urun_adi")
    private String urunAdi;

    private BigDecimal fiyat;

    private int adet;

    // Getter ve Setter'lar
    public UUID getSepetId() { return sepetId; }
    public void setSepetId(UUID sepetId) { this.sepetId = sepetId; }
    public int getKullaniciId() { return kullaniciId; }
    public void setKullaniciId(int kullaniciId) { this.kullaniciId = kullaniciId; }
    public String getUrunAdi() { return urunAdi; }
    public void setUrunAdi(String urunAdi) { this.urunAdi = urunAdi; }
    public BigDecimal getFiyat() { return fiyat; }
    public void setFiyat(BigDecimal fiyat) { this.fiyat = fiyat; }
    public int getAdet() { return adet; }
    public void setAdet(int adet) { this.adet = adet; }
}