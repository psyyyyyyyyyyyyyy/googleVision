package com.example.imagelabeling.dto;

public class SafeSearchResponse {
    private String adult;
    private String spoof;
    private String medical;
    private String violence;
    private String racy;
    private String message;
    
    public SafeSearchResponse() {}
    
    public SafeSearchResponse(String adult, String spoof, String medical, String violence, String racy, String message) {
        this.adult = adult;
        this.spoof = spoof;
        this.medical = medical;
        this.violence = violence;
        this.racy = racy;
        this.message = message;
    }
    
    // Getters and Setters
    public String getAdult() {
        return adult;
    }
    
    public void setAdult(String adult) {
        this.adult = adult;
    }
    
    public String getSpoof() {
        return spoof;
    }
    
    public void setSpoof(String spoof) {
        this.spoof = spoof;
    }
    
    public String getMedical() {
        return medical;
    }
    
    public void setMedical(String medical) {
        this.medical = medical;
    }
    
    public String getViolence() {
        return violence;
    }
    
    public void setViolence(String violence) {
        this.violence = violence;
    }
    
    public String getRacy() {
        return racy;
    }
    
    public void setRacy(String racy) {
        this.racy = racy;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}
