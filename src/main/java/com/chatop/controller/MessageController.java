package com.chatop.controller;

import com.chatop.dto.MessageDto;
import com.chatop.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;



/**
 * Contrôleur REST pour la gestion des messages.
 * Ce contrôleur expose l'endpoint permettant d'envoyer des messages entre utilisateurs concernant une location spécifique.
 * Les messages permettent aux locataires potentiels de contacter le propriétaire
 * L'endpoint nécessite une authentification via token JWT.
 */

@RestController
@RequestMapping("/api/messages")
@Tag(name = "Messages", description = "Endpoints pour l'envoi de messages")
public class MessageController {
	
	

	//Service de gestion des messages contenant la logique métier
    private final MessageService messageService;
    
    

    //onstructeur
    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }
    
    
    /**
     * Envoie un message concernant une location.
     * Cette méthode permet à un utilisateur authentifié d'envoyer un message au propriétaire d'une location.
     *  Le message est associé à :
     *   -L'ID de la location concernée ({@code rental_id})
     *   -L'ID de l'utilisateur qui envoie le message ({@code user_id})
     *   -Le contenu du message ({@code message})
     * Avant d'enregistrer le message, le service vérifie :
     *   -Que la location existe
     *   -Que l'utilisateur existe
     */

    @PostMapping
    @Operation(summary = "Envoie un message sur une location", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Message envoyé avec succès"),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "401", description = "Non authentifié"),
        @ApiResponse(responseCode = "404", description = "Location ou utilisateur non trouvé")
    })
    public ResponseEntity<?> createMessage(@Valid @RequestBody MessageDto messageDto) {
        messageService.createMessage(messageDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Message envoyé avec succès"));
    }
}