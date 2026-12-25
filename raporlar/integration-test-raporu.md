# Entegrasyon Testi (Integration Test) Raporu

- **Tarih:** 2026-12-25
- **Araçlar:** Spring Boot Test + Spring Data JPA + MockMvc + İzole Test Veritabanı (H2 PostgreSQL Modu; CI'da PostgreSQL 15 servisi)
- **Komut:** `.\mvnw.cmd test -Dgroups=entegrasyon` (tam paket koşumu içinde doğrulandı)
- **Toplam Test:** 16 | **Başarılı:** 16 | **Başarısız:** 0 | **Hata:** 0 | **Atlanan:** 0

## Test Sınıfları ve Sonuçları

| Sınıf | Test Sayısı | Başarılı | Başarısız | Süre |
|---|---:|---:|---:|---:|
| `VeritabaniVeDepoEntegrasyonTest` | 6 | 6 | 0 | 0.597 s |
| `ServisVeControllerEntegrasyonTest` | 6 | 6 | 0 | 7.278 s |
| `YetkilendirmeEntegrasyonTest` | 4 | 4 | 0 | 0.244 s |

## Kapsam Özeti

- 15 tablonun tamamının veritabanında varlığı ve ilişkisel bütünlüğü
- Rol, Kategori, Tedarikçi, Hasta, Doktor, Reçete, Satış, Sipariş ve İşlem Kaydı entegrasyonu
- `ADMIN`, `ECZACI` ve `PERSONEL` rolleri için gerçek URL erişim ve `403 Forbidden` yetkilendirme doğrulaması

## Başarısız Testler

Başarısız veya hatalı test bulunmamaktadır.
