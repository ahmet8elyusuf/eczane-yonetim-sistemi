# Eczane Yönetim Sistemi - Teknik Proje Dokümantasyonu

## 1. Mimari Genel Bakış
Uygulama katmanlı Spring Boot mimarisi ile tasarlanmıştır:
- **Varlık Katmanı (`com.eczane.varlik`):** `Ilac`, `StokHareketi`, `Kullanici`, `HareketTuru`
- **Veri Erişim Katmanı (`com.eczane.depo`):** `IlacRepository`, `StokHareketRepository`, `KullaniciRepository`
- **İş Mantığı Katmanı (`com.eczane.servis`):** `IlacServisi`, `KullaniciDetayServisi`
- **Denetleyici Katmanı (`com.eczane.kontrol`):** `GirisController`, `PanelController`, `IlacController`, `StokController`, `AiAnalizController`
- **Yapay Zekâ Test Ajanı (`com.eczane.yapayzeka`):** `AiTestAjaniServisi`, `AiTestAjaniCalistirici`
- **Güvenlik ve Yapılandırma (`com.eczane.yapilandirma`):** `GuvenlikYapilandirmasi`, `OrtamYukleyici`, `VeriBaslatici`

## 2. İş Kuralları ve Doğrulamalar
- İlaç adı, barkod, kategori, stok miktarı, minimum stok, son kullanma tarihi ve fiyat zorunludur.
- Barkod alanı benzersizdir; aynı barkodla kayıt veya başka ilacın barkoduna güncelleme engellenir.
- Stok miktarı, minimum stok ve fiyat negatif olamaz.
- Stok azaltma işleminde mevcut stoktan büyük miktar düşülemez (`IsKuraliIstisnasi`).
- Her stok artırma/azaltma işlemi `stok_hareketleri` tablosuna tarih ve açıklama ile kaydedilir.
- Kullanıcı parolaları `BCryptPasswordEncoder` ile hashlenerek saklanır.

## 3. Test Stratejisi
- **Birim Testleri (`@Tag("birim")`):** Veritabanı ve ağ bağımlılığı olmadan Mockito ile iş kurallarını doğrular.
- **Entegrasyon Testleri (`@Tag("entegrasyon")`):** Veritabanı bağlantısı, JPA sorguları, servis işlemleri ve MockMvc denetleyici akışlarını izole test profilinde doğrular (`application-test.properties`).
- **Selenium E2E Testleri (`@Tag("selenium")`):** Rastgele portta açılan uygulama ve gerçek Chrome tarayıcısı üzerinden kullanıcı senaryolarını uçtan uca doğrular.
- **AI Test Ajanı:** Test dosyalarını ve Surefire çıktılarını gerçek LLM modeline göndererek eksik senaryo, risk ve hata analizi üretir.
