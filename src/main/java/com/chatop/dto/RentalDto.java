package com.chatop.dto;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonProperty;

public class RentalDto {
    private Long id;
    private String name;
    private Integer surface;
    private Integer price;
    private String picture;
    private String description;
    private Long ownerId;
    
    @JsonProperty("created_at")
    private Long created_at;  
    
    @JsonProperty("updated_at")
    private Long updated_at;   
    
    

    //Constructeur
    public RentalDto(Long id, String name, Integer surface, Integer price, String picture, 
                     String description, Long ownerId, LocalDateTime created_at, LocalDateTime updated_at) {
        this.id = id;
        this.name = name;
        this.surface = surface;
        this.price = price;
        this.picture = picture;
        this.description = description;
        this.ownerId = ownerId;
        
        // Convertir LocalDateTime en timestamp (millisecondes)
        this.created_at = created_at != null ? created_at.toEpochSecond(java.time.ZoneOffset.UTC) * 1000 : null;
        this.updated_at = updated_at != null ? updated_at.toEpochSecond(java.time.ZoneOffset.UTC) * 1000 : null;
    }

    // Getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public Integer getSurface() { return surface; }
    public Integer getPrice() { return price; }
    public String getPicture() { return picture; }
    public String getDescription() { return description; }
    public Long getOwnerId() { return ownerId; }
    
    @JsonProperty("created_at")
    public Long getCreated_at() { return created_at; }
    
    @JsonProperty("updated_at")
    public Long getUpdated_at() { return updated_at; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setSurface(Integer surface) { this.surface = surface; }
    public void setPrice(Integer price) { this.price = price; }
    public void setPicture(String picture) { this.picture = picture; }
    public void setDescription(String description) { this.description = description; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
    
    @JsonProperty("created_at")
    public void setCreated_at(Long created_at) { this.created_at = created_at; }
    
    @JsonProperty("updated_at")
    public void setUpdated_at(Long updated_at) { this.updated_at = updated_at; }
}