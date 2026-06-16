package com.chatop.controller;

import com.chatop.dto.RentalDto;
import com.chatop.dto.RentalsListDto;
import com.chatop.service.RentalService;
import com.chatop.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;



/** Ce contrôleur expose les endpoints permettant de :
	 * -Consulter la liste de toutes les locations
	 * -Consulter le détail d'une location
	 * -Créer une nouvelle location (avec upload d'image)
	 * -Modifier une location existante (uniquement par son propriétaire)
	 * Tous les endpoints nécessitent une authentification via token JWT.
	 * L'utilisateur connecté est récupéré via le SecurityContextHolder.
*/

@RestController
@RequestMapping("/api/rentals")
@Tag(name = "Locations", description = "Endpoints de gestion des locations")
public class RentalController {

    private final RentalService rentalService;
    private final UserService userService;

    
    //Constructeur
    public RentalController(RentalService rentalService, UserService userService) {
        this.rentalService = rentalService;
        this.userService = userService;
    }
    
    
    
   /**
     * Récupère la liste complète de toutes les locations disponibles.
     * Cette méthode retourne un objet contenant un tableau de {@link RentalDto}.
     * Si aucune location n'existe, le tableau est vide.
     * @return Une réponse HTTP 200 OK contenant la liste des locations.
     * */

    @GetMapping
    @Operation(summary = "Liste toutes les locations", security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès"),
        @ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    public ResponseEntity<RentalsListDto> getAllRentals() {
        RentalsListDto rentals = rentalService.getAllRentals();
        return ResponseEntity.ok(rentals);
    }
    
    
    
    
    
    
    
    /**
     * Récupère les détails d'une location spécifique par son identifiant.
     * Cette méthode retourne les informations complètes d'une location :
     * nom, surface, prix, image, description, propriétaire, dates.
     * 
     * @param id L'identifiant unique de la location.
     * @return Une réponse HTTP 200 OK contenant les détails de la location.
     * @throws RuntimeException Si l'ID ne correspond à aucune location (404).
     */

    @GetMapping("/{id}")
    @Operation(summary = "Détail d'une location", security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Location trouvée"),
        @ApiResponse(responseCode = "401", description = "Non authentifié"),
        @ApiResponse(responseCode = "404", description = "Location non trouvée")
    })
    public ResponseEntity<RentalDto> getRentalById(@PathVariable Long id) {
        RentalDto rental = rentalService.getRentalById(id);
        return ResponseEntity.ok(rental);
    }
    
    
    
    
    
    /**
     * Crée une nouvelle annonce de location.
     * Cette méthode permet à un utilisateur authentifié de publier une nouvelle location.
     * Elle reçoit les données au format {@code multipart/form-data} incluant une image.
     * L'image est sauvegardée localement dans le dossier {@code static/images/}
     * et l'URL relative est stockée en base de données.
     * Le propriétaire de la location est automatiquement défini comme l'utilisateur
     */

    @PostMapping
    @Operation(summary = "Crée une nouvelle location", security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Location créée avec succès"),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    public ResponseEntity<RentalDto> createRental(
            @RequestParam("name") String name,
            @RequestParam("surface") Integer surface,
            @RequestParam("price") Integer price,
            @RequestParam("description") String description,
            @RequestParam("picture") MultipartFile picture) {
        
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long ownerId = userService.getUserIdByEmail(userDetails.getUsername());
        
        RentalDto rental = rentalService.createRental(name, surface, price, description, picture, ownerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(rental);
    }
    
    
    
    
    
    
    
    
   /** Modifie une location existante.
    * Cette méthode permet à un utilisateur authentifié de modifier sa propre location.
    * Seul le propriétaire de la location peut effectuer cette opération.
    * Tous les champs sont optionnels : seuls les champs fournis seront mis à jour.
    * L'image ne peut pas être modifiée via cet endpoint.
    */

    @PutMapping("/{id}")
    @Operation(summary = "Modifie une location existante", security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Location modifiée avec succès"),
        @ApiResponse(responseCode = "401", description = "Non authentifié"),
        @ApiResponse(responseCode = "403", description = "Non autorisé"),
        @ApiResponse(responseCode = "404", description = "Location non trouvée")
    })
    public ResponseEntity<RentalDto> updateRental(
            @PathVariable Long id,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "surface", required = false) Integer surface,
            @RequestParam(value = "price", required = false) Integer price,
            @RequestParam(value = "description", required = false) String description) {
        
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long currentUserId = userService.getUserIdByEmail(userDetails.getUsername());
        
        RentalDto rental = rentalService.updateRental(id, name, surface, price, description, currentUserId);
        return ResponseEntity.ok(rental);
    }
}