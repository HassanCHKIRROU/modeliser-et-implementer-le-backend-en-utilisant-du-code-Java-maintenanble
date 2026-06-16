package com.chatop.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtre d'authentification JWT.
 * Ce filtre intercepte chaque requête HTTP pour valider le token JWT présent dans l'en-tête "Authorization".
 *  Si le token est valide, il authentifie l'utilisateur dans le contexte de sécurité Spring.

 * Le filtre s'exécute une seule fois par requête .
 * et est placé avant le filtre standard UsernamePasswordAuthenticationFilter.
 * 
 */

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	//Service de gestion des tokens JWT (génération, extraction, validation)
    private final JwtService jwtService;
    
    //Service Spring Security pour charger les détails d'un utilisateur à partir de son email.
    private final UserDetailsService userDetailsService;
    

    //constructeur
    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }
    
    
    
    
    /**
     * Méthode principale du filtre exécutée pour chaque requête HTTP.
     *Cette méthode extrait le token JWT de l'en-tête "Authorization", valide son authenticité, et charge l'utilisateur correspondant.
     * Si l'authentification réussit, elle est enregistrée dans le SecurityContextHolder pour être utilisée par Spring Security.
     * 
     * @param request     La requête HTTP entrante.
     * @param response    La réponse HTTP sortante.
     * @param filterChain La chaîne de filtres à poursuivre.
     * @throws ServletException En cas d'erreur de traitement de la requête.
     * @throws IOException      En cas d'erreur d'entrée/sortie.
     */

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

    	//Récupération du header Authorization
        String authHeader = request.getHeader("Authorization");

        //Si le header est absent ou ne commence pas par "Bearer ", on passe au filtre suivant
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        //Extraction du token (suppression du préfixe "Bearer ")
        String token = authHeader.substring(7);
        
        //Extraction de l'email depuis le token
        String email = jwtService.extractEmail(token);

        //Vérification que l'email est présent et qu'aucune authentification n'est déjà en place
        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(email);

            //validation du token
            if (jwtService.validateToken(token)) {
            	
            	//Création du token d'authentification Spring
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                //Ajout des détails de la requête(IP, session)
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                
                //Enregistrement de l'authentification dans le contexte Spring Security
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        //Poursuite de la chaîne de filtres
        filterChain.doFilter(request, response);
    }
}