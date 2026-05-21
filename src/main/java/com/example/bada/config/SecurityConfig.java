package com.example.bada.config;

import com.example.bada.repozytoria.uzytkownik_repo;
import com.example.bada.baza.Uzytkownik;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final uzytkownik_repo uzytkownikRepo;

    public SecurityConfig(uzytkownik_repo uzytkownikRepo) {
        this.uzytkownikRepo = uzytkownikRepo;
    }

    // Jak wczytać użytkownika z bazy po emailu
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            Uzytkownik u = uzytkownikRepo.findByEmail(username)
                    .orElseThrow(() -> new UsernameNotFoundException("Nie znaleziono użytkownika"));

            return User.withUsername(u.getEmail())
                    .password(u.getHaslo())
                    // Rola w bazie np. "ROLE_KLIENT"
                    .roles(u.getRola().replace("ROLE_", ""))
                    .build();
        };
    }

    // Konfiguracja, które adresy są dostępne bez logowania
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                                .requestMatchers(
                                        "/", "/index", "/rejestracja", "/login", "/login/fail", "/brak-uprawnien",
                                        "/style.css", "/css/**", "/static/**", "/images/**", "/dom_kultury.png"
                                ).permitAll()

                                // po zalogowaniu każdy ma wejść na /main
                                .requestMatchers("/main").authenticated()

                                // perspektywy
                                .requestMatchers("/main_admin").hasRole("ADMIN")
                                .requestMatchers("/main_user").hasRole("KLIENT")
                                .requestMatchers("/main_pracownik").hasRole("PRACOWNIK")

                                // TYLKO ADMIN
                                .requestMatchers("/klienci/dodaj").hasRole("ADMIN")
                                .requestMatchers("/admin/**").hasRole("ADMIN")

                                // PRACOWNIK - tylko podgląd
                                .requestMatchers("/pracownik/**").hasRole("PRACOWNIK")


                        .anyRequest().authenticated()

                )
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/brak-uprawnien")
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/login/success", true)
                        .failureUrl("/login/fail")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")
                        .permitAll()

                );
        return http.build();
    }

    // Kodowanie haseł
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
