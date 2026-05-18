package com.hepsisepette.client.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ApiService {

    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    // GET - Veri Çekme
    // GET istekleri (Sunucudan veri çekmek) için kullanacağımız metot
    public static String get(String url) {
        try {
            java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
            java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder()
                    .uri(java.net.URI.create(url))
                    .GET() // DİKKAT: Burası POST değil, GET!
                    .build();

            // Backend'den gelen cevabı alıyoruz
            java.net.http.HttpResponse<String> response = client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString());

            // Eğer sunucu "Her şey yolunda" (200) derse parayı gönder
            if(response.statusCode() == 200) {
                return response.body();
            } else {
                return "0.0"; // Hata olursa bakiye 0 görünsün
            }

        } catch (Exception e) {
            System.out.println("Backend'e ulaşılamadı (GET): " + e.getMessage());
            return "0.0";
        }
    }

    // POST istekleri göndermek için kullanacağımız metot
    public static String post(String url, String jsonBody) {
        try {
            java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
            java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder()
                    .uri(java.net.URI.create(url))
                    .header("Content-Type", "application/json")
                    // Veriyi Backend'e gönderiyoruz
                    .POST(java.net.http.HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            // Backend'den gelen cevabı alıyoruz
            java.net.http.HttpResponse<String> response = client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString());
            return response.body();

        } catch (Exception e) {
            System.out.println("Backend'e ulaşılamadı: " + e.getMessage());
            return null;
        }
    }

    // PUT - Veri Güncelleme (Stok Artırma için lazım)
    public static String put(String url, String jsonBody) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        return executeRequest(request);
    }

    // DELETE - Veri Silme
    public static String delete(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .DELETE()
                .build();
        return executeRequest(request);
    }

    // Ortak İstek Çalıştırıcı (Kod tekrarını önlemek için)
    private static String executeRequest(HttpRequest request) throws Exception {
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) {
            throw new RuntimeException("Sunucu Hatası: " + response.statusCode() + " - " + response.body());
        }
        return response.body();
    }


}