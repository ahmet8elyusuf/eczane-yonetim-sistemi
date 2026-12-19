package com.eczane.depo;

import com.eczane.varlik.StokHareketi;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// مستودع البيانات للتعامل مع سجل حركات المخزون
@Repository
public interface StokHareketRepository extends JpaRepository<StokHareketi, Long> {

    // جلب جميع حركات المخزون مرتبة من الأحدث إلى الأقدم
    List<StokHareketi> findAllByOrderByIslemTarihiDesc();

    // جلب حركات المخزون الخاصة بدواء محدد
    List<StokHareketi> findByIlacIdOrderByIslemTarihiDesc(Long ilacId);

    // حذف جميع حركات المخزون المرتبطة بدواء معين قبل حذفه
    void deleteByIlacId(Long ilacId);
}
