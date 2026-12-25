package com.eczane.servis;

import com.eczane.depo.DoktorRepository;
import com.eczane.depo.HastaRepository;
import com.eczane.depo.KategoriRepository;
import com.eczane.depo.KullaniciRepository;
import com.eczane.depo.RolRepository;
import com.eczane.depo.TedarikciRepository;
import com.eczane.istisna.IsKuraliIstisnasi;
import com.eczane.varlik.Doktor;
import com.eczane.varlik.Hasta;
import com.eczane.varlik.Kategori;
import com.eczane.varlik.Kullanici;
import com.eczane.varlik.Rol;
import com.eczane.varlik.Tedarikci;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// خدمة إدارة الكيانات المساندة: المستخدمين، الأدوار، التصنيفات، الموردين، المرضى والأطباء
@Service
public class YonetimServisi {

    private final KullaniciRepository kullaniciDeposu;
    private final RolRepository rolDeposu;
    private final KategoriRepository kategoriDeposu;
    private final TedarikciRepository tedarikciDeposu;
    private final HastaRepository hastaDeposu;
    private final DoktorRepository doktorDeposu;
    private final PasswordEncoder sifreKodlayici;

    public YonetimServisi(KullaniciRepository kullaniciDeposu,
                          RolRepository rolDeposu,
                          KategoriRepository kategoriDeposu,
                          TedarikciRepository tedarikciDeposu,
                          HastaRepository hastaDeposu,
                          DoktorRepository doktorDeposu,
                          PasswordEncoder sifreKodlayici) {
        this.kullaniciDeposu = kullaniciDeposu;
        this.rolDeposu = rolDeposu;
        this.kategoriDeposu = kategoriDeposu;
        this.tedarikciDeposu = tedarikciDeposu;
        this.hastaDeposu = hastaDeposu;
        this.doktorDeposu = doktorDeposu;
        this.sifreKodlayici = sifreKodlayici;
    }

    // --- المستخدمون والأدوار ---

    @Transactional(readOnly = true)
    public List<Kullanici> tumKullanicilariGetir() {
        return kullaniciDeposu.findAllByOrderByKullaniciAdiAsc();
    }

    @Transactional(readOnly = true)
    public List<Rol> tumRolleriGetir() {
        return rolDeposu.findAllByOrderByRolAdiAsc();
    }

    // إضافة مستخدم جديد مع تشفير كلمة المرور باستخدام BCrypt
    @Transactional
    public Kullanici kullaniciEkle(String kullaniciAdi, String hamSifre, String rol) {
        if (kullaniciAdi == null || kullaniciAdi.trim().isEmpty()) {
            throw new IsKuraliIstisnasi("Kullanıcı adı boş olamaz.");
        }
        if (hamSifre == null || hamSifre.trim().length() < 4) {
            throw new IsKuraliIstisnasi("Şifre en az 4 karakter olmalıdır.");
        }
        if (rol == null || rol.trim().isEmpty()) {
            throw new IsKuraliIstisnasi("Rol seçimi zorunludur.");
        }
        String temizAd = kullaniciAdi.trim();
        if (kullaniciDeposu.existsByKullaniciAdi(temizAd)) {
            throw new IsKuraliIstisnasi("Bu kullanıcı adı zaten kayıtlı: " + temizAd);
        }
        String temizRol = rol.trim().toUpperCase();
        return kullaniciDeposu.save(new Kullanici(temizAd, sifreKodlayici.encode(hamSifre.trim()), temizRol));
    }

    @Transactional
    public void kullaniciSil(Long id) {
        Kullanici kullanici = kullaniciDeposu.findById(id)
                .orElseThrow(() -> new IsKuraliIstisnasi("Kullanıcı bulunamadı."));
        if ("admin".equalsIgnoreCase(kullanici.getKullaniciAdi())) {
            throw new IsKuraliIstisnasi("Ana admin kullanıcısı silinemez.");
        }
        kullaniciDeposu.delete(kullanici);
    }

    @Transactional
    public Rol rolEkle(Rol rol) {
        if (rol == null || rol.getRolAdi() == null || rol.getRolAdi().trim().isEmpty()) {
            throw new IsKuraliIstisnasi("Rol adı boş olamaz.");
        }
        String temizAd = rol.getRolAdi().trim().toUpperCase();
        if (rolDeposu.existsByRolAdi(temizAd)) {
            throw new IsKuraliIstisnasi("Bu rol zaten tanımlı: " + temizAd);
        }
        rol.setRolAdi(temizAd);
        return rolDeposu.save(rol);
    }

    // --- التصنيفات ---

    @Transactional(readOnly = true)
    public List<Kategori> tumKategorileriGetir() {
        return kategoriDeposu.findAllByOrderByKategoriAdiAsc();
    }

    @Transactional
    public Kategori kategoriEkle(Kategori kategori) {
        if (kategori == null || kategori.getKategoriAdi() == null || kategori.getKategoriAdi().trim().isEmpty()) {
            throw new IsKuraliIstisnasi("Kategori adı boş olamaz.");
        }
        String temizAd = kategori.getKategoriAdi().trim();
        if (kategoriDeposu.existsByKategoriAdiIgnoreCase(temizAd)) {
            throw new IsKuraliIstisnasi("Bu kategori zaten mevcut: " + temizAd);
        }
        kategori.setKategoriAdi(temizAd);
        return kategoriDeposu.save(kategori);
    }

    @Transactional
    public void kategoriSil(Long id) {
        if (!kategoriDeposu.existsById(id)) {
            throw new IsKuraliIstisnasi("Kategori bulunamadı.");
        }
        kategoriDeposu.deleteById(id);
    }

    // --- الموردون ---

    @Transactional(readOnly = true)
    public List<Tedarikci> tumTedarikcileriGetir() {
        return tedarikciDeposu.findAllByOrderByTedarikciAdiAsc();
    }

    @Transactional
    public Tedarikci tedarikciEkle(Tedarikci tedarikci) {
        if (tedarikci == null || tedarikci.getTedarikciAdi() == null || tedarikci.getTedarikciAdi().trim().isEmpty()) {
            throw new IsKuraliIstisnasi("Tedarikçi adı boş olamaz.");
        }
        String temizAd = tedarikci.getTedarikciAdi().trim();
        if (tedarikciDeposu.existsByTedarikciAdiIgnoreCase(temizAd)) {
            throw new IsKuraliIstisnasi("Bu tedarikçi zaten kayıtlı: " + temizAd);
        }
        tedarikci.setTedarikciAdi(temizAd);
        return tedarikciDeposu.save(tedarikci);
    }

    @Transactional
    public void tedarikciSil(Long id) {
        if (!tedarikciDeposu.existsById(id)) {
            throw new IsKuraliIstisnasi("Tedarikçi bulunamadı.");
        }
        tedarikciDeposu.deleteById(id);
    }

    // --- المرضى ---

    @Transactional(readOnly = true)
    public List<Hasta> hastaAra(String arama) {
        if (arama == null || arama.trim().isEmpty()) {
            return hastaDeposu.findAllByOrderByAdSoyadAsc();
        }
        String temiz = arama.trim();
        return hastaDeposu.findByAdSoyadContainingIgnoreCaseOrTcNoContainingOrderByAdSoyadAsc(temiz, temiz);
    }

    @Transactional(readOnly = true)
    public Hasta hastaGetir(Long id) {
        return hastaDeposu.findById(id)
                .orElseThrow(() -> new IsKuraliIstisnasi("Hasta bulunamadı. ID: " + id));
    }

    @Transactional
    public Hasta hastaEkle(Hasta hasta) {
        if (hasta == null || hasta.getTcNo() == null || hasta.getTcNo().trim().length() != 11) {
            throw new IsKuraliIstisnasi("TC Kimlik No 11 haneli olmalıdır.");
        }
        String temizTc = hasta.getTcNo().trim();
        if (hastaDeposu.existsByTcNo(temizTc)) {
            throw new IsKuraliIstisnasi("Bu TC Kimlik No ile kayıtlı hasta zaten var: " + temizTc);
        }
        hasta.setTcNo(temizTc);
        hasta.setAdSoyad(hasta.getAdSoyad().trim());
        return hastaDeposu.save(hasta);
    }

    @Transactional
    public Hasta hastaGuncelle(Long id, Hasta guncel) {
        Hasta mevcut = hastaGetir(id);
        String temizTc = guncel.getTcNo().trim();
        if (temizTc.length() != 11) {
            throw new IsKuraliIstisnasi("TC Kimlik No 11 haneli olmalıdır.");
        }
        if (hastaDeposu.existsByTcNoAndIdNot(temizTc, id)) {
            throw new IsKuraliIstisnasi("Bu TC Kimlik No başka bir hastaya ait.");
        }
        mevcut.setAdSoyad(guncel.getAdSoyad().trim());
        mevcut.setTcNo(temizTc);
        mevcut.setTelefon(guncel.getTelefon().trim());
        mevcut.setDogumTarihi(guncel.getDogumTarihi());
        return hastaDeposu.save(mevcut);
    }

    @Transactional
    public void hastaSil(Long id) {
        Hasta hasta = hastaGetir(id);
        hastaDeposu.delete(hasta);
    }

    // --- الأطباء ---

    @Transactional(readOnly = true)
    public List<Doktor> tumDoktorlariGetir() {
        return doktorDeposu.findAllByOrderByAdSoyadAsc();
    }

    @Transactional
    public Doktor doktorEkle(Doktor doktor) {
        if (doktor == null || doktor.getDiplomaNo() == null || doktor.getDiplomaNo().trim().isEmpty()) {
            throw new IsKuraliIstisnasi("Diploma numarası zorunludur.");
        }
        String temizDiploma = doktor.getDiplomaNo().trim();
        if (doktorDeposu.existsByDiplomaNo(temizDiploma)) {
            throw new IsKuraliIstisnasi("Bu diploma numarası ile kayıtlı doktor mevcut: " + temizDiploma);
        }
        doktor.setDiplomaNo(temizDiploma);
        doktor.setAdSoyad(doktor.getAdSoyad().trim());
        return doktorDeposu.save(doktor);
    }

    @Transactional
    public void doktorSil(Long id) {
        if (!doktorDeposu.existsById(id)) {
            throw new IsKuraliIstisnasi("Doktor bulunamadı.");
        }
        doktorDeposu.deleteById(id);
    }
}
