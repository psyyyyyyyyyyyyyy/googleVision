package com.example.imagelabeling.dto;

import java.util.List;

public class ImageLabelResponse {
    private List<LabelInfo> labels;
    private String message;
    
    public ImageLabelResponse() {}
    
    public ImageLabelResponse(List<LabelInfo> labels, String message) {
        this.labels = labels;
        this.message = message;
    }
    
    // Getters and Setters
    public List<LabelInfo> getLabels() {
        return labels;
    }
    
    public void setLabels(List<LabelInfo> labels) {
        this.labels = labels;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public static class LabelInfo {
        private String text;
        private float confidence;
        
        public LabelInfo() {}
        
        public LabelInfo(String text, float confidence) {
            this.text = text;
            this.confidence = confidence;
        }
        
        // Getters and Setters
        public String getText() {
            return text;
        }
        
        public void setText(String text) {
            this.text = text;
        }
        
        public float getConfidence() {
            return confidence;
        }
        
        public void setConfidence(float confidence) {
            this.confidence = confidence;
        }
    }
}

