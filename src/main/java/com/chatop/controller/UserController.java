package com.chatop.controller;

import com.chatop.dto.UserDto;
import com.chatop.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@Tag(name = "Utilisateurs", description = "Endpoints pour récupérer les informations des utilisateurs")
public class UserController {

    private final UserService userService;

    
    //Constructeur
    public UserController(UserService userService) {
        this.userService = userService;
    }

    
    
    
    /**
     * Récupère les informations d'un utilisateur à partir de son identifiant.
     * Cette méthode retourne les informations publiques d'un utilisateur :
     * id, email, nom, dates de création et de dernière modification.
     * Le mot de passe n'est jamais inclus dans la réponse.
     * Cet endpoint est utile pour afficher le propriétaire d'une location
     * ou l'expéditeur d'un message.
     */
    
    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un utilisateur par son ID",security =
                         @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Utilisateur trouvé"),
        @ApiResponse(responseCode = "401", description = "Non authentifié"),
        @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé")
    })
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id) {
        UserDto user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }
}