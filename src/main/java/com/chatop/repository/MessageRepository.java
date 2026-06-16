package com.chatop.repository;

import com.chatop.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;



/**
 * Interface repository pour l'accès aux données des messages.
 * Cette interface étend {@link JpaRepository} et hérite automatiquement
 * des méthodes CRUD (Create, Read, Update, Delete) standard :
 */
public interface MessageRepository extends JpaRepository<Message, Long> {
}