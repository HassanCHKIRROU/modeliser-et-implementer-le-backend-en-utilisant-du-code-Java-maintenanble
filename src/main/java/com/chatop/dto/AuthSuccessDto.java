package com.chatop.dto;

public class AuthSuccessDto {
    private String token;

    public AuthSuccessDto(String token) {
        this.token = token;
    }
    
    
    //Getters & Setters

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

    
    
    
}