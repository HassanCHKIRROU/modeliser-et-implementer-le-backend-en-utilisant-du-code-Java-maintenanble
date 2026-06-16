package com.chatop.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;


/**
 * Service de gestion des tokens JWT (JSON Web Token).
 * Ce service est responsable de la création, de l'extraction des informations
 * et de la validation des tokens JWT utilisés pour l'authentification des utilisateurs.
 * Les tokens sont signés avec l'algorithme HMAC-SHA256 et contiennent l'email de l'utilisateur
 * comme sujet principal, ainsi que des dates d'émission et d'expiration.
 * La clé secrète et la durée d'expiration sont configurées dans le fichier
 * {@code application.properties}.
 */

@Service
public class JwtService {
	
	 /**
     * Clé secrète utilisée pour signer les tokens JWT.
     * La valeur est injectée depuis le fichier de configuration (application.properties)
     * via la clé {@code jwt.secret}.
     */

    @Value("${jwt.secret}")
    private String secret;
    
    
    /**
     * Durée de validité d'un token JWT en millisecondes.
     * La valeur est injectée depuis le fichier de configuration (application.properties)
     * via la clé {@code jwt.expiration}.
     */

    @Value("${jwt.expiration}")
    private long expiration;
    
    
    
    /**
     * Génère la clé de signature HMAC à partir du secret.
     * Cette méthode convertit la chaîne de caractères secrète en une instance {@link Key}
     * utilisable par JJWT pour signer et vérifier les tokens.
     * L'algorithme utilisé est HMAC-SHA256.
     * @return La clé de signature HMAC-SHA256.
     */
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    
    
    
    /**
     * Génère un nouveau token JWT pour un utilisateur.
     * Le token généré contient les claims suivants :
     *  -subject (sub) : l'email de l'utilisateur
     *  -issued at (iat): la date et heure d'émission (timestamp)
     *  -expiration (exp): la date et heure d'expiration (timestamp)
     * @param email L'email de l'utilisateur (sera le sujet du token).
     * @return Le token JWT sous forme de chaîne de caractères.
     */
    public String generateToken(String email) {
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    
    
    
    
    /**
     * Extrait l'email (sujet) d'un token JWT.
     * Cette méthode parse le token, vérifie sa signature, et retourne le sujet
     * qui correspond à l'email de l'utilisateur.
     * Si le token est invalide (signature incorrecte, mal formé, expiré),
     * une exception {@link JwtException} est levée.
     * @param token Le token JWT à analyser.
     * @return L'email extrait du token.
     * @throws JwtException Si le token est invalide, mal formé ou si la signature est incorrecte.
     */
    
    public String extractEmail(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    
    
    
    
    
    
    /**
     * Valide un token JWT sans lever d'exception.
     * Cette méthode vérifie que le token est correctement signé,
     * qu'il n'est pas expiré, et qu'il est bien formé.
     * Contrairement à {@link #extractEmail(String)}, cette méthode ne lance pas
     * d'exception mais retourne un booléen, ce qui la rend plus adaptée pour
     * les contrôles de sécurité où une exception n'est pas souhaitée.
     * @param token Le token JWT à valider.
     * @return {@code true} si le token est valide (signature correcte, non expiré),
     *         {@code false} sinon.
     */
    
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }
}