package com.chatop.service;

import com.chatop.dto.UserDto;
import com.chatop.entity.User;
import com.chatop.repository.UserRepository;
import org.springframework.stereotype.Service;



/**
 * Service de gestion des utilisateurs.
 * Ce service contient la logique métier relative aux utilisateurs de l'application.
 * Les principales fonctionnalités sont :
 *   -Récupération des informations d'un utilisateur par son ID
 *   -Récupération de l'ID d'un utilisateur à partir de son email
 * Ce service est utilisé par d'autres services (comme {@link RentalService})
 * pour vérifier l'existence des utilisateurs et récupérer leurs informations.
 */

@Service
public class UserService {
	
	

	//Repository JPA pour l'accès aux données des utilisateurs
    private final UserRepository userRepository;

    
    //Constructeur
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    
    
    
    
    /**
     * Récupère les informations d'un utilisateur à partir de son identifiant.
     * Cette méthode recherche un utilisateur dans la base de données par son ID.
     * Si l'utilisateur n'existe pas, une exception est levée.
     * Les informations retournées ne contiennent pas le mot de passe  (champ exclu du {@link UserDto}).
     */
    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'id : " + id));
        
        return new UserDto(
            user.getId(),
            user.getEmail(),
            user.getName(),
            user.getCreated_at(),
            user.getUpdated_at()
        );
    }
    
    
    
    
    
    
    /**
     * Récupère l'identifiant d'un utilisateur à partir de son adresse email.
     * Cette méthode est utilisée lorsque l'on dispose de l'email de l'utilisateur
     * (par exemple, l'utilisateur connecté via son token JWT) et que l'on a besoin
     * de son ID pour effectuer des opérations (comme la création d'une location).
     * Cette méthode est notamment appelée par {@link RentalController#createRental}
     * pour récupérer l'ID du propriétaire de la location.
     */
    //Récuperer l' ID d'un utilisateur à partir de son email
    public Long getUserIdByEmail(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        return user.getId();
    }
}