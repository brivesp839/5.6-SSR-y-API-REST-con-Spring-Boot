/*
    Spring Security para cifrar con BCrypt
*/
package com.iescelia.tiendaonline.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@Configuration
@EnableMethodSecurity //Permite proteger métodos concretos con @PreAuthorize, parecido a las Policies de Laravel.
public class SecurityConfig {

    @Bean //Registra en Spring el objeto que devuelve el método ya que la clase no es mía
    public PasswordEncoder passwordEncoder() { //Equivale al Hash en Laravel
        return new BCryptPasswordEncoder();
    }

    // TEMPORAL: permite todo hasta que configuremos el login y los permisos
    @Bean
    //Filtros que atraviesa cada petición antes de llegar al controlador (middlewares en Laravel)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}
