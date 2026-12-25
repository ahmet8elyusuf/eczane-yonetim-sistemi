package com.eczane.depo;

import com.eczane.varlik.Hasta;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// مستودع البيانات للتعامل مع جدول المرضى
@Repository
public interface HastaRepository extends JpaRepository<Hasta, Long> {

    boolean existsByTcNo(String tcNo);

    boolean existsByTcNoAndIdNot(String tcNo, Long id);

    Optional<Hasta> findByTcNo(String tcNo);

    List<Hasta> findAllByOrderByAdSoyadAsc();

    List<Hasta> findByAdSoyadContainingIgnoreCaseOrTcNoContainingOrderByAdSoyadAsc(String adSoyad, String tcNo);
}
