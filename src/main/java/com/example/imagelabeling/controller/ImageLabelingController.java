package com.example.imagelabeling.controller;

import com.example.imagelabeling.dto.ImageLabelResponse;
import com.example.imagelabeling.dto.SafeSearchResponse;
import com.example.imagelabeling.dto.ImageAnalysisResponse;
import com.example.imagelabeling.dto.WebDetectionResponse;
import com.example.imagelabeling.dto.FaceDetectionResponse;
import com.example.imagelabeling.service.ImageLabelingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Controller;
import org.springframework.web.servlet.view.RedirectView;

@RestController
@RequestMapping("/api/image")
@CrossOrigin(origins = "*") // 프론트엔드에서 호출할 수 있도록 CORS 허용
public class ImageLabelingController {
    
    @Autowired
    private ImageLabelingService imageLabelingService;
    
    /**
     * 이미지 라벨링 API
     * ML Kit와 동일한 기능을 제공하는 엔드포인트
     * 
     * @param file 분석할 이미지 파일
     * @return 감지된 라벨들과 신뢰도 점수
     */
    @PostMapping("/analyze")
    public ResponseEntity<ImageLabelResponse> analyzeImage(
            @RequestParam("image") MultipartFile file) {
        
        try {
            // 파일 유효성 검사
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(new ImageLabelResponse(null, "이미지 파일이 비어있습니다."));
            }
            
            // 파일 크기 제한 (10MB)
            if (file.getSize() > 10 * 1024 * 1024) {
                return ResponseEntity.badRequest()
                    .body(new ImageLabelResponse(null, "파일 크기는 10MB를 초과할 수 없습니다."));
            }
            
            // 이미지 형식 검사
            if (!imageLabelingService.isValidImageFormat(file.getContentType())) {
                return ResponseEntity.badRequest()
                    .body(new ImageLabelResponse(null, 
                        "지원되지 않는 이미지 형식입니다. (지원 형식: JPEG, PNG, GIF, BMP, WebP)"));
            }
            
            // 이미지 분석 실행
            ImageLabelResponse response = imageLabelingService.analyzeImage(file);
            
            if (response.getLabels() == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ImageLabelResponse(null, 
                    "서버 오류가 발생했습니다: " + e.getMessage()));
        }
    }
    
    /**
     * API 상태 확인 엔드포인트
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Image Labeling API is running!");
    }
    
    /**
     * 이미지 라벨링과 Safe Search를 함께 분석하는 API
     * 
     * @param file 분석할 이미지 파일
     * @return 라벨과 Safe Search 결과
     */
    @PostMapping("/analyze-complete")
    public ResponseEntity<ImageAnalysisResponse> analyzeImageComplete(
            @RequestParam("image") MultipartFile file) {
        
        try {
            // 파일 유효성 검사
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(new ImageAnalysisResponse(null, null, "이미지 파일이 비어있습니다."));
            }
            
            // 파일 크기 제한 (10MB)
            if (file.getSize() > 10 * 1024 * 1024) {
                return ResponseEntity.badRequest()
                    .body(new ImageAnalysisResponse(null, null, "파일 크기는 10MB를 초과할 수 없습니다."));
            }
            
            // 이미지 형식 검사
            if (!imageLabelingService.isValidImageFormat(file.getContentType())) {
                return ResponseEntity.badRequest()
                    .body(new ImageAnalysisResponse(null, null, 
                        "지원되지 않는 이미지 형식입니다. (지원 형식: JPEG, PNG, GIF, BMP, WebP)"));
            }
            
            // 이미지 분석 실행
            ImageAnalysisResponse response = imageLabelingService.analyzeImageComplete(file);
            
            if (response.getLabels() == null && response.getSafeSearch() == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ImageAnalysisResponse(null, null, 
                    "서버 오류가 발생했습니다: " + e.getMessage()));
        }
    }
    
    /**
     * Safe Search만 분석하는 API
     * 
     * @param file 분석할 이미지 파일
     * @return Safe Search 결과
     */
    @PostMapping("/safe-search")
    public ResponseEntity<SafeSearchResponse> analyzeSafeSearch(
            @RequestParam("image") MultipartFile file) {
        
        try {
            // 파일 유효성 검사
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(new SafeSearchResponse(null, null, null, null, null, "이미지 파일이 비어있습니다."));
            }
            
            // 파일 크기 제한 (10MB)
            if (file.getSize() > 10 * 1024 * 1024) {
                return ResponseEntity.badRequest()
                    .body(new SafeSearchResponse(null, null, null, null, null, "파일 크기는 10MB를 초과할 수 없습니다."));
            }
            
            // 이미지 형식 검사
            if (!imageLabelingService.isValidImageFormat(file.getContentType())) {
                return ResponseEntity.badRequest()
                    .body(new SafeSearchResponse(null, null, null, null, null, 
                        "지원되지 않는 이미지 형식입니다. (지원 형식: JPEG, PNG, GIF, BMP, WebP)"));
            }
            
            // Safe Search 분석 실행
            SafeSearchResponse response = imageLabelingService.analyzeSafeSearch(file);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new SafeSearchResponse(null, null, null, null, null, 
                    "서버 오류가 발생했습니다: " + e.getMessage()));
        }
    }
    
    /**
     * Web Detection만 분석하는 API
     * 
     * @param file 분석할 이미지 파일
     * @return Web Detection 결과
     */
    @PostMapping("/web-detection")
    public ResponseEntity<WebDetectionResponse> analyzeWebDetection(
            @RequestParam("image") MultipartFile file) {
        
        try {
            // 파일 유효성 검사
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(new WebDetectionResponse(null, null, null, null, null, "이미지 파일이 비어있습니다."));
            }
            
            // 파일 크기 제한 (10MB)
            if (file.getSize() > 10 * 1024 * 1024) {
                return ResponseEntity.badRequest()
                    .body(new WebDetectionResponse(null, null, null, null, null, "파일 크기는 10MB를 초과할 수 없습니다."));
            }
            
            // 이미지 형식 검사
            if (!imageLabelingService.isValidImageFormat(file.getContentType())) {
                return ResponseEntity.badRequest()
                    .body(new WebDetectionResponse(null, null, null, null, null, 
                        "지원되지 않는 이미지 형식입니다. (지원 형식: JPEG, PNG, GIF, BMP, WebP)"));
            }
            
            // Web Detection 분석 실행
            WebDetectionResponse response = imageLabelingService.analyzeWebDetection(file);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new WebDetectionResponse(null, null, null, null, null, 
                    "서버 오류가 발생했습니다: " + e.getMessage()));
        }
    }
    
    /**
     * 모든 기능을 포함한 완전한 이미지 분석 API
     * 라벨링 + Safe Search + Web Detection
     * 
     * @param file 분석할 이미지 파일
     * @return 모든 분석 결과
     */
    @PostMapping("/analyze-full")
    public ResponseEntity<ImageAnalysisResponse> analyzeImageFull(
            @RequestParam("image") MultipartFile file) {
        
        try {
            // 파일 유효성 검사
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(new ImageAnalysisResponse(null, null, null, "이미지 파일이 비어있습니다."));
            }
            
            // 파일 크기 제한 (10MB)
            if (file.getSize() > 10 * 1024 * 1024) {
                return ResponseEntity.badRequest()
                    .body(new ImageAnalysisResponse(null, null, null, "파일 크기는 10MB를 초과할 수 없습니다."));
            }
            
            // 이미지 형식 검사
            if (!imageLabelingService.isValidImageFormat(file.getContentType())) {
                return ResponseEntity.badRequest()
                    .body(new ImageAnalysisResponse(null, null, null, 
                        "지원되지 않는 이미지 형식입니다. (지원 형식: JPEG, PNG, GIF, BMP, WebP)"));
            }
            
            // 전체 이미지 분석 실행
            ImageAnalysisResponse response = imageLabelingService.analyzeImageFull(file);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ImageAnalysisResponse(null, null, null, 
                    "서버 오류가 발생했습니다: " + e.getMessage()));
        }
    }
    
    /**
     * Face Detection 분석 API (얼굴 인식 + 감정 분석)
     * 
     * @param file 분석할 이미지 파일
     * @return Face Detection 결과
     */
    @PostMapping("/face-detection")
    public ResponseEntity<FaceDetectionResponse> analyzeFaceDetection(
            @RequestParam("image") MultipartFile file) {
        
        try {
            // 파일 유효성 검사
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(new FaceDetectionResponse(null, "이미지 파일이 비어있습니다."));
            }
            
            // 파일 크기 제한 (10MB)
            if (file.getSize() > 10 * 1024 * 1024) {
                return ResponseEntity.badRequest()
                    .body(new FaceDetectionResponse(null, "파일 크기는 10MB를 초과할 수 없습니다."));
            }
            
            // 이미지 형식 검사
            if (!imageLabelingService.isValidImageFormat(file.getContentType())) {
                return ResponseEntity.badRequest()
                    .body(new FaceDetectionResponse(null, 
                        "지원되지 않는 이미지 형식입니다. (지원 형식: JPEG, PNG, GIF, BMP, WebP)"));
            }
            
            // Face Detection 분석 실행
            FaceDetectionResponse response = imageLabelingService.analyzeFaceDetection(file);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new FaceDetectionResponse(null, 
                    "서버 오류가 발생했습니다: " + e.getMessage()));
        }
    }
    
    /**
     * 유명인 인식 API
     * 
     * @param file 분석할 이미지 파일
     * @return 유명인 인식 결과
     */
    @PostMapping("/celebrity-recognition")
    public ResponseEntity<WebDetectionResponse> analyzeCelebrity(
            @RequestParam("image") MultipartFile file) {
        
        try {
            // 파일 유효성 검사
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(new WebDetectionResponse(null, null, null, null, null, "이미지 파일이 비어있습니다."));
            }
            
            // 파일 크기 제한 (10MB)
            if (file.getSize() > 10 * 1024 * 1024) {
                return ResponseEntity.badRequest()
                    .body(new WebDetectionResponse(null, null, null, null, null, "파일 크기는 10MB를 초과할 수 없습니다."));
            }
            
            // 이미지 형식 검사
            if (!imageLabelingService.isValidImageFormat(file.getContentType())) {
                return ResponseEntity.badRequest()
                    .body(new WebDetectionResponse(null, null, null, null, null, 
                        "지원되지 않는 이미지 형식입니다. (지원 형식: JPEG, PNG, GIF, BMP, WebP)"));
            }
            
            // 유명인 인식 분석 실행
            WebDetectionResponse response = imageLabelingService.analyzeCelebrity(file);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new WebDetectionResponse(null, null, null, null, null, 
                    "서버 오류가 발생했습니다: " + e.getMessage()));
        }
    }
    
    /**
     * 지원되는 이미지 형식 정보 제공
     */
    @GetMapping("/supported-formats")
    public ResponseEntity<String[]> getSupportedFormats() {
        String[] formats = {
            "image/jpeg", "image/jpg", "image/png", 
            "image/gif", "image/bmp", "image/webp"
        };
        return ResponseEntity.ok(formats);
    }
}

