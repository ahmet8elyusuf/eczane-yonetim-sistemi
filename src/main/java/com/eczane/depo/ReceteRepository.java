package com.eczane.depo;

import com.eczane.varlik.Recete;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// مستودع البيانات للتعامل مع جدول الوصفات الطبية
@Repository
public interface ReceteRepository extends JpaRepository<Recete, Long> {

    boolean existsByReceteNo(String receteNo);

    List<Recete> findAllByOrderByReceteTarihiDesc();
}
