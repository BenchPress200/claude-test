# Claude Code 실습 프로젝트

Claude Code 실습을 위한 게시글(Post) CRUD 및 단위 테스트 작성 프로젝트.

## 프로젝트 개요

- **목적**: Claude Code를 활용한 Spring Boot 백엔드 개발 실습
- **주요 기능**: 게시글 생성/조회/수정/삭제(CRUD) REST API
- **학습 목표**: Claude Code와 함께 기능 구현 및 단위 테스트 작성

## 기술 스택

- **언어**: Java 21
- **프레임워크**: Spring Boot 4.0.3
- **DB**: MySQL (`claude_test` 스키마, localhost:3306)
- **ORM**: Spring Data JPA / Hibernate
- **유틸**: Lombok
- **빌드**: Gradle
- **테스트**: JUnit 5, Spring Boot Test

## 패키지 구조

```
com.benchpress200.claudetest
├── controller    # REST 컨트롤러
├── service       # 비즈니스 로직
├── repository    # JPA 레포지토리
├── domain        # 엔티티
└── dto           # 요청/응답 DTO
```

## 개발 규칙

### 일반
- Lombok 어노테이션 적극 활용 (`@Getter`, `@Builder`, `@RequiredArgsConstructor` 등)
- `@Transactional`은 서비스 레이어에서만 사용
- 엔티티를 컨트롤러에 직접 노출하지 않음 — DTO를 통해 응답

### API 설계
자세한 규칙: [rules/api-design.md](rules/api-design.md)

### 테스트
자세한 규칙: [rules/testing.md](rules/testing.md)

## 주요 명령어

```bash
# 빌드
./gradlew build

# 테스트 실행
./gradlew clean test

# 애플리케이션 실행
./gradlew bootRun
```
