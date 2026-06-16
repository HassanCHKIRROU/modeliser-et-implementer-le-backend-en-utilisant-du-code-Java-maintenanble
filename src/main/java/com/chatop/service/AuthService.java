package com.chatop.service;

import com.chatop.config.JwtService;
import com.chatop.dto.AuthSuccessDto;
import com.chatop.dto.LoginRequest;
import com.chatop.dto.RegisterRequest;
import com.chatop.entity.User;
import com.chatop.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


import com.chatop.dto.UserDto;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;


/**
 * Service d'authentification pour la gestion des utilisateurs.
 *
 * Ce service contient la logique métier relative à l'authentification et à la gestion des comptes utilisateurs.
 *  Il est utilisé par le {@link AuthController}
 * pour traiter les requêtes d'inscription, de connexion et de récupération du profil.
 * Les principales fonctionnalités sont :
 *   -Inscription d'un nouvel utilisateur avec hashage du mot de passe
 *   -Connexion et génération de token JWT
 *   -Récupération des informations de l'utilisateur connecté
 */

@Service
public class AuthService {

	
	//Repository JPA pour l'accès aux données des utilisateurs.
    private final UserRepository userRepository;
    
    //Encodeur de mot de passe BCrypt (hachage sécurisé)
    private final PasswordEncoder passwordEncoder;
    
    //Service de génération et validation des tokens JWT
    private final JwtService jwtService;
    
    //Gestionnaire d'authentification Spring Security
    private final AuthenticationManager authenticationManager;
    
    

    //Constructeur
    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    
    
    
    
    
    
    /**
     * Inscription d'un nouvel utilisateur.
     * Cette méthode effectue les opérations suivantes :
     *   -Vérifie que l'email n'est pas déjà utilisé
     *   -Crée une nouvelle entité User
     *  -Hash le mot de passe avec BCrypt
     *   -Sauvegarde l'utilisateur en base de données
     *   -Génère un token JWT pour l'utilisateur
     * En cas d'email déjà utilisé, une exception est levée.
     */
    public AuthSuccessDto register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email dèja utilisé");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setName(request.getName());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        userRepository.save(user);

        String token = jwtService.generateToken(user.getEmail());
        return new AuthSuccessDto(token);
    }
    
    
    
    
    
    
    
    
    
    
    /**
     * Connexion d'un utilisateur existant.
     * Cette méthode authentifie un utilisateur à partir de son email et mot de passe.
     * Si l'authentification réussit, un token JWT est généré et retourné.
     * L'authentification est déléguée à Spring Security via {@link AuthenticationManager}.
     * En cas d'échec (email ou mot de passe incorrect), Spring Security lève une exception qui sera traitée par {@ GlobalExceptionHandler}.
     * 
     */

    public AuthSuccessDto login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        String token = jwtService.generateToken(request.getEmail());
        return new AuthSuccessDto(token);
    }
    
    
    
    
   
    
    
    
    
    /**
     * Récupère les informations de l'utilisateur actuellement connecté.
     * Cette méthode utilise le {@link SecurityContextHolder} pour obtenir
     * les détails de l'utilisateur authentifié via le token JWT.
     * Le token JWT a été préalablement validé par le {@link JwtAuthenticationFilter}
     * qui a placé l'authentification dans le contexte de sécurité Spring.
     * Les informations retournées ne contiennent pas le mot de passe (champ exclu).
     */
    
    //Endpoint api/auth/me
    
    public UserDto getCurrentUser() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email = userDetails.getUsername();
        
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        
        return new UserDto(
            user.getId(),
            user.getEmail(),
            user.getName(),
            user.getCreated_at(),
            user.getUpdated_at()
        );
    }
    
}