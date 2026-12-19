# Selenium WebDriver E2E Test Raporu

- **Tarih:** 2026-12-19
- **Araçlar:** Selenium WebDriver 4.25.0 + Gerçek Chrome Tarayıcısı (`headless=new`)
- **Komut:** `.\mvnw.cmd test -Dgroups=selenium` (tam paket koşumu içinde doğrulandı)
- **Toplam Test:** 10 | **Başarılı:** 10 | **Başarısız:** 0 | **Hata:** 0 | **Atlanan:** 0

## Test Sınıfları ve Sonuçları

| Sınıf | Test Sayısı | Başarılı | Başarısız | Süre |
|---|---:|---:|---:|---:|
| `GirisVePanelSeleniumTest` | 4 | 4 | 0 | 6.639 s |
| `IlacIslemleriSeleniumTest` | 4 | 4 | 0 | 5.665 s |
| `StokIslemleriSeleniumTest` | 2 | 2 | 0 | 2.877 s |

## Kapsanan Başarılı Senaryolar

1. `GirisVePanelSeleniumTest.kullaniciGirisTesti` — Geçerli kullanıcı girişi ve kontrol paneline yönlendirme
2. `GirisVePanelSeleniumTest.hataliGirisTesti` — Hatalı şifre girişinde Türkçe hata mesajı görüntüleme
3. `GirisVePanelSeleniumTest.kritikStokUyarisiTesti` — Kritik stok uyarısının panelde görünmesi
4. `GirisVePanelSeleniumTest.sonKullanmaTarihiUyarisiTesti` — Son kullanma tarihi yaklaşan ilaç uyarısının panelde görünmesi
5. `IlacIslemleriSeleniumTest.ilacEklemeTesti` — Arayüzden yeni ilaç ekleme
6. `IlacIslemleriSeleniumTest.ilacGuncellemeTesti` — Arayüzden mevcut ilacı güncelleme
7. `IlacIslemleriSeleniumTest.ilacSilmeTesti` — Onay penceresi (`alert`) ile arayüzden ilaç silme
8. `IlacIslemleriSeleniumTest.ilacAramaTesti` — Arama kutusundan ilaç filtreleme
9. `StokIslemleriSeleniumTest.stokArtirmaTesti` — Arayüzden stok artırma ve hareket tablosu kontrolü
10. `StokIslemleriSeleniumTest.stokAzaltmaTesti` — Arayüzden stok azaltma ve hareket tablosu kontrolü

## Başarısız Testler

Başarısız veya hatalı test bulunmamaktadır.
