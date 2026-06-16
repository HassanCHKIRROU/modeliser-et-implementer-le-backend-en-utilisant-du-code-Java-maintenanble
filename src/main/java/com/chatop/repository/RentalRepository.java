package com.chatop.repository;

import com.chatop.entity.Rental;
import org.springframework.data.jpa.repository.JpaRepository;



/**
 * Interface repository pour l'accès aux données des rentals.
 * Cette interface étend {@link JpaRepository} et hérite automatiquement
 * des méthodes CRUD (Create, Read, Update, Delete) standard :
 */
public interface RentalRepository extends JpaRepository<Rental, Long> {
}