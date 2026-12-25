package com.eczane.depo;

import com.eczane.varlik.Siparis;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// مستودع البيانات للتعامل مع جدول طلبات الشراء من الموردين
@Repository
public interface SiparisRepository extends JpaRepository<Siparis, Long> {

    boolean existsBySiparisNo(String siparisNo);

    List<Siparis> findAllByOrderBySiparisTarihiDesc();
}
