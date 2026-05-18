package com.hepsisepette.client.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.scene.control.TextInputDialog;
import java.util.Optional;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import com.hepsisepette.client.service.ApiService;
import javafx.scene.control.TextInputDialog;
import java.util.Optional;
import javafx.scene.control.Label;

public class SepetController implements Initializable {

    @FXML private TableView<KatalogUrunu> katalogTablosu;
    @FXML private TableColumn<KatalogUrunu, String> katalogAdKolonu;
    @FXML private TableColumn<KatalogUrunu, String> katalogKategoriKolonu;
    @FXML private TableColumn<KatalogUrunu, Double> katalogFiyatKolonu;
    @FXML private TableColumn<KatalogUrunu, Integer> katalogStokKolonu;
    @FXML private ListView<SepetUrunu> sepetListesi;
    @FXML private TextField urunAraField;
    @FXML private Label araToplamLabel;
    @FXML private Label kdvLabel;
    @FXML private Label genelToplamLabel;
    @FXML private TextField indirimKoduField;
    @FXML private Label indirimLabel;
    @FXML private Label bakiyeLabel;

    private static String sessionIndirimKodu = "";

    public static ObservableList<SepetUrunu> sessionSepet = FXCollections.observableArrayList();
    public static double sessionToplamTutar = 0.0;

    // --- MODELLER ---
    public static class KatalogUrunu {
        private String ad, kategori; private double fiyat; private int stok;
        public KatalogUrunu(String ad, String kategori, double fiyat, int stok) {
            this.ad = ad; this.kategori = kategori; this.fiyat = fiyat; this.stok = stok;
        }
        public String getAd() { return ad; }
        public String getKategori() { return kategori; }
        public double getFiyat() { return fiyat; }
        public int getStok() { return stok; }
    }

    public static class SepetUrunu {
        private String ad; private double fiyat;
        public SepetUrunu(String ad, double fiyat) { this.ad = ad; this.fiyat = fiyat; }
        public String getAd() { return ad; }
        public double getFiyat() { return fiyat; }
        @Override public String toString() { return "🛒 " + ad + "  --->  " + fiyat + " TL"; }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        katalogAdKolonu.setCellValueFactory(new PropertyValueFactory<>("ad"));
        katalogKategoriKolonu.setCellValueFactory(new PropertyValueFactory<>("kategori"));
        katalogFiyatKolonu.setCellValueFactory(new PropertyValueFactory<>("fiyat"));
        katalogStokKolonu.setCellValueFactory(new PropertyValueFactory<>("stok"));
        sepetListesi.setItems(sessionSepet);
        guncelleTutarlar();
        verileriGetir();
        bakiyeyiGuncelle();
    }

    public void bakiyeyiGuncelle() {

        System.out.println("DEBUG: Şu anki Oturum ID'si: " + UserSession.aktifKullaniciId);
        int aktifMusteriId = UserSession.aktifKullaniciId;

        // Backend'den güncel bakiyeyi çekiyoruz (Buralara dokunmuyorsun, aynı kalıyor)
        String url = "http://localhost:8082/api/odeme/bakiye-getir?musteriId=" + aktifMusteriId;
        String cevap = ApiService.get(url);

        if (cevap != null) {
            bakiyeLabel.setText(cevap + " TL");
        }
    }

    public void verileriGetir() {
        try {
            String mysqlVerisi = ApiService.get("http://localhost:8082/api/urunler/katalog");
            katalogTablosu.getItems().clear();
            if (mysqlVerisi != null && mysqlVerisi.length() > 5) {
                String temizVeri = mysqlVerisi.replace("[", "").replace("]", "");
                String[] urunler = temizVeri.split("(?<=\\}),(?=\\{)");
                for (String u : urunler) {
                    if (u.contains("\"urunAdi\"")) {
                        try {
                            String ad = u.split("\"urunAdi\":\"")[1].split("\"")[0];
                            String kategori = u.split("\"kategori\":\"")[1].split("\"")[0];
                            double fiyat = Double.parseDouble(u.split("\"fiyat\":")[1].split(",")[0].trim());
                            int stok = Integer.parseInt(u.split("\"stok\":")[1].split("[,}]")[0].trim());
                            katalogTablosu.getItems().add(new KatalogUrunu(ad, kategori, fiyat, stok));
                        } catch (Exception ex) { ex.printStackTrace(); }
                    }
                }
            }
        } catch (Exception e) {
            katalogTablosu.getItems().add(new KatalogUrunu("HATA", "SUNUCU", 0.0, 0));
        }
    }

    @FXML
    public void katalogdanSepeteEkleTiklandi(ActionEvent event) {
        KatalogUrunu secilen = katalogTablosu.getSelectionModel().getSelectedItem();
        if (secilen != null) {
            sessionSepet.add(new SepetUrunu(secilen.getAd(), secilen.getFiyat()));
            sessionToplamTutar += secilen.getFiyat();
            guncelleTutarlar();
        }
    }

    @FXML
    public void sepettenCikarTiklandi(ActionEvent event) {
        SepetUrunu secilen = sepetListesi.getSelectionModel().getSelectedItem();
        if (secilen != null) {
            sessionSepet.remove(secilen);
            sessionToplamTutar -= secilen.getFiyat();
            if (sessionToplamTutar < 0) sessionToplamTutar = 0.0;
            guncelleTutarlar();
        }
    }

    private void guncelleTutarlar() {
        double araToplam = sessionToplamTutar;
        double indirim = sessionIndirimKodu.equals("YUZDE10") ? araToplam * 0.1 : (sessionIndirimKodu.equals("HOSGELDIN500") ? 500 : 0);
        if (indirim > araToplam) indirim = araToplam;
        double indirimli = araToplam - indirim;
        double kdv = indirimli * 0.2;
        double genel = indirimli + kdv;

        araToplamLabel.setText(String.format("%.2f TL", araToplam));
        indirimLabel.setText(String.format("-%.2f TL", indirim));
        kdvLabel.setText(String.format("%.2f TL", kdv));
        genelToplamLabel.setText(String.format("%.2f TL", genel));
    }

    @FXML
    public void odemeyeGecTiklandi(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/odeme.fxml"));
            Parent root = loader.load();

            OdemeController odemeCont = loader.getController();

            // YENİ: Kumandayı teslim ediyoruz!
            odemeCont.setSepetController(this);

            List<String> adlar = new ArrayList<>();
            sessionSepet.forEach(u -> adlar.add(u.getAd()));

            // Tutar aktarma işlemi
            double toplam = Double.parseDouble(genelToplamLabel.getText().replace(" TL", "").replace(",", "."));
            odemeCont.bilgileriYukle(toplam, adlar);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Hepsisepette - Güvenli Ödeme");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Ödeme ekranı açılırken hata: " + e.getMessage());
        }
    }

    @FXML public void indirimUygulaTiklandi(ActionEvent event) {
        String kod = indirimKoduField.getText().trim().toUpperCase();
        sessionIndirimKodu = (kod.equals("YUZDE10") || kod.equals("HOSGELDIN500")) ? kod : "";
        guncelleTutarlar();
    }

    @FXML
    public void urunAraTiklandi(ActionEvent event) {
        String arananKelime = urunAraField.getText().trim();

        // Kutu boşsa tüm ürünleri geri getir
        if (arananKelime.isEmpty()) {
            verileriGetir();
            return;
        }

        try {
            // Boşlukları URL formatına (%20) çevir
            String guvenliKelime = arananKelime.replace(" ", "%20");

            // Backend'in "ara" kapısını çal
            String mysqlVerisi = ApiService.get("http://localhost:8082/api/urunler/ara/" + guvenliKelime);

            katalogTablosu.getItems().clear(); // Eski listeyi temizle

            // Sonuç geldiyse tabloya ekle
            if (mysqlVerisi != null && mysqlVerisi.length() > 5) {
                String temizVeri = mysqlVerisi.replace("[", "").replace("]", "");
                String[] urunler = temizVeri.split("(?<=\\}),(?=\\{)");

                for (String u : urunler) {
                    if (u.contains("\"urunAdi\"")) {
                        try {
                            String ad = u.split("\"urunAdi\":\"")[1].split("\"")[0];
                            String kategori = u.split("\"kategori\":\"")[1].split("\"")[0];
                            double fiyat = Double.parseDouble(u.split("\"fiyat\":")[1].split(",")[0].trim());
                            int stok = Integer.parseInt(u.split("\"stok\":")[1].split("[,}]")[0].trim());

                            katalogTablosu.getItems().add(new KatalogUrunu(ad, kategori, fiyat, stok));
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    }
                }
            } else {
                System.out.println("Aradığınız kelimeye uygun ürün bulunamadı!");
            }
        } catch (Exception e) {
            System.out.println("Arama sırasında hata: " + e.getMessage());
        }
    }

    @FXML public void cikisYapTiklandi(ActionEvent event) {
        sessionSepet.clear(); sessionToplamTutar = 0.0;
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/giris.fxml"));
            ((Stage)((Node)event.getSource()).getScene().getWindow()).setScene(new Scene(root));
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    public void bakiyeYukleTiklandi(ActionEvent event) {
        TextInputDialog dialog = new TextInputDialog("100"); // Varsayılan 100 TL
        dialog.setTitle("Bakiye Yükle");
        dialog.setHeaderText("Cüzdanınıza ne kadar yüklemek istiyorsunuz?");
        dialog.setContentText("Tutar (TL):");



        Optional<String> sonuc = dialog.showAndWait();
        if (sonuc.isPresent()){
            try {
                double yuklenecekTutar = Double.parseDouble(sonuc.get());
                if(yuklenecekTutar > 0) {

                    // Artık kim giriş yaptıysa paralar onun ID'sine gidecek!
                    int aktifMusteriId = UserSession.aktifKullaniciId;

                    // ApiService kullanarak Backend'e (Spring Boot'a) haberi gönderiyoruz
                    String url = "http://localhost:8082/api/odeme/bakiye-yukle?musteriId=" + aktifMusteriId + "&miktar=" + yuklenecekTutar;

                    // Eğer ApiService dosyan post destekliyorsa bunu kullan:
                    String backendCevabi = ApiService.post(url, ""); // Veri URL'de gittiği için body boş ("")

                    // SADECE Backend başarılı derse ekrandaki yazıyı değiştir!
                    if(backendCevabi != null && backendCevabi.contains("BASARILI")) {

                        bakiyeyiGuncelle(); // <--- Yeni kodumuz bu! Gidip veritabanından 13.000 TL'yi çekecek.

                        bilgiGoster("Başarılı", yuklenecekTutar + " TL cüzdanınıza eklendi!");
                    } else {
                        // İŞTE BURASI DEĞİŞTİ: Artık hatanın ne olduğunu ekranda göreceğiz!
                        hataGoster("Sunucu Hatası!\nGelen Cevap: " + backendCevabi);
                        System.out.println("Backend'den Gelen Ham Cevap: " + backendCevabi);
                    }
                }
            } catch (NumberFormatException e) {
                hataGoster("Lütfen geçerli bir sayı giriniz!");
            }
        }
    }
    private void hataGoster(String mesaj) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle("Hata");
        alert.setHeaderText(null);
        alert.setContentText(mesaj);
        alert.showAndWait();
    }

    private void bilgiGoster(String baslik, String mesaj) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(baslik);
        alert.setHeaderText(null);
        alert.setContentText(mesaj);
        alert.showAndWait();
    }

}