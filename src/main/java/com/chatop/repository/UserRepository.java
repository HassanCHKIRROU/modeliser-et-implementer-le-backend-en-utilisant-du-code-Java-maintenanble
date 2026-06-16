package com.chatop.repository;

import com.chatop.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;



/**
 * Interface repository pour l'accès aux données des utilisateurs.
 * Cette interface étend {@link JpaRepository} et hérite automatiquement
 * des méthodes CRUD (Create, Read, Update, Delete) standard :
 */
public interface UserRepository extends JpaRepository<User, Long> {
	
	 /**
     * Recherche un utilisateur par son adresse email.
     * Cette méthode est utilisée lors de l'authentification (login)
     * pour charger l'utilisateur correspondant à l'email fourni.
     * Elle est également utilisée pour récupérer l'utilisateur connecté
     */
    Optional<User> findByEmail(String email);
    
    
    
    
    /**
     * Vérifie si un utilisateur existe déjà avec l'adresse email fournie.
     * Cette méthode est utilisée lors de l'inscription (register)
     * pour éviter la création de comptes en double.
     */
    boolean existsByEmail(String email);
}