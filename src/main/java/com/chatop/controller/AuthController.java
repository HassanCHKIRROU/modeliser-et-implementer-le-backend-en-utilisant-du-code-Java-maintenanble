package com.chatop.controller;

import com.chatop.dto.AuthSuccessDto;
import com.chatop.dto.LoginRequest;
import com.chatop.dto.RegisterRequest;
import com.chatop.dto.UserDto;
import com.chatop.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


/**
 * Contrôleur REST pour la gestion de l'authentification des utilisateurs.
 * Ce contrôleur expose les endpoints nécessaires à la gestion des comptes utilisateurs :
 *   -Inscription d'un nouvel utilisateur</li>
 *   -Connexion d'un utilisateur existant</li>
 *   -Récupération du profil de l'utilisateur connecté</li>
 */

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification", description = "Endpoints d'inscription, connexion et profil utilisateur")
public class AuthController {

    private final AuthService authService;

    //Constructeur pour injecter le service
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    
    /**
     * Inscription d'un nouvel utilisateur.
     * Cette méthode permet à un nouvel utilisateur de créer un compte.
     * Elle vérifie que l'email n'est pas déjà utilisé, hache le mot de passe,
     * sauvegarde l'utilisateur en base de données, et retourne un token JWT
     * permettant une connexion immédiate.
      */

    @PostMapping("/register")
    @Operation(summary = "Inscription d'un nouvel utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Utilisateur créé avec succès",
                     content = @Content(schema = @Schema(implementation = AuthSuccessDto.class))),
        @ApiResponse(responseCode = "400", description = "Email déjà utilisé ou validation échouée",
                     content = @Content)
    })
    public ResponseEntity<AuthSuccessDto> register(@Valid @RequestBody RegisterRequest request) {
        AuthSuccessDto response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    
    
    
    
    /**
     * Connexion d'un utilisateur existant.
     * Cette méthode authentifie un utilisateur à partir de son email et mot de passe.
     * Si les identifiants sont corrects, elle génère et retourne un token JWT.
     * */
    @PostMapping("/login")
    @Operation(summary = "Connexion utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Connexion réussie",
                     content = @Content(schema = @Schema(implementation = AuthSuccessDto.class))),
        @ApiResponse(responseCode = "401", description = "Email ou mot de passe incorrect",
                     content = @Content)
    })
    public ResponseEntity<AuthSuccessDto> login(@Valid @RequestBody LoginRequest request) {
        AuthSuccessDto response = authService.login(request);
        return ResponseEntity.ok(response);
    }
    
 
    
    
    
    
    /**
     * Récupère les informations de l'utilisateur actuellement connecté.
     * Cette méthode nécessite un token JWT valide . Elle retourne les informations publiques de l'utilisateur.
     */

    @GetMapping("/me")
    @Operation(summary = "Récupérer l'utilisateur connecté", 
                         security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Utilisateur trouvé",
                     content = @Content(schema = @Schema(implementation = UserDto.class))),
        @ApiResponse(responseCode = "401", description = "Non authentifié",
                     content = @Content)
    })
    public ResponseEntity<UserDto> getCurrentUser() {
        UserDto currentUser = authService.getCurrentUser();
        return ResponseEntity.ok(currentUser);
    }
}