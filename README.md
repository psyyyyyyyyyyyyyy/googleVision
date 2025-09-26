# 이미지 라벨링 API

ML Kit의 이미지 라벨링 기능을 Spring Boot로 구현한 REST API입니다.
Google Cloud Vision API를 사용하여 ML Kit와 동일한 기능을 제공합니다.

## 주요 기능

- **400개 이상의 카테고리 인식**: 사람, 사물, 장소, 활동, 동물, 식물 등
- **높은 정확도**: ML Kit와 동일한 Google의 머신러닝 모델 사용
- **다양한 이미지 형식 지원**: JPEG, PNG, GIF, BMP, WebP
- **RESTful API**: 간단한 HTTP 요청으로 이미지 분석

## 설치 및 실행

### 1. Google Cloud 설정

1. [Google Cloud Console](https://console.cloud.google.com/)에서 프로젝트 생성
2. Vision API 활성화
3. 서비스 계정 생성 및 키 다운로드
4. 환경변수 설정:
   ```bash
   set GOOGLE_APPLICATION_CREDENTIALS=path\to\your\service-account-key.json
   set GOOGLE_CLOUD_PROJECT_ID=your-project-id
   ```

### 2. 애플리케이션 실행

```bash
# Maven으로 실행
mvn spring-boot:run

# 또는 JAR 파일 생성 후 실행
mvn clean package
java -jar target/image-labeling-api-0.0.1-SNAPSHOT.jar
```

## API 사용법

### 이미지 분석

**POST** `/api/image/analyze`

**요청:**

- Content-Type: `multipart/form-data`
- 파라미터: `image` (이미지 파일)

**응답 예시:**

```json
{
  "labels": [
    {
      "text": "경기장",
      "confidence": 0.9205354
    },
    {
      "text": "스포츠 시설",
      "confidence": 0.7531109
    },
    {
      "text": "축구",
      "confidence": 0.56384534
    }
  ],
  "message": "이미지 분석이 완료되었습니다."
}
```

### cURL 예시

```bash
curl -X POST \
  http://localhost:8080/api/image/analyze \
  -H "Content-Type: multipart/form-data" \
  -F "image=@your-image.jpg"
```

### 기타 엔드포인트

- **GET** `/api/image/health` - API 상태 확인
- **GET** `/api/image/supported-formats` - 지원되는 이미지 형식 조회

## ML Kit와의 비교

| 기능        | ML Kit (모바일) | 이 API (서버)           |
| ----------- | --------------- | ----------------------- |
| 플랫폼      | Android/iOS     | 웹/서버                 |
| 카테고리 수 | 400+            | 400+                    |
| 정확도      | 높음            | 동일 (같은 Google 모델) |
| 오프라인    | 지원            | 미지원                  |
| 커스텀 모델 | 지원            | 지원 가능               |

## 주의사항

1. **Google Cloud 비용**: Vision API 사용량에 따라 과금됩니다.
2. **파일 크기 제한**: 최대 10MB까지 지원합니다.
3. **인터넷 연결**: Google Cloud API 호출을 위해 인터넷 연결이 필요합니다.

## 문제 해결

### 인증 오류

- `GOOGLE_APPLICATION_CREDENTIALS` 환경변수가 올바르게 설정되었는지 확인
- 서비스 계정에 Vision API 권한이 있는지 확인

### API 호출 오류

- Vision API가 활성화되었는지 확인
- 프로젝트 ID가 올바른지 확인

## 라이선스

이 프로젝트는 MIT 라이선스 하에 배포됩니다.

