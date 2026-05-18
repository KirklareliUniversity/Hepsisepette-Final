package com.hepsisepette.odeme.service;

import com.hepsisepette.odeme.model.Odeme;
import com.hepsisepette.odeme.repository.OdemeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OdemeService {

    @Autowired
    private OdemeRepository odemeRepository;

    public Odeme odemeYap(Odeme odemeIstegi) {
        //Kart numarası 16 haneli değilse reddetmek için
        if (odemeIstegi.getKartNumarasi() == null || odemeIstegi.getKartNumarasi().length() != 16) {
            odemeIstegi.setDurum("BAŞARISIZ: Geçersiz Kart Numarası");
        } else {
            odemeIstegi.setDurum("BAŞARILI");
        }

        // İşlem sonucunu MySQL'e kaydet ve geri döndür
        return odemeRepository.save(odemeIstegi);
    }
}