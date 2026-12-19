-- Veritabanı şeması: İlaçlar, Stok Hareketleri ve Kullanıcılar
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
