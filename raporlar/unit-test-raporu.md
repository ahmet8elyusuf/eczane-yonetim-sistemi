# Birim Test (Unit Test) Raporu

- **Tarih:** 2026-12-19
- **Araçlar:** JUnit 5 + Mockito
- **Komut:** `.\mvnw.cmd test -Dgroups=birim` (tam paket koşumu içinde doğrulandı)
- **Toplam Test:** 15 | **Başarılı:** 15 | **Başarısız:** 0 | **Hata:** 0 | **Atlanan:** 0

## Test Sınıfları ve Sonuçları

| Sınıf | Test Sayısı | Başarılı | Başarısız | Süre |
|---|---:|---:|---:|---:|
| `IlacYonetimiBirimTest` | 7 | 7 | 0 | 1.168 s |
| `StokVeUyariBirimTest` | 6 | 6 | 0 | 0.049 s |
| `AiTestAjaniBirimTest` | 2 | 2 | 0 | 0.417 s |

## Kapsanan Başarılı Senaryolar

1. `IlacYonetimiBirimTest.ilacEkleBasarili` — Geçerli ilaç ekleme
2. `IlacYonetimiBirimTest.ilacEkleAyniBarkoduEngeller` — Aynı barkod engelleme
3. `IlacYonetimiBirimTest.ilacGuncelleBasarili` — İlaç güncelleme
4. `IlacYonetimiBirimTest.ilacGuncelleBaskaBarkoduEngeller` — Güncellemede barkod çakışması engelleme
5. `IlacYonetimiBirimTest.ilacSilBasarili` — İlaç silme
6. `IlacYonetimiBirimTest.ilacAraBasarili` — İlaç arama ve boş aramada tüm kayıtlar
7. `IlacYonetimiBirimTest.gecersizVeriGirisleriEngellenir` — Boş ad, negatif fiyat, null ve bulunamayan ID kontrolü
8. `StokVeUyariBirimTest.stokArtirBasarili` — Stok artırma ve `GIRIS` hareketi kaydı
9. `StokVeUyariBirimTest.stokAzaltBasarili` — Stok azaltma ve `CIKIS` hareketi kaydı
10. `StokVeUyariBirimTest.stokAzaltYetersizStokEngellenir` — Yetersiz stok kontrolü
11. `StokVeUyariBirimTest.negatifStokEngelleme` — Negatif stok ve sıfır/negatif hareket engelleme
12. `StokVeUyariBirimTest.kritikStokKontrolu` — Kritik stok kontrolü
13. `StokVeUyariBirimTest.sonKullanmaTarihiKontrolu` — Son kullanma tarihi kontrolü
14. `AiTestAjaniBirimTest.apiAnahtariYokkenDurustUyariDoner` — API anahtarı yokken sahte çıktı üretmeme
15. `AiTestAjaniBirimTest.projeBaglamiOkumaCalisir` — Salt okunur test/gereksinim bağlamı okuma

## Başarısız Testler

Başarısız veya hatalı test bulunmamaktadır.
