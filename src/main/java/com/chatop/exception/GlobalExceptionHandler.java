package com.chatop.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;



/**
 * Gestionnaire global des exceptions pour l'ensemble des contrôleurs REST.
 * Cette classe utilise l'annotation {@link RestControllerAdvice} qui permet
 * d'intercepter les exceptions levées dans n'importe quel contrôleur de l'applicatio et de centraliser leur traitement.
 */

@RestControllerAdvice
public class GlobalExceptionHandler {

	
	
	/**
     * Gère toutes les exceptions de type {@link RuntimeException} levées dans l'application.
     * Cette méthode intercepte les exceptions non spécifiquement gérées ailleurs et retourne une réponse formatée avec :
     *   -Un code HTTP 401 (UNAUTHORIZED)
     *   -Un corps de réponse JSON contenant le message de l'exception
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", ex.getMessage()));
    }
}