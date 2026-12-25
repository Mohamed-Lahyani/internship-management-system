package com.iit.internship.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

@Configuration
public class SecurityConfig {

    /** API REST pour Angular : elle répond par des codes HTTP, jamais par une redirection. */
    @Bean
    @Order(1)
    public SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {
        return http
                .securityMatcher("/api/**")
                .authorizeHttpRequests(acces -> acces
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/enseignant/**").hasRole("ENSEIGNANT")
                        .requestMatchers("/api/etudiant/**").hasRole("ETUDIANT")
                        .anyRequest().authenticated())
                .csrf(csrf -> csrf.spa())
                .formLogin(connexion -> connexion
                        .loginProcessingUrl("/api/login")
                        .successHandler((requete, reponse, authentification) ->
                                reponse.setStatus(HttpStatus.NO_CONTENT.value()))
                        .failureHandler((requete, reponse, erreur) ->
                                reponse.setStatus(HttpStatus.UNAUTHORIZED.value()))
                        .permitAll())
                .logout(deconnexion -> deconnexion
                        .logoutUrl("/api/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
                .exceptionHandling(erreurs -> erreurs
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .build();
    }

    /** Pages Thymeleaf : un visiteur non connecté est redirigé vers /login. */
    @Bean
    @Order(2)
    public SecurityFilterChain webFilterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(acces -> acces
                        .requestMatchers("/actuator/health", "/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers("/", "/actuator/health", "/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/enseignant/**").hasRole("ENSEIGNANT")
                        .requestMatchers("/etudiant/**").hasRole("ETUDIANT")
                        .anyRequest().authenticated())
                        .formLogin(form -> form
                        .loginPage("/login").defaultSuccessUrl("/espace", true).permitAll())
                        .logout(Customizer.withDefaults())
                .build();
    }
}
