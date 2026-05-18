package com.hepsisepette.odeme.controller;

import com.hepsisepette.odeme.model.User;
import com.hepsisepette.odeme.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/login")
    public String login(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String sifre = credentials.get("sifre");

        User user = userRepository.findByEmail(email);

        if (user != null && user.getSifre().equals(sifre)) {
            return user.getRol() + ":" + user.getId();
        }

        return "HATA";
    }

    @PostMapping("/kayit")
    public String kayitOl(@RequestBody User yeniKullanici) {
        // 1. Bu mail daha önce alınmış mı kontrol et
        User kayitliMi = userRepository.findByEmail(yeniKullanici.getEmail());

        if (kayitliMi != null) {
            return "HATA: Bu mail adresi zaten kullanımda!";
        }

        // 2. Mail boş değilse veritabanına kaydet
        if(yeniKullanici.getEmail() != null && !yeniKullanici.getEmail().isEmpty()) {
            userRepository.save(yeniKullanici);
            return "BASARILI";
        }

        return "HATA: Gecersiz veri!";
    }
}