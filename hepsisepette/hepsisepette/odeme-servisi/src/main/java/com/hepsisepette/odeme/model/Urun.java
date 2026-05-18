package com.hepsisepette.odeme.model;

import jakarta.persistence.*;

@Entity
@Table(name = "urunler")
public class Urun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private int saticiId;
    private String urunAdi;
    private String kategori;
    private double fiyat;
    private int stok;

    // Getter ve Setter'lar (Eğer Lombok kullanıyorsan @Data ekleyip bunları silebilirsin)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getSaticiId() { return saticiId; }
    public void setSaticiId(int saticiId) { this.saticiId = saticiId; }
    public String getUrunAdi() { return urunAdi; }
    public void setUrunAdi(String urunAdi) { this.urunAdi = urunAdi; }
    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }
    public double getFiyat() { return fiyat; }
    public void setFiyat(double fiyat) { this.fiyat = fiyat; }
    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }
}