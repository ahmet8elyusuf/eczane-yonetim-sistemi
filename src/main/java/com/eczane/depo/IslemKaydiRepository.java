package com.eczane.depo;

import com.eczane.varlik.IslemKaydi;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// مستودع البيانات للتعامل مع جدول سجلات العمليات
@Repository
public interface IslemKaydiRepository extends JpaRepository<IslemKaydi, Long> {

    List<IslemKaydi> findAllByOrderByIslemTarihiDesc();
}
