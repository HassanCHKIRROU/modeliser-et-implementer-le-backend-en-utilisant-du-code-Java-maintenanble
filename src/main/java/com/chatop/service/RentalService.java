package com.chatop.service;

import com.chatop.dto.RentalDto;
import com.chatop.dto.RentalsListDto;
import com.chatop.entity.Rental;
import com.chatop.repository.RentalRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;



/**
 * Service de gestion des annonces de location (rentals). Ce service contient toute la logique métier relative aux locations :
 *   -Consultation de la liste de toutes les locations
 *   -Consultation du détail d'une location
 *   -Création d'une nouvelle location avec upload d'image
 *   -Modification d'une location existante (avec vérification des droits)
 * Le service assure également la persistance des images sur le serveur et la gestion des dates de création et modification.
  */

@Service
public class RentalService {
	
	

	//Repository JPA pour l'accès aux données des locations
    private final RentalRepository rentalRepository;
    
    

    //Constructeur
    public RentalService(RentalRepository rentalRepository) {
        this.rentalRepository = rentalRepository;
    }

    
    
    
    
    
    
    /**
     * Récupère la liste complète de toutes les locations disponibles.
     * Cette méthode interroge la base de données pour obtenir toutes les locations,
     * puis convertit chaque entité {@link Rental} en {@link RentalDto}
     * pour les exposer via l'API.
     */
    public RentalsListDto getAllRentals() {
        List<Rental> rentals = rentalRepository.findAll();
        
        List<RentalDto> rentalDtos = rentals.stream()
            .map(rental -> new RentalDto(
                rental.getId(),
                rental.getName(),
                rental.getSurface(),
                rental.getPrice(),
                rental.getPicture(),
                rental.getDescription(),
                rental.getOwnerId(),
                rental.getCreated_at(),
                rental.getUpdated_at()
            ))
            .collect(Collectors.toList());
        
        return new RentalsListDto(rentalDtos);
    }
    
    
    
    
    
    
    /**
     * Récupère les détails d'une location spécifique par son identifiant.
     * Cette méthode recherche une location dans la base de données par son ID.
     * Si la location n'existe pas, une exception est levée.
     */
    
    
    //GET api/rentals/: id
    
    public RentalDto getRentalById(Long id) {
        Rental rental = rentalRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Location non trouvée avec l'id : " + id));
        
        return new RentalDto(
            rental.getId(),
            rental.getName(),
            rental.getSurface(),
            rental.getPrice(),
            rental.getPicture(),
            rental.getDescription(),
            rental.getOwnerId(),
            rental.getCreated_at(),
            rental.getUpdated_at()
        );
    }
    
    
    
    
    
    
    /**
     * Crée une nouvelle annonce de location.
     * Cette méthode effectue les opérations suivantes :
     *   -Sauvegarde l'image sur le serveur (dossier {@code static/images})
     *   -Crée une nouvelle entité Rental
     *   -Définit les dates de création et modification
     *   -Sauvegarde l'entité en base de données
     *   -Convertit l'entité sauvegardée en DTO
     */
    
    //Créer un Rental
    
    public RentalDto createRental(String name, Integer surface, Integer price, String description, MultipartFile picture, Long ownerId) {
        // Sauvegarde de l'image
        String pictureUrl = savePicture(picture);
        
        Rental rental = new Rental();
        rental.setName(name);
        rental.setSurface(surface);
        rental.setPrice(price);
        rental.setDescription(description);
        rental.setPicture(pictureUrl);
        rental.setOwnerId(ownerId);
        
        rental.setCreated_at(LocalDateTime.now());   
        rental.setUpdated_at(LocalDateTime.now());
        
        Rental savedRental = rentalRepository.save(rental);
        
        return new RentalDto(
            savedRental.getId(),
            savedRental.getName(),
            savedRental.getSurface(),
            savedRental.getPrice(),
            savedRental.getPicture(),
            savedRental.getDescription(),
            savedRental.getOwnerId(),
            savedRental.getCreated_at(),
            savedRental.getUpdated_at()
        );
    }
    
    
    
    
    
    
    
    /**
     * Sauvegarde un fichier image sur le serveur.
     * Cette méthode effectue les opérations suivantes :
     *   -Crée le dossier {@code src/main/resources/static/images} s'il n'existe pas
     *   -Conserve le nom original du fichier (pas d'UUID ajouté)
     *   -Sauvegarde le fichier dans le dossier
     *   -Retourne l'URL relative permettant d'accéder à l'image
     * L'URL retournée est de la forme : {@code /images/nom_original.jpg}
     */
    
    private String savePicture(MultipartFile picture) {
        try {
            // Dossier static/images à la racine du projet
            Path uploadPath = Paths.get("src/main/resources/static/images");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            // Garder le nom original sans UUID
            String fileName = picture.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);
            Files.write(filePath, picture.getBytes());
            
            // Retourne l'URL relative correcte
            return "/images/" + fileName;
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la sauvegarde de l'image : " + e.getMessage());
        }
    }

    
    
    
    
    
    
    
    /**
     * Modifie une location existante.
     * Cette méthode effectue les opérations suivantes :
     *   -Recherche la location par son ID
     *   -Vérifie que l'utilisateur connecté est bien le propriétaire
     *   -Met à jour les champs fournis (uniquement ceux non nuls)
     *   -Sauvegarde les modifications en base de données
     *   -Convertit l'entité mise à jour en DTO
     * La vérification du propriétaire garantit qu'un utilisateur ne peut
     * modifier que ses propres annonces.
     */
    
    //PUT /api/rentals/:id  => Modification d'un Rental
    
    public RentalDto updateRental(Long id, String name, Integer surface, Integer price, String description, Long currentUserId) {
        Rental rental = rentalRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Location non trouvée avec l'id : " + id));
        
        // Vérifie que l'utilisateur est le propriétaire
        if (!rental.getOwnerId().equals(currentUserId)) {
            throw new RuntimeException("Vous n'êtes pas autorisé à modifier cette location");
        }
        
        // Mise à jour des champs (uniquement ceux fournis)
        if (name != null) rental.setName(name);
        if (surface != null) rental.setSurface(surface);
        if (price != null) rental.setPrice(price);
        if (description != null) rental.setDescription(description);
        
        Rental updatedRental = rentalRepository.save(rental);
        
        return new RentalDto(
            updatedRental.getId(),
            updatedRental.getName(),
            updatedRental.getSurface(),
            updatedRental.getPrice(),
            updatedRental.getPicture(),
            updatedRental.getDescription(),
            updatedRental.getOwnerId(),
            updatedRental.getCreated_at(),
            updatedRental.getUpdated_at()
        );
    }
    
}