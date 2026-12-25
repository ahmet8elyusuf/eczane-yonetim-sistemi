package com.eczane.yapilandirma;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// إعدادات الأمان وتسجيل الدخول وتوزيع الصلاحيات بين الأدوار الثلاثة
@Configuration
@EnableWebSecurity
public class GuvenlikYapilandirmasi {

    // توفير مشفر BCrypt لتخزين كلمات المرور بأمان
    @Bean
    public PasswordEncoder sifreKodlayici() {
        return new BCryptPasswordEncoder();
    }

    // تحديد قواعد الوصول إلى صفحات النظام حسب دور المستخدم (ADMIN, ECZACI, PERSONEL)
    @Bean
    public SecurityFilterChain guvenlikFiltreZinciri(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(yetki -> yetki
                        .requestMatchers("/giris", "/css/**", "/js/**", "/hata", "/error", "/yetkisiz").permitAll()
                        // صفحات الإدارة العليا والتدقيق مخصصة لدور ADMIN فقط
                        .requestMatchers("/kullanicilar/**", "/roller/**", "/islem-kayitlari/**").hasRole("ADMIN")
                        // صفحات إدارة الأدوية والموردين والوصفات والطلبات والذكاء الاصطناعي للمدير والصيدلي
                        .requestMatchers(
                                "/ilaclar/yeni", "/ilaclar/duzenle/**", "/ilaclar/sil/**",
                                "/kategoriler/**", "/tedarikciler/**", "/doktorlar/**",
                                "/receteler/**", "/siparisler/**", "/ai-analiz/**",
                                "/hastalar/duzenle/**", "/hastalar/sil/**"
                        ).hasAnyRole("ADMIN", "ECZACI")
                        // الصفحات الأساسية والمبيعات والمرضى متاحة لجميع الأدوار المصرح بها
                        .requestMatchers(
                                "/", "/panel", "/ilaclar", "/stok/**",
                                "/satislar/**", "/hastalar", "/hastalar/yeni", "/uyarilar/**"
                        ).hasAnyRole("ADMIN", "ECZACI", "PERSONEL")
                        .anyRequest().authenticated()
                )
                .exceptionHandling(hata -> hata
                        .accessDeniedPage("/yetkisiz")
                )
                .formLogin(form -> form
                        .loginPage("/giris")
                        .loginProcessingUrl("/giris")
                        .usernameParameter("kullaniciAdi")
                        .passwordParameter("sifre")
                        .defaultSuccessUrl("/panel", true)
                        .failureUrl("/giris?hata=true")
                        .permitAll()
                )
                .logout(cikis -> cikis
                        .logoutUrl("/cikis")
                        .logoutSuccessUrl("/giris?cikis=true")
                        .permitAll()
                );

        return http.build();
    }
}
