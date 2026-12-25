package com.eczane.depo;

import com.eczane.varlik.Doktor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// مستودع البيانات للتعامل مع جدول الأطباء
@Repository
public interface DoktorRepository extends JpaRepository<Doktor, Long> {

    boolean existsByDiplomaNo(String diplomaNo);

    List<Doktor> findAllByOrderByAdSoyadAsc();
}
