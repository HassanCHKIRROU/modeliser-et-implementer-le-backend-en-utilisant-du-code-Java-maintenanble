package com.chatop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


/**
 * Configuration de la sécurité de l'application avec Spring Security.
 * Cette classe définit les règles d'authentification et d'autorisation pour l'API.
 * L'application utilise une architecture stateless avec authentification JWT.
 * Points clés de la configuration :
 *   -Désactivation de CSRF (l'API est stateless)
 *   -Politique de session STATELESS (aucune session HTTP créée)
 *   -Définition des endpoints publics et protégés
 *   -Ajout du filtre JWT avant le filtre standard d'authentification
 *  -Configuration du PasswordEncoder avec BCrypt
 */

@Configuration
@EnableWebSecurity
public class SecurityConfig {
	
	
//Filtre d'authentification JWT injecté.
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    
    //Constructeur
    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }
    
    
    
    
    /**
     * Configure la chaîne de filtres de sécurité Spring Security.
     * Cette méthode définit :
     *   -CSRF : désactivé car l'API est stateless (pas de formulaire web)
     *   -Session Management : STATELESS (aucune session HTTP)
     *   -Autorisation des requêtes : endpoints publics vs protégés
     *   -Filtre JWT : ajouté avant UsernamePasswordAuthenticationFilter
     */

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/register", "/api/auth/login", "/swagger-ui/**", "/v3/api-docs/**", "/images/**"
                		, "/static/**", "/uploads/**").permitAll()
            		
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
    
    
    
    
    /**
     * Fournit le gestionnaire d'authentification de Spring Security.
     * Ce bean est utilisé par l'application pour authentifier les utilisateurs
     * lors de la connexion (endpoint {@code /api/auth/login}).
     * Le gestionnaire utilise automatiquement le {@code UserDetailsService}
     * configuré (CustomUserDetailsService) pour charger les utilisateurs.
     */

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    
    
    
    
    /**
     * Fournit l'encodeur de mot de passe pour l'application.
     * L'algorithme utilisé est BCrypt, qui est un algorithme de hachage sécurisé .
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}