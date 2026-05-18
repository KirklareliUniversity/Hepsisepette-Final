package com.hepsisepette.client.controller;

import com.hepsisepette.client.service.ApiService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.util.List;

public class OdemeController {

    @FXML private Label toplamTutarLabel;
    @FXML private TextField kartNoField;
    @FXML private TextField cvcField;

    private List<String> sepetUrunAdlari;
    private SepetController sepetController;

    public void setSepetController(SepetController sepetController) {
        this.sepetController = sepetController;
    }

    public void bilgileriYukle(double tutar, List<String> urunler) {
        this.sepetUrunAdlari = urunler;
        toplamTutarLabel.setText(String.format("%.2f TL", tutar));
    }

    @FXML
    public void odemeYapTiklandi(ActionEvent event) {
        if (kartNoField.getText().length() < 16) {
            hataGoster("Hata", "Kart numarası geçersiz!");
            return;
        }

        // YENİ: Arayüz değiştirmeden ekrana bir soru kutusu çıkartıyoruz!
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
        alert.setTitle("Ödeme Seçeneği");
        alert.setHeaderText("Toplam Tutar: " + SepetController.sessionToplamTutar + " TL");
        alert.setContentText("Ödemeyi nereden yapmak istersiniz?");

        javafx.scene.control.ButtonType btnKart = new javafx.scene.control.ButtonType("Kredi Kartı");
        javafx.scene.control.ButtonType btnCuzdan = new javafx.scene.control.ButtonType("Cüzdan Bakiyesi");
        javafx.scene.control.ButtonType btnIptal = new javafx.scene.control.ButtonType("İptal", javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(btnKart, btnCuzdan, btnIptal);
        java.util.Optional<javafx.scene.control.ButtonType> sonuc = alert.showAndWait();

        // Kullanıcının buton seçimine göre anahtarımızı ayarlıyoruz
        boolean cuzdanKullan = false;
        if (sonuc.isPresent() && sonuc.get() == btnCuzdan) {
            cuzdanKullan = true;
        } else if (sonuc.isPresent() && sonuc.get() == btnKart) {
            cuzdanKullan = false;
        } else {
            return; // Kullanıcı "İptal" derse işlemi durdur
        }

        try {
            // 1. AŞAMA: STOKLARI GÜNCELLE
            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < sepetUrunAdlari.size(); i++) {
                json.append("\"").append(sepetUrunAdlari.get(i)).append("\"");
                if (i < sepetUrunAdlari.size() - 1) json.append(",");
            }
            json.append("]");
            ApiService.post("http://localhost:8082/api/urunler/satin-al", json.toString());

            // 2. AŞAMA: PARAYI ÇEK VE %5 İADE VER
            int musteriId = UserSession.aktifKullaniciId;
            double odenecekTutar = SepetController.sessionToplamTutar;

            // DİKKAT: URL'nin sonuna "&cuzdanKullan=" anahtarını da ekledik!
            String odemeUrl = "http://localhost:8082/api/odeme/tamamla?musteriId=" + musteriId + "&araToplam=" + odenecekTutar + "&cuzdanKullan=" + cuzdanKullan;
            String odemeCevabi = ApiService.post(odemeUrl, "");

            if (odemeCevabi != null && odemeCevabi.contains("BASARILI")) {

                // Backend'den gelen o özel yazıyı (Cüzdandan çekildi vs.) ekranda gösteriyoruz
                bilgiGoster("Ödeme Başarılı!", odemeCevabi.split(":")[1].trim());

                // Sepeti sıfırlıyoruz
                SepetController.sessionSepet.clear();
                SepetController.sessionToplamTutar = 0.0;

                // 3. AŞAMA: VİTRİNİ GÜNCELLE
                if (sepetController != null) {
                    sepetController.verileriGetir();
                    sepetController.bakiyeyiGuncelle();
                }

                // Ödeme penceresini kapat
                ((Stage) toplamTutarLabel.getScene().getWindow()).close();
            } else {
                hataGoster("Yetersiz Bakiye veya Hata", odemeCevabi);
            }

        } catch (Exception e) {
            hataGoster("Hata", "İşlem başarısız: " + e.getMessage());
        }
    }

    @FXML
    public void geriDonTiklandi(ActionEvent event) {
        Stage stage = (Stage) toplamTutarLabel.getScene().getWindow();
        stage.close();
    }

    private void bilgiGoster(String b, String m) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(b); a.setHeaderText(null); a.setContentText(m); a.showAndWait();
    }

    private void hataGoster(String b, String m) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(b); a.setHeaderText(null); a.setContentText(m); a.showAndWait();
    }
}