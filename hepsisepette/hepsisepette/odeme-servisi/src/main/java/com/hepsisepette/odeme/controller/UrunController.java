package com.hepsisepette.odeme.controller;

import com.hepsisepette.odeme.model.Urun;
import com.hepsisepette.odeme.model.User;
import com.hepsisepette.odeme.repository.UrunRepository;
import com.hepsisepette.odeme.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/urunler")
public class UrunController {

    @Autowired
    private UrunRepository urunRepository;

    @Autowired
    private UserRepository userRepository;

    // 1. TÜM ÜRÜNLER (Müşteri Kataloğu için)
    @GetMapping("/katalog")
    public List<Urun> getTumUrunler() {
        return urunRepository.findAll();
    }

    // 2. SATICIYA ÖZEL ÜRÜNLER (Kurumsal Panel için)
    @GetMapping("/satici/{email}")
    public List<Urun> getSaticiUrunleri(@PathVariable String email) {
        User kullanici = userRepository.findByEmail(email);
        if (kullanici != null) {
            return urunRepository.findBySaticiId(kullanici.getId());
        }
        return new ArrayList<>();
    }

    // 3. YENİ ÜRÜN EKLEME
    @PostMapping("/ekle/{email}")
    public Urun urunEkle(@PathVariable String email, @RequestBody Urun urun) {
        User satici = userRepository.findByEmail(email);
        if (satici != null) {
            urun.setSaticiId(satici.getId());
            return urunRepository.save(urun);
        }
        return null;
    }

    // 4. STOK GÜNCELLEME (PUT İsteği)
    @PutMapping("/stok-ekle/{id}/{adet}")
    public void stokEkle(@PathVariable int id, @PathVariable int adet) {
        Urun urun = urunRepository.findById(id).orElse(null);
        if (urun != null) {
            urun.setStok(urun.getStok() + adet);
            urunRepository.save(urun);
        }
    }

    // 5. ÜRÜN SİLME (DELETE İsteği)
    @DeleteMapping("/sil/{id}")
    public void urunSil(@PathVariable int id) {
        urunRepository.deleteById(id);
    }

    @GetMapping("/ara/{kelime}")
    public List<Urun> urunAra(@PathVariable String kelime) {
        return urunRepository.findByUrunAdiContainingIgnoreCase(kelime);
    }

    @PostMapping("/satin-al")
    public String satinAl(@RequestBody List<String> urunAdlari) {
        for (String ad : urunAdlari) {
            // Ürünü adına göre bul (Senin veritabanında urunAdi tekil (unique) kabul ediyoruz)
            Urun urun = urunRepository.findAll().stream()
                    .filter(u -> u.getUrunAdi().equals(ad))
                    .findFirst()
                    .orElse(null);

            if (urun != null) {
                // 1. Stoğu 1 azalt
                urun.setStok(urun.getStok() - 1);

                // 2. Eğer stok 0 veya altına düştüyse ürünü sil
                if (urun.getStok() <= 0) {
                    urunRepository.delete(urun);
                } else {
                    // Değilse güncellenmiş stoğu kaydet
                    urunRepository.save(urun);
                }
            }
        }
        return "Sipariş Başarıyla Alındı";
    }
}