package com.hepsisepette.client.controller;

import com.hepsisepette.client.service.ApiService;
import javafx.collections.FXCollections;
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

import java.net.URL;
import java.util.ResourceBundle;

public class KurumsalController implements Initializable {

    @FXML private Label kullaniciBilgiLabel;
    @FXML private ComboBox<String> kategoriCombo;
    @FXML private TextField urunAdiField;
    @FXML private TextField fiyatField;
    @FXML private TextField stokField;
    @FXML private TextField adetGirField;
    @FXML private TableView<KurumsalUrun> envanterTablosu;

    @FXML private TableColumn<KurumsalUrun, Integer> idKolonu;
    @FXML private TableColumn<KurumsalUrun, String> urunAdKolonu;
    @FXML private TableColumn<KurumsalUrun, Double> fiyatKolonu;
    @FXML private TableColumn<KurumsalUrun, Integer> stokKolonu;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        kullaniciBilgiLabel.setText("Mağaza: " + GirisController.aktifKullaniciMail);

        kategoriCombo.setItems(FXCollections.observableArrayList(
                "Elektronik",
                "Giyim & Moda",
                "Ev & Yasam",
                "Kozmetik & Kisisel Bakim",
                "Spor & Outdoor",
                "Otomotiv & Motosiklet",
                "Ofis & Kirtasiye",
                "Oyuncak & Hobi",
                "Kitap, Müzik & Film",
                "Evcil Hayvan Ürünleri",
                "Yapı Market & Bahce",
                "Süpermarket & Gıda",
                "Anne & Bebek",
                "Saat & Aksesuar"
        ));

        idKolonu.setCellValueFactory(new PropertyValueFactory<>("id"));
        urunAdKolonu.setCellValueFactory(new PropertyValueFactory<>("urunAdi"));
        fiyatKolonu.setCellValueFactory(new PropertyValueFactory<>("fiyat"));
        stokKolonu.setCellValueFactory(new PropertyValueFactory<>("stok"));

        envanteriYukle();
    }

    private void envanteriYukle() {
        try {
            String mail = GirisController.aktifKullaniciMail;
            String jsonCevap = ApiService.get("http://localhost:8082/api/urunler/satici/" + mail);
            envanterTablosu.getItems().clear();

            if (jsonCevap != null && jsonCevap.length() > 5) {
                String temizVeri = jsonCevap.replace("[", "").replace("]", "");
                String[] urunParcalari = temizVeri.split("(?<=\\}),(?=\\{)");

                for (String p : urunParcalari) {
                    try {
                        int id = Integer.parseInt(p.split("\"id\":")[1].split(",")[0].trim());
                        String ad = p.split("\"urunAdi\":\"")[1].split("\"")[0];
                        double fiyat = Double.parseDouble(p.split("\"fiyat\":")[1].split(",")[0].trim());
                        int stok = Integer.parseInt(p.split("\"stok\":")[1].split("[,}]")[0].trim());
                        envanterTablosu.getItems().add(new KurumsalUrun(id, ad, fiyat, stok));
                    } catch (Exception ex) {
                        System.out.println("Ürün ayrıştırma hatası.");
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Bağlantı Hatası: " + e.getMessage());
        }
    }

    @FXML
    public void urunEkleTiklandi(ActionEvent event) {
        try {
            // Null kontrolü (Kategori seçilmediyse hata vermesin)
            if (kategoriCombo.getValue() == null) {
                System.out.println("Lütfen bir kategori seçiniz!");
                return;
            }

            String ad = urunAdiField.getText();
            String kategori = kategoriCombo.getValue();
            double fiyat = Double.parseDouble(fiyatField.getText().replace(",", ".")); // Virgül yazıldıysa noktaya çevir
            int stok = Integer.parseInt(stokField.getText());
            String mail = GirisController.aktifKullaniciMail;

            // DİKKAT: Burada java.util.Locale.US ekledik. Bu, sayıları 12.50 şeklinde yazar.
            String json = String.format(java.util.Locale.US,
                    "{\"urunAdi\":\"%s\", \"kategori\":\"%s\", \"fiyat\":%.2f, \"stok\":%d}",
                    ad, kategori, fiyat, stok);

            System.out.println("Gönderilen JSON: " + json); // Hata ayıklamak için konsola yazdır

            ApiService.post("http://localhost:8082/api/urunler/ekle/" + mail, json);

            // Alanları temizle ve tabloyu tazele
            urunAdiField.clear(); fiyatField.clear(); stokField.clear();
            envanteriYukle();
            System.out.println("Ürün başarıyla eklendi!");

        } catch (NumberFormatException e) {
            System.out.println("Lütfen fiyat ve stok alanlarına geçerli rakamlar girin!");
        } catch (Exception e) {
            System.out.println("Ekleme hatası: " + e.getMessage());
        }
    }

    @FXML
    public void stokEkleTiklandi(ActionEvent event) {
        KurumsalUrun secilen = envanterTablosu.getSelectionModel().getSelectedItem();
        if (secilen != null && !adetGirField.getText().isEmpty()) {
            try {
                int adet = Integer.parseInt(adetGirField.getText());
                // Backend PUT beklediği için ApiService.put kullanıyoruz
                ApiService.put("http://localhost:8082/api/urunler/stok-ekle/" + secilen.getId() + "/" + adet, "");
                adetGirField.clear();
                envanteriYukle();
            } catch (Exception e) {
                System.out.println("Stok hatası.");
            }
        }
    }

    @FXML
    public void urunSilTiklandi(ActionEvent event) {
        KurumsalUrun secilen = envanterTablosu.getSelectionModel().getSelectedItem();
        if (secilen != null) {
            try {
                // Backend DELETE beklediği için ApiService.delete kullanıyoruz
                ApiService.delete("http://localhost:8082/api/urunler/sil/" + secilen.getId());
                envanteriYukle();
            } catch (Exception e) {
                System.out.println("Silme hatası.");
            }
        }
    }

    @FXML
    public void cikisYapTiklandi(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/giris.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Hepsisepette - Giriş");
            stage.show();
        } catch (Exception e) {
            System.out.println("Giriş ekranına dönülemedi.");
        }
    }

    // Model Sınıfı - İÇİ DOLU OLMALI!
    public static class KurumsalUrun {
        private int id; private String urunAdi; private double fiyat; private int stok;
        public KurumsalUrun(int id, String urunAdi, double fiyat, int stok) {
            this.id = id; this.urunAdi = urunAdi; this.fiyat = fiyat; this.stok = stok;
        }
        public int getId() { return id; }
        public String getUrunAdi() { return urunAdi; }
        public double getFiyat() { return fiyat; }
        public int getStok() { return stok; }
    }
}