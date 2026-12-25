package com.eczane.depo;

import com.eczane.varlik.Tedarikci;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// مستودع البيانات للتعامل مع جدول الموردين
@Repository
public interface TedarikciRepository extends JpaRepository<Tedarikci, Long> {

    boolean existsByTedarikciAdiIgnoreCase(String tedarikciAdi);

    List<Tedarikci> findAllByOrderByTedarikciAdiAsc();
}
