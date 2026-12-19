package com.eczane.depo;

import com.eczane.varlik.Kullanici;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// مستودع البيانات للتعامل مع جدول المستخدمين
@Repository
public interface KullaniciRepository extends JpaRepository<Kullanici, Long> {

    // البحث عن مستخدم باسم المستخدم
    Optional<Kullanici> findByKullaniciAdi(String kullaniciAdi);
}
