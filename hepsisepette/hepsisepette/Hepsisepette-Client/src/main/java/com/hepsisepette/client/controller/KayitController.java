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

public class KayitController {

    @FXML private TextField mailField;
    @FXML private PasswordField sifreField;
    @FXML private PasswordField sifreTekrarField;
    @FXML private Label hataLabel;

    // Rol seçimi için radyo butonlar
    @FXML private RadioButton bireyselRadio;
    @FXML private RadioButton kurumsalRadio;
    private ToggleGroup rolGrubu;

    @FXML
    public void initialize() {
        // Radyo butonları aynı gruba ekliyoruz ki ikisi birden seçilemesin
        rolGrubu = new ToggleGroup();
        bireyselRadio.setToggleGroup(rolGrubu);
        kurumsalRadio.setToggleGroup(rolGrubu);
        bireyselRadio.setSelected(true); // Varsayılan olarak Müşteri seçili gelsin
    }

    @FXML
    public void kayitOlTiklandi(ActionEvent event) {
        String mail = mailField.getText().trim();
        String sifre = sifreField.getText();
        String sifreTekrar = sifreTekrarField.getText();

        // 1. Boş Alan Kontrolü
        if (mail.isEmpty() || sifre.isEmpty() || sifreTekrar.isEmpty()) {
            hataGoster("Lütfen tüm alanları doldurun!");
            return;
        }

        // 2. Parola Eşleşme Kontrolü
        if (!sifre.equals(sifreTekrar)) {
            hataGoster("Parolalar uyuşmuyor! Lütfen kontrol edin.");
            return;
        }

        // 3. Rol Seçimi
        String rol = bireyselRadio.isSelected() ? "MUSTERI" : "KURUMSAL";

        try {
            // JSON formatında veriyi hazırlıyoruz
            String jsonVeri = String.format("{\"email\":\"%s\", \"sifre\":\"%s\", \"rol\":\"%s\"}", mail, sifre, rol);

            // Backend'e gönder
            String cevap = ApiService.post("http://localhost:8082/api/auth/kayit", jsonVeri);

            if (cevap != null && cevap.equals("BASARILI")) {
                bilgiGoster("Kayıt Başarılı!", "Aramıza hoş geldiniz. Şimdi giriş yapabilirsiniz.");
                giriseDon(event); // Başarılıysa giriş ekranına at
            } else {
                hataGoster(cevap); // Backend'den gelen hatayı (Mail zaten var vs.) göster
            }

        } catch (Exception e) {
            hataGoster("Sunucuya bağlanılamadı: " + e.getMessage());
        }
    }

    @FXML
    public void giriseDon(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/giris.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Hepsisepette - Giriş Yap");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void hataGoster(String mesaj) {
        hataLabel.setText(mesaj);
        hataLabel.setStyle("-fx-text-fill: red;");
    }

    private void bilgiGoster(String baslik, String mesaj) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(baslik);
        alert.setHeaderText(null);
        alert.setContentText(mesaj);
        alert.showAndWait();
    }
}