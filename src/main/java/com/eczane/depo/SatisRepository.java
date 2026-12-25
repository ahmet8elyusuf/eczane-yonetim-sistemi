package com.eczane.depo;

import com.eczane.varlik.Satis;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// مستودع البيانات للتعامل مع جدول المبيعات
@Repository
public interface SatisRepository extends JpaRepository<Satis, Long> {

    boolean existsBySatisNo(String satisNo);

    List<Satis> findAllByOrderBySatisTarihiDesc();
}
