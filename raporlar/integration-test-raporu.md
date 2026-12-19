# Entegrasyon Testi (Integration Test) Raporu

- **Tarih:** 2026-12-19
- **Araçlar:** Spring Boot Test + Spring Data JPA + MockMvc + İzole Test Veritabanı (H2 PostgreSQL Modu; CI'da PostgreSQL 15 servisi)
- **Komut:** `.\mvnw.cmd test -Dgroups=entegrasyon` (tam paket koşumu içinde doğrulandı)
- **Toplam Test:** 6 | **Başarılı:** 6 | **Başarısız:** 0 | **Hata:** 0 | **Atlanan:** 0

## Test Sınıfları ve Sonuçları

| Sınıf | Test Sayısı | Başarılı | Başarısız | Süre |
|---|---:|---:|---:|---:|
| `VeritabaniVeDepoEntegrasyonTest` | 4 | 4 | 0 | 1.090 s |
| `ServisVeControllerEntegrasyonTest` | 2 | 2 | 0 | 6.131 s |

## Kapsanan Başarılı Senaryolar

1. `VeritabaniVeDepoEntegrasyonTest.veritabaniBaglantisiDogrulanir` — Veritabanı bağlantısı (`SELECT 1` ve metadata doğrulaması)
2. `VeritabaniVeDepoEntegrasyonTest.repositoryIslemleriCalisir` — Repository sorguları (`existsByBarkod`, `findByBarkod`, `kritikStoklariGetir`, `findByKullaniciAdi`)
3. `VeritabaniVeDepoEntegrasyonTest.veritabaninaKaydetmeVeOkumaCalisir` — Veritabanına veri kaydetme ve okuma
4. `VeritabaniVeDepoEntegrasyonTest.ilacBilgisiGuncellemeCalisir` — İlaç bilgilerinin güncellenmesi
5. `ServisVeControllerEntegrasyonTest.stokHareketiKaydetmeCalisir` — Service katmanı ve stok hareketlerinin (`GIRIS`/`CIKIS`) veritabanına kaydedilmesi
6. `ServisVeControllerEntegrasyonTest.controllerIslemleriCalisir` — Controller (`/panel`, `/ilaclar/yeni`, `/ilaclar?arama=...`, `/stok/artir`) işlemleri

## Ek Doğrulama (Canlı PostgreSQL `ydg`)

- Uygulama JAR paketi (`target/eczane-yonetim-sistemi-1.0.0.jar`) yerel PostgreSQL `ydg` veritabanına bağlanarak başlatılmış, `/giris` uç noktasından `HTTP 200` yanıtı alınmış ve `kullanicilar` (`eczaci`, `admin`) ile `ilaclar` tablolarındaki kayıtlar `psql` ile doğrulanmıştır.

## Başarısız Testler

Başarısız veya hatalı test bulunmamaktadır.
