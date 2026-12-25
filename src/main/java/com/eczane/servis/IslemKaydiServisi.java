package com.eczane.servis;

import com.eczane.depo.IslemKaydiRepository;
import com.eczane.varlik.IslemKaydi;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// خدمة تسجيل ومراقبة عمليات المستخدمين في النظام
@Service
public class IslemKaydiServisi {

    private final IslemKaydiRepository islemKaydiDeposu;

    public IslemKaydiServisi(IslemKaydiRepository islemKaydiDeposu) {
        this.islemKaydiDeposu = islemKaydiDeposu;
    }

    // حفظ سجل عملية جديدة مع تحديد المستخدم الحالي تلقائياً
    @Transactional
    public IslemKaydi kaydet(String islemTuru, String detay) {
        String kullaniciAdi = aktifKullaniciAdi();
        return islemKaydiDeposu.save(new IslemKaydi(kullaniciAdi, islemTuru, detay));
    }

    // جلب كافة سجلات العمليات مرتبة من الأحدث
    @Transactional(readOnly = true)
    public List<IslemKaydi> tumKayitlariGetir() {
        return islemKaydiDeposu.findAllByOrderByIslemTarihiDesc();
    }

    private String aktifKullaniciAdi() {
        Authentication kimlik = SecurityContextHolder.getContext().getAuthentication();
        if (kimlik == null || !kimlik.isAuthenticated() || "anonymousUser".equals(kimlik.getName())) {
            return "sistem";
        }
        return kimlik.getName();
    }
}
