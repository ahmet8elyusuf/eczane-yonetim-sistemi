package com.eczane.depo;

import com.eczane.varlik.Kategori;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// مستودع البيانات للتعامل مع جدول التصنيفات
@Repository
public interface KategoriRepository extends JpaRepository<Kategori, Long> {

    boolean existsByKategoriAdiIgnoreCase(String kategoriAdi);

    List<Kategori> findAllByOrderByKategoriAdiAsc();
}
