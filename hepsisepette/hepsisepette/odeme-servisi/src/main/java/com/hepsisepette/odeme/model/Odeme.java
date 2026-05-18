package com.hepsisepette.odeme.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "odemeler")
public class Odeme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String kartSahibi;
    private String kartNumarasi;
    private double tutar;
    private String durum; // BAŞARILI veya BAŞARISIZ

    private LocalDateTime islemTarihi = LocalDateTime.now();
}