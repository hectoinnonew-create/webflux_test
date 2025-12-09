# Spring Boot WebFlux + Resilience4j Demo

Spring Boot 3.x + WebFlux + WebClient를 사용하며, Resilience4j로 서킷브레이커, 재시도, 동시성 제한 기능을 구현한 데모 프로젝트입니다.

## 기술 스택

- **Spring Boot 3.2.1**
- **Spring WebFlux** - 리액티브 웹 프레임워크
- **WebClient** - 비동기 HTTP 클라이언트
- **Resilience4j** - 장애 허용 라이브러리
  - CircuitBreaker (서킷브레이커)
  - Retry (재시도)
  - Bulkhead (동시성 제한)
- **Lombok** - 보일러플레이트 코드 감소
- **Java 17**

## 주요 기능

### 1. CircuitBreaker (서킷브레이커)
- 외부 API 호출 실패 시 서킷을 열어 연쇄적인 장애 방지
- 설정된 실패율 임계값 초과 시 자동으로 서킷 오픈
- Half-Open 상태에서 일부 요청을 통해 서비스 복구 확인

### 2. Retry (재시도)
- 일시적인 장애 시 자동으로 재시도
- 지수 백오프(Exponential Backoff) 지원
- 최대 재시도 횟수 설정 가능

### 3. Bulkhead (동시성 제한)
- 동시 API 호출 수 제한
- 리소스 격리를 통한 장애 전파 방지
- Thread Pool 방식도 지원

## 프로젝트 구조

```
src/main/java/com/example/webflux/
├── WebfluxResilience4jApplication.java  # 메인 애플리케이션
├── config/
│   ├── WebClientConfig.java             # WebClient 설정
│   └── Resilience4jConfig.java          # Resilience4j 이벤트 리스너
├── controller/
│   └── ApiController.java               # REST 컨트롤러
├── service/
│   └── ExternalApiService.java          # 외부 API 호출 서비스
└── dto/
    ├── Post.java                        # Post DTO
    └── User.java                        # User DTO
```

## 빌드 및 실행

### 빌드
```bash
./gradlew build
```

### 실행
```bash
./gradlew bootRun
```

또는

```bash
java -jar build/libs/webflux-resilience4j-demo-0.0.1-SNAPSHOT.jar
```

## API 엔드포인트

애플리케이션은 기본적으로 `http://localhost:8080`에서 실행됩니다.

### 게시글 조회
```bash
# 모든 게시글 조회
curl http://localhost:8080/api/posts

# 특정 게시글 조회
curl http://localhost:8080/api/posts/1
```

### 사용자 조회
```bash
# 특정 사용자 조회
curl http://localhost:8080/api/users/1
```

### Health Check
```bash
curl http://localhost:8080/api/health
```

## 모니터링

Spring Boot Actuator를 통해 Resilience4j 상태를 모니터링할 수 있습니다.

```bash
# Health 체크
curl http://localhost:8080/actuator/health

# CircuitBreaker 상태 확인
curl http://localhost:8080/actuator/circuitbreakers

# Retry 상태 확인
curl http://localhost:8080/actuator/retries

# Bulkhead 상태 확인
curl http://localhost:8080/actuator/bulkheads
```

## 설정 커스터마이징

`src/main/resources/application.yml` 파일에서 Resilience4j 설정을 커스터마이징할 수 있습니다:

- **CircuitBreaker**: 실패율 임계값, 슬라이딩 윈도우 크기, Open 상태 유지 시간 등
- **Retry**: 최대 재시도 횟수, 재시도 간격, 지수 백오프 설정 등
- **Bulkhead**: 최대 동시 호출 수, 대기 시간 등

## 테스트

```bash
./gradlew test
```

## 라이선스

MIT License
