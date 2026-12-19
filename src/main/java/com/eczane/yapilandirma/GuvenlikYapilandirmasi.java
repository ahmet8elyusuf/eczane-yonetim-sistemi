package com.eczane.yapilandirma;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// إعدادات الأمان وتسجيل الدخول وتشفير كلمات المرور
@Configuration
@EnableWebSecurity
public class GuvenlikYapilandirmasi {

    // توفير مشفر BCrypt لتخزين كلمات المرور بأمان
    @Bean
    public PasswordEncoder sifreKodlayici() {
        return new BCryptPasswordEncoder();
    }

    // تحديد قواعد الوصول إلى صفحات النظام وتسجيل الدخول والخروج
    @Bean
    public SecurityFilterChain guvenlikFiltreZinciri(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(yetki -> yetki
                        .requestMatchers("/giris", "/css/**", "/js/**", "/hata", "/error").permitAll()
                        .anyRequest().authenticated()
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
