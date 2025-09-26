package com.example.imagelabeling.dto;

import java.util.List;

public class WebDetectionResponse {
    private List<WebEntity> webEntities;
    private List<WebImage> fullMatchingImages;
    private List<WebImage> partialMatchingImages;
    private List<WebPage> pagesWithMatchingImages;
    private List<WebImage> visuallySimilarImages;
    private String message;
    
    public WebDetectionResponse() {}
    
    public WebDetectionResponse(List<WebEntity> webEntities, List<WebImage> fullMatchingImages,
                               List<WebImage> partialMatchingImages, List<WebPage> pagesWithMatchingImages,
                               List<WebImage> visuallySimilarImages, String message) {
        this.webEntities = webEntities;
        this.fullMatchingImages = fullMatchingImages;
        this.partialMatchingImages = partialMatchingImages;
        this.pagesWithMatchingImages = pagesWithMatchingImages;
        this.visuallySimilarImages = visuallySimilarImages;
        this.message = message;
    }
    
    // Getters and Setters
    public List<WebEntity> getWebEntities() {
        return webEntities;
    }
    
    public void setWebEntities(List<WebEntity> webEntities) {
        this.webEntities = webEntities;
    }
    
    public List<WebImage> getFullMatchingImages() {
        return fullMatchingImages;
    }
    
    public void setFullMatchingImages(List<WebImage> fullMatchingImages) {
        this.fullMatchingImages = fullMatchingImages;
    }
    
    public List<WebImage> getPartialMatchingImages() {
        return partialMatchingImages;
    }
    
    public void setPartialMatchingImages(List<WebImage> partialMatchingImages) {
        this.partialMatchingImages = partialMatchingImages;
    }
    
    public List<WebPage> getPagesWithMatchingImages() {
        return pagesWithMatchingImages;
    }
    
    public void setPagesWithMatchingImages(List<WebPage> pagesWithMatchingImages) {
        this.pagesWithMatchingImages = pagesWithMatchingImages;
    }
    
    public List<WebImage> getVisuallySimilarImages() {
        return visuallySimilarImages;
    }
    
    public void setVisuallySimilarImages(List<WebImage> visuallySimilarImages) {
        this.visuallySimilarImages = visuallySimilarImages;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    // 내부 클래스들
    public static class WebEntity {
        private String entityId;
        private String description;
        private float score;
        
        public WebEntity() {}
        
        public WebEntity(String entityId, String description, float score) {
            this.entityId = entityId;
            this.description = description;
            this.score = score;
        }
        
        // Getters and Setters
        public String getEntityId() {
            return entityId;
        }
        
        public void setEntityId(String entityId) {
            this.entityId = entityId;
        }
        
        public String getDescription() {
            return description;
        }
        
        public void setDescription(String description) {
            this.description = description;
        }
        
        public float getScore() {
            return score;
        }
        
        public void setScore(float score) {
            this.score = score;
        }
    }
    
    public static class WebImage {
        private String url;
        private float score;
        
        public WebImage() {}
        
        public WebImage(String url, float score) {
            this.url = url;
            this.score = score;
        }
        
        // Getters and Setters
        public String getUrl() {
            return url;
        }
        
        public void setUrl(String url) {
            this.url = url;
        }
        
        public float getScore() {
            return score;
        }
        
        public void setScore(float score) {
            this.score = score;
        }
    }
    
    public static class WebPage {
        private String url;
        private String pageTitle;
        private float score;
        
        public WebPage() {}
        
        public WebPage(String url, String pageTitle, float score) {
            this.url = url;
            this.pageTitle = pageTitle;
            this.score = score;
        }
        
        // Getters and Setters
        public String getUrl() {
            return url;
        }
        
        public void setUrl(String url) {
            this.url = url;
        }
        
        public String getPageTitle() {
            return pageTitle;
        }
        
        public void setPageTitle(String pageTitle) {
            this.pageTitle = pageTitle;
        }
        
        public float getScore() {
            return score;
        }
        
        public void setScore(float score) {
            this.score = score;
        }
    }
}


