package com.example.imagelabeling.dto;

import java.util.List;

public class ImageAnalysisResponse {
    private List<ImageLabelResponse.LabelInfo> labels;
    private SafeSearchResponse safeSearch;
    private WebDetectionResponse webDetection;
    private String message;
    
    public ImageAnalysisResponse() {}
    
    public ImageAnalysisResponse(List<ImageLabelResponse.LabelInfo> labels, SafeSearchResponse safeSearch, String message) {
        this.labels = labels;
        this.safeSearch = safeSearch;
        this.message = message;
    }
    
    public ImageAnalysisResponse(List<ImageLabelResponse.LabelInfo> labels, SafeSearchResponse safeSearch, 
                                WebDetectionResponse webDetection, String message) {
        this.labels = labels;
        this.safeSearch = safeSearch;
        this.webDetection = webDetection;
        this.message = message;
    }
    
    // Getters and Setters
    public List<ImageLabelResponse.LabelInfo> getLabels() {
        return labels;
    }
    
    public void setLabels(List<ImageLabelResponse.LabelInfo> labels) {
        this.labels = labels;
    }
    
    public SafeSearchResponse getSafeSearch() {
        return safeSearch;
    }
    
    public void setSafeSearch(SafeSearchResponse safeSearch) {
        this.safeSearch = safeSearch;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public WebDetectionResponse getWebDetection() {
        return webDetection;
    }
    
    public void setWebDetection(WebDetectionResponse webDetection) {
        this.webDetection = webDetection;
    }
}
