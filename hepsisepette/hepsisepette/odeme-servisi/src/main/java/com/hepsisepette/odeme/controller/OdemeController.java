package com.hepsisepette.odeme.controller;

import com.hepsisepette.odeme.model.User;
import com.hepsisepette.odeme.model.BakiyeHareket;
import com.hepsisepette.odeme.repository.UserRepository;
import com.hepsisepette.odeme.repository.BakiyeHareketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/odeme")
public class OdemeController {

    @Autowired
    private UserRepository userRepository; // MySQL

    @Autowired
    private BakiyeHareketRepository cassandraRepository; // Cassandra

    @PostMapping("/tamamla")
    public String odemeYap(@RequestParam Integer musteriId, @RequestParam double araToplam, @RequestParam boolean cuzdanKullan) {
        try {
            User musteri = userRepository.findById(musteriId).orElse(null);

            if (musteri != null) {
                // %5 İadeyi şimdiden hesaplıyoruz ama sadece kartla ödeyene vereceğiz
                double kazanilanPuan = araToplam * 0.05;

                if (cuzdanKullan) {
                    //Kullanıcı Cüzdanını Seçtiyse
                    if (musteri.getBakiye() >= araToplam)
                    {
                        musteri.setBakiye(musteri.getBakiye() - araToplam);
                        userRepository.save(musteri);

                        cassandraRepository.save(new BakiyeHareket(musteriId, "CUZDAN_HARCAMA", araToplam));

                        return "BASARILI: Ödeme cüzdanınızdan alındı. (Cüzdanla ödemelerde Cashback verilmez)";
                    }
                    else
                    {
                        return "HATA: Cüzdanınızda yeterli bakiye yok! Mevcut Bakiye: " + musteri.getBakiye() + " TL";
                    }
                }
                else
                {
                    musteri.setBakiye(musteri.getBakiye() + kazanilanPuan);
                    userRepository.save(musteri);

                    cassandraRepository.save(new BakiyeHareket(musteriId, "KART_CASHBACK_ODULU", kazanilanPuan));

                    return "BASARILI: Ödeme Kredi Kartından çekildi. " + kazanilanPuan + " TL cüzdanınıza eklendi!";
                }
            } else {
                return "HATA: Müşteri bulunamadı!";
            }
        } catch (Exception e) {
            return "HATA: İşlem sırasında bir sorun oluştu.";
        }
    }

    //Bakiye Yükleme ve Cassandra'ya Loglama Metodu
    @PostMapping("/bakiye-yukle")
    public String bakiyeYukle(@RequestParam Integer musteriId, @RequestParam double miktar) {

        User musteri = userRepository.findById(musteriId).orElse(null);

        if(musteri != null) {
            // MySQL'e parayı ekle
            musteri.setBakiye(musteri.getBakiye() + miktar);
            userRepository.save(musteri);

            // Cassandra'ya dekontu yaz
            BakiyeHareket yeniHareket = new BakiyeHareket(musteriId, "YUKLEME", miktar);
            cassandraRepository.save(yeniHareket);

            return "BASARILI: Bakiye yüklendi!";
        }

        return "HATA: Müşteri bulunamadı.";
    }

    // OdemeController.java içine:
    @GetMapping("/bakiye-getir")
    public double bakiyeGetir(@RequestParam Integer musteriId) {
        User musteri = userRepository.findById(musteriId).orElse(null);
        return (musteri != null) ? musteri.getBakiye() : 0.0;
    }
}