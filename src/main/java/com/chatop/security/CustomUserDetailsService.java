package com.chatop.security;

import com.chatop.entity.User;
import com.chatop.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;



/**
 * Service personnalisé pour le chargement des détails d'un utilisateur.
 * Cette classe implémente l'interface {@link UserDetailsService} de Spring Security.
 * Elle est responsable du chargement des informations d'un utilisateur à partir de son adresse email lors du processus d'authentification.
 * Spring Security utilise ce service pour :
 *   -Vérifier l'existence de l'utilisateur lors de la connexion
 *   -Charger le mot de passe hashé pour la comparaison
 *   -Fournir les informations d'authentification au contexte Spring Security
 * L'utilisation de l'email comme identifiant (username) est conforme à la spécification
 * de l'application qui utilise l'email pour l'authentification.
 */

@Service
public class CustomUserDetailsService implements UserDetailsService {

	
	//Repository JPA pour l'accès aux données des utilisateurs
    private final UserRepository userRepository;

    
    //Constructeur pour injecter le repository
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

     
    
    
    /**
     * Charge les détails d'un utilisateur à partir de son adresse email.
     * Cette méthode est appelée automatiquement par Spring Security lors du processus d'authentification.
     * Le flux d'exécution est le suivant :
     *   1-Recherche de l'utilisateur en base de données par son email
     *   2-Si l'utilisateur n'existe pas, une exception {@link UsernameNotFoundException} est levée
     *   3-Si l'utilisateur existe, un objet {@link UserDetails} est construit avec :
     *       -username : l'email de l'utilisateur
     *       -password : le mot de passe hashé (BCrypt)
     *       -authorities : aucune (liste vide) pour cet exemple
     * Spring Security utilise ensuite le hash du mot de passe chargé pour le comparer avec le mot de passe fourni lors de la connexion.
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé avec l'email : " + email));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .build();
    }
}