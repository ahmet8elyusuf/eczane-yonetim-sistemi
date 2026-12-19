# Eczane Yönetim Sistemi

## 1. Proje Adı
**Eczane Yönetim Sistemi** (`eczane-yonetim-sistemi`)

## 2. Projenin Amacı
Yazılım Doğrulama ve Geçerleme dersi kapsamında geliştirilen bu proje; eczane ilaç kayıtlarını, stok giriş/çıkış hareketlerini, kritik stok ve son kullanma tarihi uyarılarını PostgreSQL üzerinde yöneten, JUnit 5, Mockito, entegrasyon testleri, Selenium WebDriver E2E testleri, gerçek yapay zekâ destekli test ajanı ve GitHub Actions CI/CD süreçlerini eksiksiz uygulayan bir Java web uygulamasıdır.

## 3. Kullanılan Teknolojiler
- **Dil ve Çatı:** Java 17, Spring Boot 3.3.6 (Spring MVC, Spring Data JPA, Spring Security, Bean Validation)
- **Derleme ve Bağımlılık Yönetimi:** Maven & Maven Wrapper (`mvnw` / `mvnw.cmd`)
- **Veritabanı:** PostgreSQL (yerel geliştirme/üretim) ve H2 PostgreSQL modu (izole test profili)
- **Arayüz:** Thymeleaf, HTML5, CSS3, JavaScript
- **Test Araçları:** JUnit 5, Mockito, Spring Boot Test, MockMvc, Selenium WebDriver 4.25.0 (Chrome)
- **Yapay Zekâ Test Ajanı:** Gerçek LLM API istemcisi (`java.net.http.HttpClient` + Gemini / OpenAI / Groq / Ollama desteği)
- **CI/CD ve Sürüm Kontrolü:** Git, GitHub, GitHub Actions, Docker

## 4. Projenin Özellikleri
1. BCrypt şifrelemeli kullanıcı girişi ve oturum güvenliği (`Spring Security`).
2. Ana kontrol paneli (toplam ilaç çeşidi, toplam stok, kritik stok ve son kullanma tarihi uyarıları, son stok hareketleri).
3. İlaç ekleme, güncelleme, silme ve listeleme.
4. İlaç adı, barkod veya kategoriye göre arama.
5. Stok artırma (`GIRIS`) ve stok azaltma (`CIKIS`) işlemleri ile stok hareket geçmişi görüntüleme.
6. Benzersiz barkod kontrolü, negatif fiyat/stok engelleme ve yetersiz stokta çıkış engelleme.
7. Kritik stok (`stok_miktari <= minimum_stok`) ve son kullanma tarihi yaklaşan (30 gün) ilaç uyarıları.
8. Gerçek yapay zekâ destekli test ve log analiz ajanı (`/ai-analiz`).

## 5. Veritabanı Yapısı
Şema dosyası: [`src/main/resources/schema.sql`](src/main/resources/schema.sql)

- **`ilaclar`**: `id` (PK), `ilac_adi` (NOT NULL), `barkod` (UNIQUE, NOT NULL), `kategori` (NOT NULL), `stok_miktari` (`>= 0`), `minimum_stok` (`>= 0`), `son_kullanma_tarihi` (NOT NULL), `fiyat` (`>= 0`)
- **`stok_hareketleri`**: `id` (PK), `ilac_id` (FK -> `ilaclar.id`, `ON DELETE CASCADE`), `hareket_turu` (`GIRIS` / `CIKIS`), `miktar` (`> 0`), `islem_tarihi`, `aciklama`
- **`kullanicilar`**: `id` (PK), `kullanici_adi` (UNIQUE, NOT NULL), `sifre` (BCrypt hash, NOT NULL), `rol` (NOT NULL)

## 6. Projenin Kurulumu
1. Java 17 ve PostgreSQL kurulu olmalıdır.
2. PostgreSQL üzerinde `ydg` veritabanının hazır olduğundan emin olun.
3. Proje kök dizininde [`.env.example`](.env.example) dosyasını `.env` olarak kopyalayıp kendi bilgilerinizi girin:
   ```env
   DB_URL=jdbc:postgresql://localhost:5432/ydg
   DB_USERNAME=postgres
   DB_PASSWORD=sifreniz
   AI_PROVIDER=gemini
   AI_API_KEY=api_anahtariniz
   AI_MODEL=gemini-2.0-flash
   ```
4. Projeyi derleyin:
   ```bash
   ./mvnw clean compile
   ```

## 7. Projenin Çalıştırılması
```bash
./mvnw spring-boot:run
```
Uygulama `http://localhost:8080` adresinde açılır. İlk çalıştırmada tablolar boşsa varsayılan kullanıcılar (`eczaci` / `123456`, `admin` / `admin123`) ve örnek ilaç kayıtları otomatik oluşturulur.

## 8. Unit Testing
JUnit 5 ve Mockito ile `birim` etiketli test sınıfları ([`IlacYonetimiBirimTest`](src/test/java/com/eczane/birim/IlacYonetimiBirimTest.java), [`StokVeUyariBirimTest`](src/test/java/com/eczane/birim/StokVeUyariBirimTest.java), [`AiTestAjaniBirimTest`](src/test/java/com/eczane/birim/AiTestAjaniBirimTest.java)):
```bash
./mvnw test -Dgroups=birim
```

## 9. Integration Testing
Spring Boot Test, Spring Data JPA ve MockMvc ile `entegrasyon` etiketli testler ([`VeritabaniVeDepoEntegrasyonTest`](src/test/java/com/eczane/entegrasyon/VeritabaniVeDepoEntegrasyonTest.java), [`ServisVeControllerEntegrasyonTest`](src/test/java/com/eczane/entegrasyon/ServisVeControllerEntegrasyonTest.java)) izole test veritabanında çalışır:
```bash
./mvnw test -Dgroups=entegrasyon
```

## 10. Selenium Testing
Gerçek Chrome tarayıcısı üzerinde çalışan 10 E2E senaryosu ([`GirisVePanelSeleniumTest`](src/test/java/com/eczane/selenium/GirisVePanelSeleniumTest.java), [`IlacIslemleriSeleniumTest`](src/test/java/com/eczane/selenium/IlacIslemleriSeleniumTest.java), [`StokIslemleriSeleniumTest`](src/test/java/com/eczane/selenium/StokIslemleriSeleniumTest.java)):
```bash
./mvnw test -Dgroups=selenium
```

## 11. AI Agent
Gerçek LLM API'si üzerinden çalışan test analiz ajanı ([`AiTestAjaniServisi`](src/main/java/com/eczane/yapayzeka/AiTestAjaniServisi.java), [`AiTestAjaniCalistirici`](src/main/java/com/eczane/yapayzeka/AiTestAjaniCalistirici.java)):
- Gereksinim analizi, test senaryosu önerisi, mevcut test ve eksik kapsam incelemesi, test/log analizi ve hata tespiti yapar.
- Üretim veritabanına müdahale etmez; yalnızca proje dosyalarını ve Surefire raporlarını okur.
- Çalıştırmak için `.env` veya GitHub Secrets içine `AI_API_KEY` eklenmelidir:
  ```bash
  ./mvnw test-compile exec:java -Dexec.mainClass="com.eczane.yapayzeka.AiTestAjaniCalistirici"
  ```

## 12. CI/CD Pipeline
Pipeline sırası:
`Code Commit` -> `1. Build` -> `2. Unit Test` -> `3. Integration Test (PostgreSQL 15)` -> `4. Selenium E2E Test (Chrome)` -> `5. AI Agent Test` -> `6. Deploy`

Herhangi bir aşama başarısız olursa sonraki aşamalar durdurulur.

## 13. GitHub Actions
İş akışı dosyası: [`.github/workflows/ci-cd.yml`](.github/workflows/ci-cd.yml)
- Her aşamanın Surefire test raporları ve AI analiz çıktısı GitHub Actions artifact olarak saklanır.
- `AI_API_KEY` ve `RENDER_DEPLOY_HOOK` değerleri GitHub Repository Secrets üzerinden okunur.

## 14. Deploy Bilgileri
Üretim dağıtımı için [`Dockerfile`](Dockerfile) hazırlanmıştır. Tüm CI/CD aşamaları (`Build` -> `Unit Test` -> `Integration Test` -> `Selenium E2E Test` -> `AI Agent Test`) başarıyla tamamlandığında `deploy` işi:
- Üretim JAR paketini (`eczane-yonetim-sistemi-1.0.0.jar`) derler ve **GitHub Releases** üzerinde yayınlar,
- Docker imajını **GitHub Container Registry (GHCR)** (`ghcr.io/ahmet8elyusuf/eczane-yonetim-sistemi:latest`) üzerine yükler,
- Opsiyonel olarak `RENDER_DEPLOY_HOOK` tanımlıysa harici bulut dağıtımını da tetikler.

## 15. Test Sonuçları
Son tam yerel test koşumunda (`./mvnw clean test`):
- **Birim Testleri:** 15 / 15 başarılı
- **Entegrasyon Testleri:** 6 / 6 başarılı
- **Selenium E2E Testleri:** 10 / 10 başarılı
- **Toplam:** 31 / 31 başarılı

Detaylı raporlar [`raporlar/`](raporlar/genel-test-raporu.md) klasöründedir.
