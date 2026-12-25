-- Veritabanı şeması: Eczane Yönetim Sistemi (15 ilişkisel tablo)
CREATE TABLE IF NOT EXISTS ilaclar (
    id BIGSERIAL PRIMARY KEY,
    ilac_adi VARCHAR(150) NOT NULL CHECK (char_length(trim(ilac_adi)) > 0),
    barkod VARCHAR(64) NOT NULL UNIQUE CHECK (char_length(trim(barkod)) > 0),
    kategori VARCHAR(100) NOT NULL CHECK (char_length(trim(kategori)) > 0),
    stok_miktari INTEGER NOT NULL CHECK (stok_miktari >= 0),
    minimum_stok INTEGER NOT NULL CHECK (minimum_stok >= 0),
    son_kullanma_tarihi DATE NOT NULL,
    fiyat NUMERIC(12, 2) NOT NULL CHECK (fiyat >= 0)
);

CREATE TABLE IF NOT EXISTS stok_hareketleri (
    id BIGSERIAL PRIMARY KEY,
    ilac_id BIGINT NOT NULL REFERENCES ilaclar(id) ON DELETE CASCADE,
    hareket_turu VARCHAR(30) NOT NULL CHECK (hareket_turu IN ('GIRIS', 'CIKIS')),
    miktar INTEGER NOT NULL CHECK (miktar > 0),
    islem_tarihi TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    aciklama VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS kullanicilar (
    id BIGSERIAL PRIMARY KEY,
    kullanici_adi VARCHAR(80) NOT NULL UNIQUE CHECK (char_length(trim(kullanici_adi)) > 0),
    sifre VARCHAR(255) NOT NULL,
    rol VARCHAR(40) NOT NULL
);

CREATE TABLE IF NOT EXISTS roller (
    id BIGSERIAL PRIMARY KEY,
    rol_adi VARCHAR(40) NOT NULL UNIQUE CHECK (char_length(trim(rol_adi)) > 0),
    aciklama VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS kategoriler (
    id BIGSERIAL PRIMARY KEY,
    kategori_adi VARCHAR(100) NOT NULL UNIQUE CHECK (char_length(trim(kategori_adi)) > 0),
    aciklama VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS tedarikciler (
    id BIGSERIAL PRIMARY KEY,
    tedarikci_adi VARCHAR(150) NOT NULL UNIQUE CHECK (char_length(trim(tedarikci_adi)) > 0),
    telefon VARCHAR(30) NOT NULL,
    eposta VARCHAR(120),
    adres VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS hastalar (
    id BIGSERIAL PRIMARY KEY,
    ad_soyad VARCHAR(120) NOT NULL CHECK (char_length(trim(ad_soyad)) > 0),
    tc_no VARCHAR(11) NOT NULL UNIQUE CHECK (char_length(trim(tc_no)) = 11),
    telefon VARCHAR(30) NOT NULL,
    dogum_tarihi DATE
);

CREATE TABLE IF NOT EXISTS doktorlar (
    id BIGSERIAL PRIMARY KEY,
    ad_soyad VARCHAR(120) NOT NULL CHECK (char_length(trim(ad_soyad)) > 0),
    uzmanlik VARCHAR(100) NOT NULL,
    diploma_no VARCHAR(50) NOT NULL UNIQUE CHECK (char_length(trim(diploma_no)) > 0)
);

CREATE TABLE IF NOT EXISTS receteler (
    id BIGSERIAL PRIMARY KEY,
    recete_no VARCHAR(50) NOT NULL UNIQUE CHECK (char_length(trim(recete_no)) > 0),
    hasta_id BIGINT NOT NULL REFERENCES hastalar(id) ON DELETE RESTRICT,
    doktor_id BIGINT NOT NULL REFERENCES doktorlar(id) ON DELETE RESTRICT,
    recete_tarihi DATE NOT NULL,
    durum VARCHAR(30) NOT NULL,
    aciklama VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS recete_kalemleri (
    id BIGSERIAL PRIMARY KEY,
    recete_id BIGINT NOT NULL REFERENCES receteler(id) ON DELETE CASCADE,
    ilac_id BIGINT NOT NULL REFERENCES ilaclar(id) ON DELETE RESTRICT,
    miktar INTEGER NOT NULL CHECK (miktar > 0),
    kullanim_talimati VARCHAR(200)
);

CREATE TABLE IF NOT EXISTS satislar (
    id BIGSERIAL PRIMARY KEY,
    satis_no VARCHAR(50) NOT NULL UNIQUE CHECK (char_length(trim(satis_no)) > 0),
    hasta_id BIGINT REFERENCES hastalar(id) ON DELETE SET NULL,
    recete_id BIGINT REFERENCES receteler(id) ON DELETE SET NULL,
    kullanici_id BIGINT REFERENCES kullanicilar(id) ON DELETE SET NULL,
    satis_tarihi TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    toplam_tutar NUMERIC(12, 2) NOT NULL CHECK (toplam_tutar >= 0),
    odeme_turu VARCHAR(30) NOT NULL
);

CREATE TABLE IF NOT EXISTS satis_kalemleri (
    id BIGSERIAL PRIMARY KEY,
    satis_id BIGINT NOT NULL REFERENCES satislar(id) ON DELETE CASCADE,
    ilac_id BIGINT NOT NULL REFERENCES ilaclar(id) ON DELETE RESTRICT,
    miktar INTEGER NOT NULL CHECK (miktar > 0),
    birim_fiyat NUMERIC(12, 2) NOT NULL CHECK (birim_fiyat >= 0),
    ara_toplam NUMERIC(12, 2) NOT NULL CHECK (ara_toplam >= 0)
);

CREATE TABLE IF NOT EXISTS siparisler (
    id BIGSERIAL PRIMARY KEY,
    siparis_no VARCHAR(50) NOT NULL UNIQUE CHECK (char_length(trim(siparis_no)) > 0),
    tedarikci_id BIGINT NOT NULL REFERENCES tedarikciler(id) ON DELETE RESTRICT,
    siparis_tarihi TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    durum VARCHAR(30) NOT NULL,
    toplam_tutar NUMERIC(12, 2) NOT NULL CHECK (toplam_tutar >= 0),
    aciklama VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS siparis_kalemleri (
    id BIGSERIAL PRIMARY KEY,
    siparis_id BIGINT NOT NULL REFERENCES siparisler(id) ON DELETE CASCADE,
    ilac_id BIGINT NOT NULL REFERENCES ilaclar(id) ON DELETE RESTRICT,
    miktar INTEGER NOT NULL CHECK (miktar > 0),
    birim_maliyet NUMERIC(12, 2) NOT NULL CHECK (birim_maliyet >= 0)
);

CREATE TABLE IF NOT EXISTS islem_kayitlari (
    id BIGSERIAL PRIMARY KEY,
    kullanici_adi VARCHAR(80) NOT NULL,
    islem_turu VARCHAR(60) NOT NULL,
    detay VARCHAR(300) NOT NULL,
    islem_tarihi TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
