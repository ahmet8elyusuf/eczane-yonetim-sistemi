# Eczane Yönetim Sistemi

## 1. Proje Adı
**Eczane Yönetim Sistemi** (`eczane-yonetim-sistemi`)

## 2. Projenin Amacı
Yazılım Doğrulama ve Geçerleme dersi kapsamında geliştirilen bu proje; eczane ilaç kayıtlarını, stok giriş/çıkış hareketlerini, hasta/doktor/reçete, satış, tedarikçi sipariş ve rol bazlı kullanıcı yetkilerini 15 ilişkisel PostgreSQL tablosu ve 20 ekran üzerinden yöneten; JUnit 5, Mockito, entegrasyon testleri, Selenium WebDriver E2E testleri, gerçek Gemini AI test ajanı ve GitHub Actions CI/CD süreçlerini eksiksiz uygulayan bir Java web uygulamasıdır.

## 3. Kullanılan Teknolojiler
- **Dil ve Çatı:** Java 17, Spring Boot 3.3.6 (Spring MVC, Spring Data JPA, Spring Security, Bean Validation)
- **Derleme ve Bağımlılık Yönetimi:** Maven & Maven Wrapper (`mvnw` / `mvnw.cmd`)
- **Veritabanı:** PostgreSQL (yerel geliştirme/üretim) ve H2 PostgreSQL modu (izole test profili)
- **Arayüz:** Thymeleaf, HTML5, CSS3, JavaScript
- **Test Araçları:** JUnit 5, Mockito, Spring Boot Test, MockMvc, Selenium WebDriver 4.25.0 (Chrome)
- **Yapay Zekâ Test Ajanı:** Gerçek LLM API istemcisi (`java.net.http.HttpClient` + Gemini / OpenAI / Groq / Ollama desteği)
- **CI/CD ve Sürüm Kontrolü:** Git, GitHub, GitHub Actions, Docker, GHCR & GitHub Releases

## 4. Projenin Özellikleri, Ekranlar ve Roller
### Kullanıcı Rolleri (`ADMIN`, `ECZACI`, `PERSONEL`)
- **`ADMIN`** (`admin` / `admin123`): Tüm ekranlara + Kullanıcı & Rol Yönetimi (`/kullanicilar`) ve Sistem İşlem Kayıtları (`/islem-kayitlari`) ekranlarına erişir.
- **`ECZACI`** (`eczaci` / `123456`): İlaç ekleme/güncelleme/silme, stok, kategoriler, tedarikçiler, doktorlar, reçeteler, siparişler, satışlar, hastalar ve AI Test Ajanı ekranlarına erişir (`ADMIN` sayfalarında `403` alır).
- **`PERSONEL`** (`personel` / `123456`): Kontrol paneli, ilaç listeleme/arama, stok, satış yapma, hasta kayıt ve uyarılar ekranlarına erişir; ilaç ekleme/silme, reçete, sipariş ve yönetim ekranlarında `403` ile `/yetkisiz` sayfasına yönlendirilir.

### Ekranlar (20 Ekran)
1. Giriş (`/giris`) | 2. Kontrol Paneli (`/panel`) | 3. İlaç Listesi & Arama (`/ilaclar`) | 4. İlaç Formu (`/ilaclar/yeni`, `/ilaclar/duzenle/{id}`) | 5. Stok İşlemleri (`/stok`) | 6. Uyarılar (`/uyarilar`) | 7. Satış Listesi (`/satislar`) | 8. Yeni Satış (`/satislar/yeni`) | 9. Hasta Listesi (`/hastalar`) | 10. Hasta Formu (`/hastalar/yeni`, `/hastalar/duzenle/{id}`) | 11. Doktorlar (`/doktorlar`) | 12. Reçete Listesi (`/receteler`) | 13. Yeni Reçete (`/receteler/yeni`) | 14. Kategoriler (`/kategoriler`) | 15. Tedarikçiler (`/tedarikciler`) | 16. Tedarikçi Siparişleri (`/siparisler`) | 17. AI Test Ajanı (`/ai-analiz`) | 18. Kullanıcı Yönetimi (`/kullanicilar`) | 19. İşlem Kayıtları (`/islem-kayitlari`) | 20. Yetkisiz Erişim (`/yetkisiz`)

## 5. Veritabanı Yapısı (15 İlişkisel Tablo)
Şema dosyası: [`src/main/resources/schema.sql`](src/main/resources/schema.sql)

`ilaclar`, `stok_hareketleri`, `kullanicilar`, `roller`, `kategoriler`, `tedarikciler`, `hastalar`, `doktorlar`, `receteler`, `recete_kalemleri`, `satislar`, `satis_kalemleri`, `siparisler`, `siparis_kalemleri`, `islem_kayitlari`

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
   AI_MODEL=gemini-3.5-flash-lite
   ```
4. Projeyi derleyin:
   ```bash
   ./mvnw clean compile
   ```

## 7. Projenin Çalıştırılması
```bash
./mvnw spring-boot:run
```
Uygulama `http://localhost:8080` adresinde açılır.

## 8. Unit Testing (28 Test)
```bash
./mvnw test -Dgroups=birim
```
(`IlacYonetimiBirimTest`: 7, `StokVeUyariBirimTest`: 6, `SatisVeSiparisBirimTest`: 6, `KullaniciVeYonetimBirimTest`: 4, `AiTestAjaniBirimTest`: 5)

## 9. Integration Testing (16 Test)
```bash
./mvnw test -Dgroups=entegrasyon
```
(`VeritabaniVeDepoEntegrasyonTest`: 6, `ServisVeControllerEntegrasyonTest`: 6, `YetkilendirmeEntegrasyonTest`: 4)

## 10. Selenium Testing (21 Test)
```bash
./mvnw test -Dgroups=selenium
```
(`GirisVePanelSeleniumTest`: 6, `IlacIslemleriSeleniumTest`: 5, `StokIslemleriSeleniumTest`: 3, `SatisVeHastaSeleniumTest`: 3, `YonetimVeSiparisSeleniumTest`: 4)

## 11. AI Agent (5 Birim Test + Gerçek Gemini CLI Çalıştırma)
```bash
./mvnw test-compile exec:java -Dexec.mainClass="com.eczane.yapayzeka.AiTestAjaniCalistirici"
```

## 12. CI/CD Pipeline & 13. GitHub Actions
[`.github/workflows/ci-cd.yml`](.github/workflows/ci-cd.yml):
`Code Commit` -> `1. Build` -> `2. Unit Test` -> `3. Integration Test (PostgreSQL 15)` -> `4. Selenium E2E Test (Chrome)` -> `5. AI Agent Test (Gemini)` -> `6. Deploy`

## 14. Deploy Bilgileri
[`Dockerfile`](Dockerfile) üzerinden derlenen uygulama tüm test ve AI aşamaları geçtikten sonra:
- Üretim JAR paketi **GitHub Releases** üzerinde yayınlanır,
- Docker imajı **GitHub Container Registry (GHCR)** (`ghcr.io/ahmet8elyusuf/eczane-yonetim-sistemi:latest`) adresine yüklenir,
- `RENDER_DEPLOY_HOOK` tanımlıysa bulut dağıtımı da tetiklenir.

## 15. Test Sonuçları
Son tam yerel test koşumunda (`./mvnw clean test`):
- **Birim Testleri:** 28 / 28 başarılı (5 AI Agent testi dahil)
- **Entegrasyon Testleri:** 16 / 16 başarılı
- **Selenium E2E Testleri:** 21 / 21 başarılı
- **Toplam:** 65 / 65 başarılı

Detaylı raporlar [`raporlar/`](raporlar/genel-test-raporu.md) klasöründedir.
