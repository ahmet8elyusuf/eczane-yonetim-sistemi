# Eczane Yönetim Sistemi - Teknik Proje Dokümantasyonu

## 1. Mimari Genel Bakış
- **Varlık Katmanı (`com.eczane.varlik`):** `Ilac`, `StokHareketi`, `HareketTuru`, `Kullanici`, `Rol`, `Kategori`, `Tedarikci`, `Hasta`, `Doktor`, `Recete`, `ReceteKalemi`, `Satis`, `SatisKalemi`, `Siparis`, `SiparisKalemi`, `IslemKaydi`
- **Veri Erişim Katmanı (`com.eczane.depo`):** 12 JPA Repository arayüzü
- **İş Mantığı Katmanı (`com.eczane.servis`):** `IlacServisi`, `KullaniciDetayServisi`, `YonetimServisi`, `SatisVeReceteServisi`, `SiparisServisi`, `IslemKaydiServisi`
- **Denetleyici Katmanı (`com.eczane.kontrol`):** `GirisController`, `PanelController`, `IlacController`, `StokController`, `HastaController`, `KatalogController`, `SatisVeReceteController`, `SiparisController`, `YonetimController`, `YetkiVeHataController`, `AiAnalizController`
- **Yapay Zekâ Test Ajanı (`com.eczane.yapayzeka`):** `AiTestAjaniServisi`, `AiTestAjaniCalistirici`

## 2. Veritabanı (15 İlişkisel Tablo)
`ilaclar`, `stok_hareketleri`, `kullanicilar`, `roller`, `kategoriler`, `tedarikciler`, `hastalar`, `doktorlar`, `receteler`, `recete_kalemleri`, `satislar`, `satis_kalemleri`, `siparisler`, `siparis_kalemleri`, `islem_kayitlari`.

## 3. Roller ve Güvenlik (`GuvenlikYapilandirmasi`)
- `ADMIN`: Tüm yönetim ve denetim sayfaları (`/kullanicilar`, `/islem-kayitlari` dahil)
- `ECZACI`: İlaç, stok, reçete, sipariş, satış, hasta, kategori, tedarikçi, doktor ve AI ekranları
- `PERSONEL`: Panel, ilaç listeleme/arama, stok, satış, hasta kaydı ve uyarılar; yetkisiz sayfalarda `403` ve `/yetkisiz`
