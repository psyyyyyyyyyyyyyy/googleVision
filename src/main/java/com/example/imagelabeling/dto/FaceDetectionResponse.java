package com.example.imagelabeling.dto;

import java.util.List;

public class FaceDetectionResponse {
    private List<FaceInfo> faces;
    private String message;
    
    public FaceDetectionResponse() {}
    
    public FaceDetectionResponse(List<FaceInfo> faces, String message) {
        this.faces = faces;
        this.message = message;
    }
    
    // Getters and Setters
    public List<FaceInfo> getFaces() {
        return faces;
    }
    
    public void setFaces(List<FaceInfo> faces) {
        this.faces = faces;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public static class FaceInfo {
        private BoundingBox boundingBox;
        private float detectionConfidence;
        private String joyLikelihood;
        private String sorrowLikelihood;
        private String angerLikelihood;
        private String surpriseLikelihood;
        private String underExposedLikelihood;
        private String blurredLikelihood;
        private String headwearLikelihood;
        private float rollAngle;
        private float panAngle;
        private float tiltAngle;
        private List<Landmark> landmarks;
        
        public FaceInfo() {}
        
        public FaceInfo(BoundingBox boundingBox, float detectionConfidence, String joyLikelihood,
                       String sorrowLikelihood, String angerLikelihood, String surpriseLikelihood,
                       String underExposedLikelihood, String blurredLikelihood, String headwearLikelihood,
                       float rollAngle, float panAngle, float tiltAngle, List<Landmark> landmarks) {
            this.boundingBox = boundingBox;
            this.detectionConfidence = detectionConfidence;
            this.joyLikelihood = joyLikelihood;
            this.sorrowLikelihood = sorrowLikelihood;
            this.angerLikelihood = angerLikelihood;
            this.surpriseLikelihood = surpriseLikelihood;
            this.underExposedLikelihood = underExposedLikelihood;
            this.blurredLikelihood = blurredLikelihood;
            this.headwearLikelihood = headwearLikelihood;
            this.rollAngle = rollAngle;
            this.panAngle = panAngle;
            this.tiltAngle = tiltAngle;
            this.landmarks = landmarks;
        }
        
        // Getters and Setters
        public BoundingBox getBoundingBox() {
            return boundingBox;
        }
        
        public void setBoundingBox(BoundingBox boundingBox) {
            this.boundingBox = boundingBox;
        }
        
        public float getDetectionConfidence() {
            return detectionConfidence;
        }
        
        public void setDetectionConfidence(float detectionConfidence) {
            this.detectionConfidence = detectionConfidence;
        }
        
        public String getJoyLikelihood() {
            return joyLikelihood;
        }
        
        public void setJoyLikelihood(String joyLikelihood) {
            this.joyLikelihood = joyLikelihood;
        }
        
        public String getSorrowLikelihood() {
            return sorrowLikelihood;
        }
        
        public void setSorrowLikelihood(String sorrowLikelihood) {
            this.sorrowLikelihood = sorrowLikelihood;
        }
        
        public String getAngerLikelihood() {
            return angerLikelihood;
        }
        
        public void setAngerLikelihood(String angerLikelihood) {
            this.angerLikelihood = angerLikelihood;
        }
        
        public String getSurpriseLikelihood() {
            return surpriseLikelihood;
        }
        
        public void setSurpriseLikelihood(String surpriseLikelihood) {
            this.surpriseLikelihood = surpriseLikelihood;
        }
        
        public String getUnderExposedLikelihood() {
            return underExposedLikelihood;
        }
        
        public void setUnderExposedLikelihood(String underExposedLikelihood) {
            this.underExposedLikelihood = underExposedLikelihood;
        }
        
        public String getBlurredLikelihood() {
            return blurredLikelihood;
        }
        
        public void setBlurredLikelihood(String blurredLikelihood) {
            this.blurredLikelihood = blurredLikelihood;
        }
        
        public String getHeadwearLikelihood() {
            return headwearLikelihood;
        }
        
        public void setHeadwearLikelihood(String headwearLikelihood) {
            this.headwearLikelihood = headwearLikelihood;
        }
        
        public float getRollAngle() {
            return rollAngle;
        }
        
        public void setRollAngle(float rollAngle) {
            this.rollAngle = rollAngle;
        }
        
        public float getPanAngle() {
            return panAngle;
        }
        
        public void setPanAngle(float panAngle) {
            this.panAngle = panAngle;
        }
        
        public float getTiltAngle() {
            return tiltAngle;
        }
        
        public void setTiltAngle(float tiltAngle) {
            this.tiltAngle = tiltAngle;
        }
        
        public List<Landmark> getLandmarks() {
            return landmarks;
        }
        
        public void setLandmarks(List<Landmark> landmarks) {
            this.landmarks = landmarks;
        }
    }
    
    public static class BoundingBox {
        private int x;
        private int y;
        private int width;
        private int height;
        
        public BoundingBox() {}
        
        public BoundingBox(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
        
        // Getters and Setters
        public int getX() {
            return x;
        }
        
        public void setX(int x) {
            this.x = x;
        }
        
        public int getY() {
            return y;
        }
        
        public void setY(int y) {
            this.y = y;
        }
        
        public int getWidth() {
            return width;
        }
        
        public void setWidth(int width) {
            this.width = width;
        }
        
        public int getHeight() {
            return height;
        }
        
        public void setHeight(int height) {
            this.height = height;
        }
    }
    
    public static class Landmark {
        private String type;
        private float x;
        private float y;
        
        public Landmark() {}
        
        public Landmark(String type, float x, float y) {
            this.type = type;
            this.x = x;
            this.y = y;
        }
        
        // Getters and Setters
        public String getType() {
            return type;
        }
        
        public void setType(String type) {
            this.type = type;
        }
        
        public float getX() {
            return x;
        }
        
        public void setX(float x) {
            this.x = x;
        }
        
        public float getY() {
            return y;
        }
        
        public void setY(float y) {
            this.y = y;
        }
    }
}


