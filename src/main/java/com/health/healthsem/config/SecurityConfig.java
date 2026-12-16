package com.health.healthsem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuracion base de seguridad para un API stateless.
 *
 * IMPORTANTE: ahora mismo el API es publico (permitAll) para que puedas
 * integrar clientes desde el primer dia. Antes de desplegar en produccion,
 * sustituye el permitAll de /api/** por authenticated() y configura el
 * proveedor de identidad (JWT con oauth2ResourceServer, o API key propia).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        // Sondas de Kubernetes y monitorizacion
                        .requestMatchers("/actuator/health/**", "/actuator/info").permitAll()
                        // Documentacion interactiva
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        // TODO: cambiar a .authenticated() cuando exista autenticacion
                        .requestMatchers("/api/**").permitAll()
                        .anyRequest().permitAll());
        return http.build();
    }
}
