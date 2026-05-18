package com.hepsisepette.odeme.model;

import jakarta.persistence.*;

@Entity
@Table(name = "kullanicilar") // ARTIK 'users' DEĞİL 'kullanicilar' TABLOSUNA BAKIYOR
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String email;

    private String sifre;

    private String rol;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSifre() { return sifre; }
    public void setSifre(String sifre) { this.sifre = sifre; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    private double bakiye;

    public double getBakiye() { return bakiye; }

    public void setBakiye(double bakiye) { this.bakiye = bakiye;}
}