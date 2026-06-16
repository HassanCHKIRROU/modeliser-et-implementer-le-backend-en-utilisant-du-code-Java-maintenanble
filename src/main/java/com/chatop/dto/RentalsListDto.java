package com.chatop.dto;

import java.util.List;

public class RentalsListDto {
	
	
    private List<RentalDto> rentals;
    
    
    

    //Constructeur
    public RentalsListDto(List<RentalDto> rentals) {
        this.rentals = rentals;
    }

    
    
    //getters & setters
    public List<RentalDto> getRentals() {
        return rentals;
    }

    public void setRentals(List<RentalDto> rentals) {
        this.rentals = rentals;
    }
}