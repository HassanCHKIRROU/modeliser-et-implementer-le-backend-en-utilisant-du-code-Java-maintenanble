package com.chatop.service;

import com.chatop.dto.MessageDto;
import com.chatop.entity.Message;
import com.chatop.repository.MessageRepository;
import com.chatop.repository.RentalRepository;
import com.chatop.repository.UserRepository;
import org.springframework.stereotype.Service;


/**
 * Service de gestion des messages.
 * Ce service contient la logique métier relative à l'envoi de messages
 * entre utilisateurs concernant une location spécifique.
 * Avant d'enregistrer un message, le service vérifie l'intégrité référentielle :
 *   -Que la location ciblée existe bien en base de données</li>
 *   -Que l'utilisateur qui envoie le message existe bien
 * Ces vérifications garantissent la cohérence des données et évitent
 * les erreurs d'intégrité référentielle au niveau de la base de données.
 */

@Service
public class MessageService {

	
	//Repository JPA pour l'accès aux données des messages
    private final MessageRepository messageRepository;
    
    //Repository JPA pour l'accès aux données des locations
    private final RentalRepository rentalRepository;
    
    //Repository JPA pour l'accès aux données des utilisateurs
    private final UserRepository userRepository;
    
    
    

    //Constructeur
    public MessageService(MessageRepository messageRepository, 
                          RentalRepository rentalRepository,
                          UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.rentalRepository = rentalRepository;
        this.userRepository = userRepository;
    }
    
    
    
    
    
    
    
    /**
     * Crée et enregistre un nouveau message en base de données.
     * Cette méthode effectue les opérations suivantes :
     *   -Vérifie que la location spécifiée existe ({@code rental_id})
     *   -Vérifie que l'utilisateur spécifié existe ({@code user_id})
     *   -Crée une nouvelle entité Message
     *   -Sauvegarde le message en base de données
     * Si la location ou l'utilisateur n'existe pas, une exception est levée
     * et sera traitée par {@link GlobalExceptionHandler}.
     * Les dates de création et de modification sont automatiquement gérées
     * par JPA Auditing via les annotations {@code @CreatedDate} et
     * {@code @LastModifiedDate} dans l'entité {@link Message}.
     */

    public void createMessage(MessageDto messageDto) {
        // Vérifie que la location existe
        if (!rentalRepository.existsById(messageDto.getRental_id())) {
            throw new RuntimeException("Location non trouvée avec l'id : " + messageDto.getRental_id());
        }
        
        // Vérifie que l'utilisateur existe
        if (!userRepository.existsById(messageDto.getUser_id())) {
            throw new RuntimeException("Utilisateur non trouvé avec l'id : " + messageDto.getUser_id());
        }
        
        Message message = new Message();
        message.setRental_id(messageDto.getRental_id());
        message.setUser_id(messageDto.getUser_id());
        message.setMessage(messageDto.getMessage());
        
        messageRepository.save(message);
    }
}