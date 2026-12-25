package com.eczane.depo;

import com.eczane.varlik.Rol;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// مستودع البيانات للتعامل مع جدول الأدوار
@Repository
public interface RolRepository extends JpaRepository<Rol, Long> {

    Optional<Rol> findByRolAdi(String rolAdi);

    boolean existsByRolAdi(String rolAdi);

    List<Rol> findAllByOrderByRolAdiAsc();
}
