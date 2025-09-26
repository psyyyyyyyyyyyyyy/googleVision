package com.example.imagelabeling.service;

import com.example.imagelabeling.dto.ImageLabelResponse;
import com.example.imagelabeling.dto.SafeSearchResponse;
import com.example.imagelabeling.dto.ImageAnalysisResponse;
import com.example.imagelabeling.dto.WebDetectionResponse;
import com.example.imagelabeling.dto.FaceDetectionResponse;
import com.google.cloud.vision.v1.*;
import com.google.protobuf.ByteString;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class ImageLabelingService {
    
    /**
     * 업로드된 이미지 파일을 분석하여 라벨을 추출합니다.
     * ML Kit와 동일한 기능을 Google Cloud Vision API로 구현
     */
    public ImageLabelResponse analyzeImage(MultipartFile file) {
        try {
            // 이미지 파일을 바이트 배열로 변환
            byte[] imageBytes = file.getBytes();
            ByteString imgBytes = ByteString.copyFrom(imageBytes);
            
            // Vision API 클라이언트 생성
            try (ImageAnnotatorClient vision = ImageAnnotatorClient.create()) {
                
                // 이미지 객체 생성
                Image img = Image.newBuilder().setContent(imgBytes).build();
                
                // 라벨 감지 기능 설정 (ML Kit와 동일한 기능)
                Feature feat = Feature.newBuilder().setType(Feature.Type.LABEL_DETECTION).build();
                AnnotateImageRequest request = AnnotateImageRequest.newBuilder()
                        .addFeatures(feat)
                        .setImage(img)
                        .build();
                
                // API 호출
                BatchAnnotateImagesResponse response = vision.batchAnnotateImages(
                        List.of(request));
                List<AnnotateImageResponse> responses = response.getResponsesList();
                
                // 결과 처리
                List<ImageLabelResponse.LabelInfo> labels = new ArrayList<>();
                
                for (AnnotateImageResponse res : responses) {
                    if (res.hasError()) {
                        return new ImageLabelResponse(null, 
                            "이미지 분석 중 오류가 발생했습니다: " + res.getError().getMessage());
                    }
                    
                    // 감지된 라벨들을 DTO로 변환 (ML Kit 결과와 동일한 형태)
                    for (EntityAnnotation annotation : res.getLabelAnnotationsList()) {
                        labels.add(new ImageLabelResponse.LabelInfo(
                            annotation.getDescription(),
                            annotation.getScore()
                        ));
                    }
                }
                
                return new ImageLabelResponse(labels, "이미지 분석이 완료되었습니다.");
                
            }
        } catch (IOException e) {
            return new ImageLabelResponse(null, 
                "이미지 처리 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
    
    /**
     * 이미지 라벨링과 Safe Search를 함께 분석합니다.
     */
    public ImageAnalysisResponse analyzeImageComplete(MultipartFile file) {
        try {
            // 이미지 파일을 바이트 배열로 변환
            byte[] imageBytes = file.getBytes();
            ByteString imgBytes = ByteString.copyFrom(imageBytes);
            
            // Vision API 클라이언트 생성
            try (ImageAnnotatorClient vision = ImageAnnotatorClient.create()) {
                
                // 이미지 객체 생성
                Image img = Image.newBuilder().setContent(imgBytes).build();
                
                // 라벨 감지와 Safe Search 기능 설정
                Feature labelFeature = Feature.newBuilder().setType(Feature.Type.LABEL_DETECTION).build();
                Feature safeSearchFeature = Feature.newBuilder().setType(Feature.Type.SAFE_SEARCH_DETECTION).build();
                
                AnnotateImageRequest request = AnnotateImageRequest.newBuilder()
                        .addFeatures(labelFeature)
                        .addFeatures(safeSearchFeature)
                        .setImage(img)
                        .build();
                
                // API 호출
                BatchAnnotateImagesResponse response = vision.batchAnnotateImages(List.of(request));
                List<AnnotateImageResponse> responses = response.getResponsesList();
                
                // 결과 처리
                List<ImageLabelResponse.LabelInfo> labels = new ArrayList<>();
                SafeSearchResponse safeSearch = null;
                
                for (AnnotateImageResponse res : responses) {
                    if (res.hasError()) {
                        return new ImageAnalysisResponse(null, null,
                            "이미지 분석 중 오류가 발생했습니다: " + res.getError().getMessage());
                    }
                    
                    // 라벨 정보 처리
                    for (EntityAnnotation annotation : res.getLabelAnnotationsList()) {
                        labels.add(new ImageLabelResponse.LabelInfo(
                            annotation.getDescription(),
                            annotation.getScore()
                        ));
                    }
                    
                    // Safe Search 정보 처리
                    if (res.hasSafeSearchAnnotation()) {
                        SafeSearchAnnotation safeSearchAnnotation = res.getSafeSearchAnnotation();
                        safeSearch = new SafeSearchResponse(
                            getLikelihoodText(safeSearchAnnotation.getAdult()),
                            getLikelihoodText(safeSearchAnnotation.getSpoof()),
                            getLikelihoodText(safeSearchAnnotation.getMedical()),
                            getLikelihoodText(safeSearchAnnotation.getViolence()),
                            getLikelihoodText(safeSearchAnnotation.getRacy()),
                            "Safe Search 분석이 완료되었습니다."
                        );
                    }
                }
                
                return new ImageAnalysisResponse(labels, safeSearch, "이미지 분석이 완료되었습니다.");
                
            }
        } catch (IOException e) {
            return new ImageAnalysisResponse(null, null,
                "이미지 처리 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
    
    /**
     * Safe Search 결과만 분석합니다.
     */
    public SafeSearchResponse analyzeSafeSearch(MultipartFile file) {
        try {
            byte[] imageBytes = file.getBytes();
            ByteString imgBytes = ByteString.copyFrom(imageBytes);
            
            try (ImageAnnotatorClient vision = ImageAnnotatorClient.create()) {
                Image img = Image.newBuilder().setContent(imgBytes).build();
                Feature feat = Feature.newBuilder().setType(Feature.Type.SAFE_SEARCH_DETECTION).build();
                AnnotateImageRequest request = AnnotateImageRequest.newBuilder()
                        .addFeatures(feat)
                        .setImage(img)
                        .build();
                
                BatchAnnotateImagesResponse response = vision.batchAnnotateImages(List.of(request));
                List<AnnotateImageResponse> responses = response.getResponsesList();
                
                for (AnnotateImageResponse res : responses) {
                    if (res.hasError()) {
                        return new SafeSearchResponse(null, null, null, null, null,
                            "Safe Search 분석 중 오류가 발생했습니다: " + res.getError().getMessage());
                    }
                    
                    if (res.hasSafeSearchAnnotation()) {
                        SafeSearchAnnotation annotation = res.getSafeSearchAnnotation();
                        return new SafeSearchResponse(
                            getLikelihoodText(annotation.getAdult()),
                            getLikelihoodText(annotation.getSpoof()),
                            getLikelihoodText(annotation.getMedical()),
                            getLikelihoodText(annotation.getViolence()),
                            getLikelihoodText(annotation.getRacy()),
                            "Safe Search 분석이 완료되었습니다."
                        );
                    }
                }
                
                return new SafeSearchResponse(null, null, null, null, null,
                    "Safe Search 정보를 찾을 수 없습니다.");
                
            }
        } catch (IOException e) {
            return new SafeSearchResponse(null, null, null, null, null,
                "이미지 처리 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
    
    /**
     * Likelihood 값을 한국어 텍스트로 변환
     */
    private String getLikelihoodText(Likelihood likelihood) {
        switch (likelihood) {
            case UNKNOWN:
                return "알 수 없음";
            case VERY_UNLIKELY:
                return "매우 낮음";
            case UNLIKELY:
                return "낮음";
            case POSSIBLE:
                return "보통";
            case LIKELY:
                return "높음";
            case VERY_LIKELY:
                return "매우 높음";
            default:
                return "알 수 없음";
        }
    }
    
    /**
     * Web Detection 분석
     */
    public WebDetectionResponse analyzeWebDetection(MultipartFile file) {
        try {
            byte[] imageBytes = file.getBytes();
            ByteString imgBytes = ByteString.copyFrom(imageBytes);
            
            try (ImageAnnotatorClient vision = ImageAnnotatorClient.create()) {
                Image img = Image.newBuilder().setContent(imgBytes).build();
                Feature feat = Feature.newBuilder().setType(Feature.Type.WEB_DETECTION).build();
                AnnotateImageRequest request = AnnotateImageRequest.newBuilder()
                        .addFeatures(feat)
                        .setImage(img)
                        .build();
                
                BatchAnnotateImagesResponse response = vision.batchAnnotateImages(List.of(request));
                List<AnnotateImageResponse> responses = response.getResponsesList();
                
                for (AnnotateImageResponse res : responses) {
                    if (res.hasError()) {
                        return new WebDetectionResponse(null, null, null, null, null,
                            "Web Detection 분석 중 오류가 발생했습니다: " + res.getError().getMessage());
                    }
                    
                    if (res.hasWebDetection()) {
                        WebDetection webDetection = res.getWebDetection();
                        
                        // Web Entities 변환
                        List<WebDetectionResponse.WebEntity> webEntities = new ArrayList<>();
                        for (WebDetection.WebEntity entity : webDetection.getWebEntitiesList()) {
                            webEntities.add(new WebDetectionResponse.WebEntity(
                                entity.getEntityId(),
                                entity.getDescription(),
                                entity.getScore()
                            ));
                        }
                        
                        // Full Matching Images 변환
                        List<WebDetectionResponse.WebImage> fullMatchingImages = new ArrayList<>();
                        for (WebDetection.WebImage image : webDetection.getFullMatchingImagesList()) {
                            fullMatchingImages.add(new WebDetectionResponse.WebImage(
                                image.getUrl(),
                                image.getScore()
                            ));
                        }
                        
                        // Partial Matching Images 변환
                        List<WebDetectionResponse.WebImage> partialMatchingImages = new ArrayList<>();
                        for (WebDetection.WebImage image : webDetection.getPartialMatchingImagesList()) {
                            partialMatchingImages.add(new WebDetectionResponse.WebImage(
                                image.getUrl(),
                                image.getScore()
                            ));
                        }
                        
                        // Pages with Matching Images 변환
                        List<WebDetectionResponse.WebPage> pagesWithMatchingImages = new ArrayList<>();
                        for (WebDetection.WebPage page : webDetection.getPagesWithMatchingImagesList()) {
                            pagesWithMatchingImages.add(new WebDetectionResponse.WebPage(
                                page.getUrl(),
                                page.getPageTitle(),
                                page.getScore()
                            ));
                        }
                        
                        // Visually Similar Images 변환
                        List<WebDetectionResponse.WebImage> visuallySimilarImages = new ArrayList<>();
                        for (WebDetection.WebImage image : webDetection.getVisuallySimilarImagesList()) {
                            visuallySimilarImages.add(new WebDetectionResponse.WebImage(
                                image.getUrl(),
                                image.getScore()
                            ));
                        }
                        
                        return new WebDetectionResponse(
                            webEntities,
                            fullMatchingImages,
                            partialMatchingImages,
                            pagesWithMatchingImages,
                            visuallySimilarImages,
                            "Web Detection 분석이 완료되었습니다."
                        );
                    }
                }
                
                return new WebDetectionResponse(null, null, null, null, null,
                    "Web Detection 정보를 찾을 수 없습니다.");
                
            }
        } catch (IOException e) {
            return new WebDetectionResponse(null, null, null, null, null,
                "Web Detection 처리 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
    
    /**
     * 모든 기능을 포함한 완전한 이미지 분석 (라벨링 + Safe Search + Web Detection)
     */
    public ImageAnalysisResponse analyzeImageFull(MultipartFile file) {
        try {
            byte[] imageBytes = file.getBytes();
            ByteString imgBytes = ByteString.copyFrom(imageBytes);
            
            try (ImageAnnotatorClient vision = ImageAnnotatorClient.create()) {
                Image img = Image.newBuilder().setContent(imgBytes).build();
                
                // 모든 기능 설정
                Feature labelFeature = Feature.newBuilder().setType(Feature.Type.LABEL_DETECTION).build();
                Feature safeSearchFeature = Feature.newBuilder().setType(Feature.Type.SAFE_SEARCH_DETECTION).build();
                Feature webDetectionFeature = Feature.newBuilder().setType(Feature.Type.WEB_DETECTION).build();
                
                AnnotateImageRequest request = AnnotateImageRequest.newBuilder()
                        .addFeatures(labelFeature)
                        .addFeatures(safeSearchFeature)
                        .addFeatures(webDetectionFeature)
                        .setImage(img)
                        .build();
                
                BatchAnnotateImagesResponse response = vision.batchAnnotateImages(List.of(request));
                List<AnnotateImageResponse> responses = response.getResponsesList();
                
                List<ImageLabelResponse.LabelInfo> labels = new ArrayList<>();
                SafeSearchResponse safeSearch = null;
                WebDetectionResponse webDetection = null;
                
                for (AnnotateImageResponse res : responses) {
                    if (res.hasError()) {
                        return new ImageAnalysisResponse(null, null, null,
                            "전체 이미지 분석 중 오류가 발생했습니다: " + res.getError().getMessage());
                    }
                    
                    // 라벨 정보 처리
                    for (EntityAnnotation annotation : res.getLabelAnnotationsList()) {
                        labels.add(new ImageLabelResponse.LabelInfo(
                            annotation.getDescription(),
                            annotation.getScore()
                        ));
                    }
                    
                    // Safe Search 정보 처리
                    if (res.hasSafeSearchAnnotation()) {
                        SafeSearchAnnotation safeSearchAnnotation = res.getSafeSearchAnnotation();
                        safeSearch = new SafeSearchResponse(
                            getLikelihoodText(safeSearchAnnotation.getAdult()),
                            getLikelihoodText(safeSearchAnnotation.getSpoof()),
                            getLikelihoodText(safeSearchAnnotation.getMedical()),
                            getLikelihoodText(safeSearchAnnotation.getViolence()),
                            getLikelihoodText(safeSearchAnnotation.getRacy()),
                            "Safe Search 분석이 완료되었습니다."
                        );
                    }
                    
                    // Web Detection 정보 처리
                    if (res.hasWebDetection()) {
                        WebDetection webDet = res.getWebDetection();
                        
                        List<WebDetectionResponse.WebEntity> webEntities = new ArrayList<>();
                        for (WebDetection.WebEntity entity : webDet.getWebEntitiesList()) {
                            webEntities.add(new WebDetectionResponse.WebEntity(
                                entity.getEntityId(),
                                entity.getDescription(),
                                entity.getScore()
                            ));
                        }
                        
                        List<WebDetectionResponse.WebImage> fullMatchingImages = new ArrayList<>();
                        for (WebDetection.WebImage image : webDet.getFullMatchingImagesList()) {
                            fullMatchingImages.add(new WebDetectionResponse.WebImage(
                                image.getUrl(),
                                image.getScore()
                            ));
                        }
                        
                        List<WebDetectionResponse.WebImage> partialMatchingImages = new ArrayList<>();
                        for (WebDetection.WebImage image : webDet.getPartialMatchingImagesList()) {
                            partialMatchingImages.add(new WebDetectionResponse.WebImage(
                                image.getUrl(),
                                image.getScore()
                            ));
                        }
                        
                        List<WebDetectionResponse.WebPage> pagesWithMatchingImages = new ArrayList<>();
                        for (WebDetection.WebPage page : webDet.getPagesWithMatchingImagesList()) {
                            pagesWithMatchingImages.add(new WebDetectionResponse.WebPage(
                                page.getUrl(),
                                page.getPageTitle(),
                                page.getScore()
                            ));
                        }
                        
                        List<WebDetectionResponse.WebImage> visuallySimilarImages = new ArrayList<>();
                        for (WebDetection.WebImage image : webDet.getVisuallySimilarImagesList()) {
                            visuallySimilarImages.add(new WebDetectionResponse.WebImage(
                                image.getUrl(),
                                image.getScore()
                            ));
                        }
                        
                        webDetection = new WebDetectionResponse(
                            webEntities,
                            fullMatchingImages,
                            partialMatchingImages,
                            pagesWithMatchingImages,
                            visuallySimilarImages,
                            "Web Detection 분석이 완료되었습니다."
                        );
                    }
                }
                
                return new ImageAnalysisResponse(labels, safeSearch, webDetection, "전체 이미지 분석이 완료되었습니다.");
                
            }
        } catch (IOException e) {
            return new ImageAnalysisResponse(null, null, null,
                "전체 이미지 분석 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
    
    /**
     * Face Detection 분석 (얼굴 인식 + 감정 분석)
     */
    public FaceDetectionResponse analyzeFaceDetection(MultipartFile file) {
        try {
            byte[] imageBytes = file.getBytes();
            ByteString imgBytes = ByteString.copyFrom(imageBytes);
            
            try (ImageAnnotatorClient vision = ImageAnnotatorClient.create()) {
                Image img = Image.newBuilder().setContent(imgBytes).build();
                Feature feat = Feature.newBuilder().setType(Feature.Type.FACE_DETECTION).build();
                AnnotateImageRequest request = AnnotateImageRequest.newBuilder()
                        .addFeatures(feat)
                        .setImage(img)
                        .build();
                
                BatchAnnotateImagesResponse response = vision.batchAnnotateImages(List.of(request));
                List<AnnotateImageResponse> responses = response.getResponsesList();
                
                for (AnnotateImageResponse res : responses) {
                    if (res.hasError()) {
                        return new FaceDetectionResponse(null,
                            "Face Detection 분석 중 오류가 발생했습니다: " + res.getError().getMessage());
                    }
                    
                    List<FaceDetectionResponse.FaceInfo> faces = new ArrayList<>();
                    
                    for (FaceAnnotation faceAnnotation : res.getFaceAnnotationsList()) {
                        // Bounding Box 정보
                        BoundingPoly boundingPoly = faceAnnotation.getBoundingPoly();
                        FaceDetectionResponse.BoundingBox boundingBox = null;
                        
                        if (boundingPoly.getVerticesCount() >= 2) {
                            Vertex topLeft = boundingPoly.getVertices(0);
                            Vertex bottomRight = boundingPoly.getVertices(2);
                            boundingBox = new FaceDetectionResponse.BoundingBox(
                                topLeft.getX(),
                                topLeft.getY(),
                                bottomRight.getX() - topLeft.getX(),
                                bottomRight.getY() - topLeft.getY()
                            );
                        }
                        
                        // 랜드마크 정보
                        List<FaceDetectionResponse.Landmark> landmarks = new ArrayList<>();
                        for (FaceAnnotation.Landmark landmark : faceAnnotation.getLandmarksList()) {
                            landmarks.add(new FaceDetectionResponse.Landmark(
                                landmark.getType().name(),
                                landmark.getPosition().getX(),
                                landmark.getPosition().getY()
                            ));
                        }
                        
                        // 얼굴 정보 생성
                        FaceDetectionResponse.FaceInfo faceInfo = new FaceDetectionResponse.FaceInfo(
                            boundingBox,
                            faceAnnotation.getDetectionConfidence(),
                            getLikelihoodText(faceAnnotation.getJoyLikelihood()),
                            getLikelihoodText(faceAnnotation.getSorrowLikelihood()),
                            getLikelihoodText(faceAnnotation.getAngerLikelihood()),
                            getLikelihoodText(faceAnnotation.getSurpriseLikelihood()),
                            getLikelihoodText(faceAnnotation.getUnderExposedLikelihood()),
                            getLikelihoodText(faceAnnotation.getBlurredLikelihood()),
                            getLikelihoodText(faceAnnotation.getHeadwearLikelihood()),
                            faceAnnotation.getRollAngle(),
                            faceAnnotation.getPanAngle(),
                            faceAnnotation.getTiltAngle(),
                            landmarks
                        );
                        
                        faces.add(faceInfo);
                    }
                    
                    String message = faces.size() > 0 ? 
                        faces.size() + "개의 얼굴이 감지되었습니다." : 
                        "얼굴이 감지되지 않았습니다.";
                    
                    return new FaceDetectionResponse(faces, message);
                }
                
                return new FaceDetectionResponse(null, "Face Detection 정보를 찾을 수 없습니다.");
                
            }
        } catch (IOException e) {
            return new FaceDetectionResponse(null,
                "Face Detection 처리 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
    
    /**
     * 유명인 인식 (Celebrity Recognition) - Web Detection의 Web Entities 활용
     */
    public WebDetectionResponse analyzeCelebrity(MultipartFile file) {
        try {
            byte[] imageBytes = file.getBytes();
            ByteString imgBytes = ByteString.copyFrom(imageBytes);
            
            try (ImageAnnotatorClient vision = ImageAnnotatorClient.create()) {
                Image img = Image.newBuilder().setContent(imgBytes).build();
                Feature feat = Feature.newBuilder().setType(Feature.Type.WEB_DETECTION).build();
                AnnotateImageRequest request = AnnotateImageRequest.newBuilder()
                        .addFeatures(feat)
                        .setImage(img)
                        .build();
                
                BatchAnnotateImagesResponse response = vision.batchAnnotateImages(List.of(request));
                List<AnnotateImageResponse> responses = response.getResponsesList();
                
                for (AnnotateImageResponse res : responses) {
                    if (res.hasError()) {
                        return new WebDetectionResponse(null, null, null, null, null,
                            "유명인 인식 분석 중 오류가 발생했습니다: " + res.getError().getMessage());
                    }
                    
                    if (res.hasWebDetection()) {
                        WebDetection webDetection = res.getWebDetection();
                        
                        // 유명인과 관련된 Web Entities만 필터링
                        List<WebDetectionResponse.WebEntity> celebrities = new ArrayList<>();
                        for (WebDetection.WebEntity entity : webDetection.getWebEntitiesList()) {
                            // 점수가 높고 사람 이름으로 보이는 엔티티들을 유명인으로 간주
                            if (entity.getScore() > 0.5 && isPotentialCelebrity(entity.getDescription())) {
                                celebrities.add(new WebDetectionResponse.WebEntity(
                                    entity.getEntityId(),
                                    entity.getDescription(),
                                    entity.getScore()
                                ));
                            }
                        }
                        
                        // 관련 웹페이지도 포함
                        List<WebDetectionResponse.WebPage> pages = new ArrayList<>();
                        for (WebDetection.WebPage page : webDetection.getPagesWithMatchingImagesList()) {
                            pages.add(new WebDetectionResponse.WebPage(
                                page.getUrl(),
                                page.getPageTitle(),
                                page.getScore()
                            ));
                        }
                        
                        String message = celebrities.size() > 0 ? 
                            "유명인이 감지되었을 가능성이 있습니다." : 
                            "유명인을 감지할 수 없습니다.";
                        
                        return new WebDetectionResponse(
                            celebrities,
                            null, // fullMatchingImages
                            null, // partialMatchingImages
                            pages,
                            null, // visuallySimilarImages
                            message
                        );
                    }
                }
                
                return new WebDetectionResponse(null, null, null, null, null,
                    "유명인 인식 정보를 찾을 수 없습니다.");
                
            }
        } catch (IOException e) {
            return new WebDetectionResponse(null, null, null, null, null,
                "유명인 인식 처리 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
    
    /**
     * 잠재적 유명인 이름인지 판단하는 헬퍼 메서드
     */
    private boolean isPotentialCelebrity(String description) {
        if (description == null || description.trim().isEmpty()) {
            return false;
        }
        
        // 사람 이름 패턴 확인 (간단한 휴리스틱)
        String[] words = description.split("\\s+");
        
        // 2-4개 단어로 구성되고, 첫 글자가 대문자인 경우
        if (words.length >= 2 && words.length <= 4) {
            for (String word : words) {
                if (word.length() > 0 && Character.isUpperCase(word.charAt(0))) {
                    continue;
                } else {
                    return false;
                }
            }
            return true;
        }
        
        return false;
    }
    
    /**
     * 지원되는 이미지 형식인지 확인
     */
    public boolean isValidImageFormat(String contentType) {
        return contentType != null && (
            contentType.equals("image/jpeg") ||
            contentType.equals("image/jpg") ||
            contentType.equals("image/png") ||
            contentType.equals("image/gif") ||
            contentType.equals("image/bmp") ||
            contentType.equals("image/webp")
        );
    }
}

