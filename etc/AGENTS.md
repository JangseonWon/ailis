# AGENTS.md

## 저장소 역할

`file-server`은(는) Kotlin 기반 파일 저장·조회 서버와 공통 빌드 구성이다.

## 확인된 구조

- 빌드/언어 단서: Gradle Kotlin DSL, 멀티모듈
- 현재 추적 상태: 9개의 추적된 주 소스 파일, 추적된 테스트 파일 없음
- 빌드 정의: `build.gradle.kts`, `server/build.gradle.kts`, `settings.gradle.kts`
- 대표 구현 경로: `server/src/main/kotlin/com/greencross/lis/Application.kt`, `server/src/main/kotlin/com/greencross/lis/JsonConfig.kt`, `server/src/main/kotlin/com/greencross/lis/WebConfig.kt`, `server/src/main/kotlin/com/greencross/lis/r2dbc/SampleRepository.kt`, `server/src/main/kotlin/com/greencross/lis/r2dbc/TestRepository.kt`

## 공통 지침

이 저장소는 LIMS 1 작업공간의 **api-server** 카테고리다. 공통 규칙(에이전트 행동, 도메인 변경 원칙, 구현 규칙, 빌드·검증, 커밋 범위, 보안, 함정 레지스트리)은 작업공간 루트 `AGENTS.md`를 단일 권위 문서로 따른다. 규칙이 바뀌면 루트만 고친다. 이 파일에는 저장소 고유 사실만 둔다.

- 카테고리 플레이북: 루트 `AGENTS.md` → "카테고리 플레이북" → api-server
- 이 저장소가 루트의 "함정 레지스트리"에 등재돼 있는지 작업 전 확인한다.
