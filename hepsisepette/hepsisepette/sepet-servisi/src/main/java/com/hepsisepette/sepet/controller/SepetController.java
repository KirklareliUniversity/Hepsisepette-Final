package com.hepsisepette.sepet.controller;

import com.hepsisepette.sepet.model.SepetItem;
import com.hepsisepette.sepet.repository.SepetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sepet")
public class SepetController {

    @Autowired
    private SepetRepository sepetRepository;

    @PostMapping("/ekle")
    public String sepeteEkle(@RequestBody SepetItem urun) {
        if (urun.getSepetId() == null) {
            urun.setSepetId(UUID.randomUUID());
        }
        sepetRepository.save(urun);
        return "Başarılı! " + urun.getUrunAdi() + " sepete eklendi.";
    }

    @GetMapping("/{kullaniciId}")
    public List<SepetItem> sepetiGetir(@PathVariable int kullaniciId) {
        return sepetRepository.findByKullaniciId(kullaniciId);
    }

    // YENİ: Mağaza Kataloğu için tüm verileri çeken uç nokta
    @GetMapping("/katalog")
    public List<SepetItem> tumKataloguGetir() {
        return sepetRepository.findAll();
    }

    // YENİ: Sepetten ürün silmek için uç nokta (UUID kullanarak)
    @DeleteMapping("/sil/{sepetId}")
    public String sepettenSil(@PathVariable UUID sepetId) {
        sepetRepository.deleteById(sepetId);
        return "Ürün sepetten silindi!";
    }


}