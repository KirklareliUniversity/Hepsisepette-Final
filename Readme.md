# 🛒 Hepsisepette - Kurumsal E-Ticaret ve Ödeme Simülasyonu

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-007396?style=for-the-badge&logo=java&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-005C84?style=for-the-badge&logo=mysql&logoColor=white)
![Apache Cassandra](https://img.shields.io/badge/Cassandra-1287B1?style=for-the-badge&logo=apache-cassandra&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)

Hepsisepette, modern yazılım mühendisliği prensipleri (OOP, MVC, RESTful API) temel alınarak geliştirilmiş, İstemci-Sunucu (Client-Server) mimarisine dayanan kapsamlı bir e-ticaret ve dijital cüzdan simülasyonudur.

## 📑 İçindekiler
- [Proje Hakkında ve Mimari](#-proje-hakkında-ve-mimari)
- [Kullanılan Teknolojiler](#-kullanılan-teknolojiler)
- [Temel Özellikler](#-temel-özellikler)
- [Ağ (Port) Yapılandırması](#-ağ-port-yapılandırması)
- [Kurulum ve Çalıştırma (Docker)](#-kurulum-ve-çalıştırma-docker)
- [Test Hesapları](#-test-hesapları)
- [Geliştirici Ekibi](#-geliştirici-ekibi)

---

## 🚀 Proje Hakkında ve Mimari

Bu proje, kod karmaşasını önlemek ve sürdürülebilirliği artırmak için monolitik yapıdan uzaklaştırılmıştır. Arka plan (Backend) ve arayüz (Frontend) katmanları birbirinden tamamen izole edilmiş olup, iki sistem birbiriyle `ApiService` üzerinden evrensel JSON formatında haberleşmektedir.

**Uygulanan Tasarım ve OOP Prensipleri:**
* **MVC (Model-View-Controller):** Veri modelleri, görsel arayüzler ve iş mantığını yöneten beyin sınıflar (Controller) kesin çizgilerle birbirinden ayrılmıştır.
* **Encapsulation (Kapsülleme):** Kullanıcı bakiyeleri ve kritik veriler dış erişime kapatılmış (`private`), sadece yetkili servis metotlarıyla (`getter/setter`) işleme alınmıştır.
* **Interface & ORM:** Veritabanı işlemlerinde SQL karmaşasını önlemek için JPA (Java Persistence API) arayüzleri kullanılarak soyutlama sağlanmıştır.

---

## 🛠 Kullanılan Teknolojiler

### 💻 İstemci Katmanı (Frontend)
* **JavaFX & FXML:** Etkileşimli masaüstü arayüzü tasarımı.
* **ObservableList:** Sepet ve katalog güncellemelerinin ekrana anlık yansıması.
* **HttpURLConnection:** Backend ile RESTful iletişim kuran köprü servis (`ApiService`).

### ⚙️ Sunucu Katmanı (Backend)
* **Spring Boot:** Bağımsız REST API sunucusu.
* **Lombok:** Boilerplate (hamal) kodları temizleyen optimizasyon aracı.

### 🗄️ Veritabanı (Polyglot Persistence)
Farklı veri tipleri için en uygun veritabanı çözümleri bir arada kullanılmıştır:
* **MySQL (İlişkisel):** Kullanıcı kimlikleri, cüzdan bakiyeleri ve 60+ ürünlük katalog gibi yapısal veriler.
* **Apache Cassandra (NoSQL):** Yüksek yazma hızından faydalanmak adına, milisaniyeler içinde gerçekleşen ödeme ve Cashback dekont/log kayıtları.

---

## 💡 Temel Özellikler

1. **Dinamik Rol Yönetimi:** Müşteri ve Kurumsal satıcılar için ayrı oturum yetkilendirmeleri.
2. **Çoklu Ödeme Sistemi:** Sepet tutarının 'Kredi Kartı' veya sistem içi 'Cüzdan Bakiyesi' üzerinden tahsil edilebilmesi.
3. **Cashback (Para İadesi) Motoru:** Kullanıcıları kredi kartı kullanımına teşvik etmek amacıyla, kartla yapılan ödemelerde sepet tutarının %5'ini anında cüzdana iade eden kapalı devre algoritma.
4. **Gerçek Zamanlı Stok:** Satın alım sonrası stoktan düşme ve arayüz bakiyesinin anında güncellenmesi.

---

## 🐳 Ağ (Port) Yapılandırması

| Servis Adı | Konteyner Adı | Dış Port (Local) | Görevi |
| :--- | :--- | :--- | :--- |
| **MySQL** | `mysql-db` | **3306** | Kullanıcı, Ürün ve Cüzdan Yönetimi |
| **Cassandra** | `my-cassandra` | **9042** | Ödeme Geçmişi ve Sistem Logları |
| **Spring Boot** | `odeme-servisi` | **8082** | Ana İşlem Motoru (REST API) |

---

## ⚙️ Kurulum ve Çalıştırma (Docker)

Projeyi kendi bilgisayarınızda manuel SQL kodlarıyla uğraşmadan, hazır veri dosyalarımızla (`sql_kurulum.sql` ve `cassandra_kurulum.cql`) tek tıkla kurabilirsiniz.

### 1. Konteynerleri Ayağa Kaldırın
Terminali projenin ana dizininde açın ve altyapıyı başlatın:
```bash
docker-compose up -d

(Konteynerlerin tam olarak hazır olması için yaklaşık 30 saniye bekleyin.)

2. Veritabanlarını Otomatik Doldurun (Restore)
Proje dizinindeyken aşağıdaki komutları terminale yapıştırarak hazır verileri (ürünler, kullanıcılar, tablolar) sisteminize yükleyin:

MySQL Verilerini Yüklemek İçin:
(Not: parolaniz yazan yere MySQL şifrenizi girin)

Bash
docker exec -i mysql-db mysql -uroot -pparolaniz hepsisepette_db < sql_kurulum.sql
Cassandra Verilerini Yüklemek İçin:

Bash
docker exec -i my-cassandra cqlsh < cassandra_kurulum.cql
3. Projeyi Başlatma
IDE (Örn: IntelliJ) üzerinden önce Spring Boot (odeme-servisi) projesini başlatın.

Spring Boot konsolunda Started Application yazısını gördükten sonra JavaFX (client) projesini çalıştırın.

🔑 Test Hesapları
Sistemi test edebilmeniz için veritabanında hazır bulunan bazı kullanıcı hesapları:

Müşteri Hesapları:

Email: musteri1@test.com | Şifre: 123456 (Bakiye: 18.012 TL)

Email: ege@test.com | Şifre: 321321 (Bakiye: 514.975 TL)

Kurumsal (Satıcı) Hesapları:

Email: iletisim@technow.com | Şifre: 123456

Email: satis@modaperi.com | Şifre: 123456

👨‍💻 Geliştirici Ekibi
- Mert Kuşçu 1257008023

- Ege Canbaz 1257008006

- Emir Samed Yalçınkaya 1257008047