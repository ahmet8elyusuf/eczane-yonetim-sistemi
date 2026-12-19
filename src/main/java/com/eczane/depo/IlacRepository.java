package com.eczane.depo;

import com.eczane.varlik.Ilac;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

// مستودع البيانات للتعامل مع جدول الأدوية في قاعدة البيانات
@Repository
public interface IlacRepository extends JpaRepository<Ilac, Long> {

    // البحث عن دواء باستخدام رقم الباركود
    Optional<Ilac> findByBarkod(String barkod);

    // التحقق من وجود باركود مسجل مسبقاً
    boolean existsByBarkod(String barkod);

    // التحقق من وجود الباركود لدواء آخر أثناء التحديث
    boolean existsByBarkodAndIdNot(String barkod, Long id);

    // جلب جميع الأدوية مرتبة أبجدياً حسب الاسم
    List<Ilac> findAllByOrderByIlacAdiAsc();

    // البحث عن الأدوية بالاسم أو الباركود أو الفئة دون حساسية لحالة الأحرف
    @Query("SELECT i FROM Ilac i WHERE LOWER(i.ilacAdi) LIKE LOWER(CONCAT('%', :arama, '%')) "
            + "OR LOWER(i.barkod) LIKE LOWER(CONCAT('%', :arama, '%')) "
            + "OR LOWER(i.kategori) LIKE LOWER(CONCAT('%', :arama, '%')) "
            + "ORDER BY i.ilacAdi ASC")
    List<Ilac> ilacAra(@Param("arama") String arama);

    // جلب الأدوية التي وصل مخزونها إلى الحد الحرج أو أقل
    @Query("SELECT i FROM Ilac i WHERE i.stokMiktari <= i.minimumStok ORDER BY i.stokMiktari ASC")
    List<Ilac> kritikStoklariGetir();

    // جلب الأدوية التي اقترب أو انتهى تاريخ صلاحيتها قبل التاريخ المحدد
    List<Ilac> findBySonKullanmaTarihiLessThanEqualOrderBySonKullanmaTarihiAsc(LocalDate sinirTarihi);
}
