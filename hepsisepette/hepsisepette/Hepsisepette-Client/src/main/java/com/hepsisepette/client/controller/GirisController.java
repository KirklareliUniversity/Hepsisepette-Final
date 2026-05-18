package com.hepsisepette.client.controller;

import com.hepsisepette.client.service.ApiService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class GirisController {

    @FXML private TextField emailField;
    @FXML private PasswordField sifreField;
    @FXML private RadioButton radioMusteri;
    @FXML private RadioButton radioKurumsal;
    @FXML private Label hataMesajiLabel;

    // Giriş yapan kullanıcının mailini hafızada tutar (Müşteri veya Satıcı)
    public static String aktifKullaniciMail = "";

    @FXML
    public void girisYapTiklandi(ActionEvent event) {
        String email = emailField.getText();
        String sifre = sifreField.getText();

        if (email.isEmpty() || sifre.isEmpty()) {
            hataMesajiLabel.setText("Lütfen e-posta ve şifrenizi giriniz!");
            return;
        }

        hataMesajiLabel.setText("Sunucuya bağlanılıyor...");

        try {
            // 1. Spring Boot'a göndereceğimiz JSON paketi hazırlıyoruz
            String jsonIstek = String.format("{\"email\":\"%s\", \"sifre\":\"%s\"}", email, sifre);

            // 2. ApiService ile arka uca (Odeme Servisi'ne) POST isteği atıyoruz
            String sunucuCevabi = ApiService.post("http://localhost:8082/api/auth/login", jsonIstek);

            // 3. Gelen cevaba göre kapıları açıyoruz (YENİ DİNAMİK SİSTEM)
            if (sunucuCevabi != null && sunucuCevabi.startsWith("MUSTERI") && radioMusteri.isSelected()) {
                aktifKullaniciMail = email;

                // Gelen mesajı (Örn: "MUSTERI:2") ikiye bölüp ID'yi çekiyoruz
                String[] parcalar = sunucuCevabi.split(":");
                UserSession.aktifKullaniciId = Integer.parseInt(parcalar[1]);

                ekranDegistir(event, "/view/musteri_sepet.fxml", "Hepsisepette - Müşteri Sepeti");
            }
            else if (sunucuCevabi != null && sunucuCevabi.startsWith("KURUMSAL") && radioKurumsal.isSelected()) {
                aktifKullaniciMail = email;

                // Kurumsallar için de ID kaydı yapıyoruz
                String[] parcalar = sunucuCevabi.split(":");
                UserSession.aktifKullaniciId = Integer.parseInt(parcalar[1]);

                ekranDegistir(event, "/view/kurumsal.fxml", "Hepsisepette - Satıcı Paneli");
            }
            else if (sunucuCevabi != null && sunucuCevabi.equals("HATA")) {
                hataMesajiLabel.setText("Hatalı e-posta veya şifre!");
            }
            else {
                hataMesajiLabel.setText("Giriş türünüz (Müşteri/Kurumsal) uyuşmuyor!");
            }

        } catch (Exception e) {
            e.printStackTrace();
            hataMesajiLabel.setText("Sunucuya ulaşılamadı! Servislerin çalıştığından emin olun.");
        }
        hataMesajiLabel.setText("Sunucuya bağlanılıyor...");

        try {
            // 1. Spring Boot'a göndereceğimiz JSON paketini hazırlıyoruz
            String jsonIstek = String.format("{\"email\":\"%s\", \"sifre\":\"%s\"}", email, sifre);

            // 2. ApiService ile arka uca (Odeme Servisi'ne) POST isteği atıyoruz
            String sunucuCevabi = ApiService.post("http://localhost:8082/api/auth/login", jsonIstek);

            // 3. Gelen cevaba göre kapıları açıyoruz
            if (sunucuCevabi.equals("MUSTERI") && radioMusteri.isSelected()) {
                aktifKullaniciMail = email; // YENİ: Müşterinin kimliğini hafızaya aldık
                ekranDegistir(event, "/view/musteri_sepet.fxml", "Hepsisepette - Müşteri Sepeti");
            }
            else if (sunucuCevabi.equals("KURUMSAL") && radioKurumsal.isSelected()) {
                aktifKullaniciMail = email;
                ekranDegistir(event, "/view/kurumsal.fxml", "Hepsisepette - Satıcı Paneli");
            }
            else if (sunucuCevabi.equals("HATA")) {
                hataMesajiLabel.setText("Hatalı e-posta veya şifre!");
            }
            else {
                hataMesajiLabel.setText("Giriş türünüz (Müşteri/Kurumsal) uyuşmuyor!");
            }

        } catch (Exception e) {
            e.printStackTrace();
            hataMesajiLabel.setText("Sunucuya ulaşılamadı! Servislerin çalıştığından emin olun.");
        }
    }

    @FXML
    public void kayitOlSayfasinaGit(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/kayit.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Hepsisepette - Kayıt Ol");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // SAYFALAR ARASI GEÇİŞİ SAĞLAYAN MOTOR METOD
    private void ekranDegistir(ActionEvent event, String fxmlYolu, String baslik) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlYolu));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle(baslik);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            hataMesajiLabel.setText("Ekran yüklenirken bir hata oluştu!");
        }
    }


}