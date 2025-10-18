# Travel Diary (나만의 여행 기록 앱)

Skills and tools: Android Studio, Kotlin, SQLite
작업기간: 2024년 10월 1일 → 2024년 11월 30일
프로젝트 설명: 여행의 추억을 기록하는 앱
프로젝트 유형: Personal

## Travel Diary (나만의 여행 기록 앱)

프로젝트 개요

> ‘Travel Diary’는 사용자가 국내 여행 경험을 지역별로 기록하고 관리할 수 있는 안드로이드 애플리케이션입니다.
> 
> 
> 관광경영학과와의 협업을 통해 기획되었으며, 실제 여행자들이 자신만의 여행 일기장을 만들고 추억할 수 있는 공간을 제공하는 것을 목표로 합니다.
> 
- 개발 기간: 2024.10 ~ 2024.11 (초기 개발) / 2025.10 (유지보수)
- 역할: 안드로이드 앱 개발 전반 (1인 개발)
- 주요 기술: Kotlin, Android Studio, SQLite, Material Design, Custom View, KSP

---

## 주요 기능

1. 간편한 회원가입 및 로그인
    - 이름과 6자리 숫자로 간단히 가입 및 로그인
2. 지역별 일기 관리
    - 지도에서 9개 국내 도(道) 중 선택
    - 선택 지역의 여행 일기만 필터링 및 관리
3. 일기 작성 및 조회
    - 사진 + 텍스트 기반의 일기 작성, 수정, 삭제
    - RecyclerView를 통해 지역별 일기 목록 표시
4. 로컬 데이터베이스 관리
    - SQLite를 활용하여 사용자 및 일기 데이터 로컬 저장
    - 서버 없이도 완전한 오프라인 기록 기능 제공

## 앱 화면 미리보기

| 메인 화면 | 일기 목록 | 일기 작성 | 일기 내용 |
|:---:|:---:|:---:|:---:|
| <img src="https://github.com/user-attachments/assets/e84e0348-25e1-4322-b2b9-bb393b16dfc7" width="200"/> | <img src="https://github.com/user-attachments/assets/159ee6c6-f96c-42ae-b58b-e271b1f8eec2" width="200"/> | <img src="https://github.com/user-attachments/assets/009e948e-baa9-46fc-a425-d2ddf43d613c" width="200"/> | <img src="https://github.com/user-attachments/assets/aa4669c7-8b69-4efe-bad7-b3a3c1ec2732" width="200"/> |


## 적용 기술 및 아키텍처

| 구분 | 내용 |
| --- | --- |
| **Language** | Kotlin |
| **IDE** | Android Studio |
| **Architecture** | MVVM 패턴 적용 (데이터와 UI 분리) |
| **UI/UX** | Material Design, Custom View, CardView, RecyclerView |
| **Database** | SQLiteOpenHelper 기반 CRUD 직접 구현 |
| **Build** | KSP(Kotlin Symbol Processing) 적용으로 빌드 성능 최적화 |
| **Version Control** | Git, GitHub |

UI 특징

- XML 기반 레이아웃 + Material Design 컴포넌트
- Custom View로 지도 상 지역 선택 기능 직접 구현
- 직관적인 디자인과 부드러운 사용자 경험 제공

---

## 주요 트러블슈팅 및 해결 과정

### JDK 업그레이드로 인한 빌드 실패 → KSP 전환

문제

- JDK 17 환경에서 kapt가 자바 컴파일러 내부 API에 접근하지 못해 빌드 실패
- `-add-opens` 인자를 추가해도 환경별 호환성 문제가 지속됨

해결 과정

1. 임시 조치 대신 근본적인 해결책(KSP 전환)으로 방향 설정
2. `gradle/libs.versions.toml`에서 KSP 플러그인(`ksp = "1.9.0-1.0.13"`) 및 Glide-KSP 의존성 정의
3. `build.gradle.kts`에서 `kotlin("kapt")` → `alias(libs.plugins.ksp)`로 교체
4. `dependencies` 내 `kapt(...)` → `ksp(...)`로 수정

결과

- 빌드 시간 단축 및 안정성 향상
- 프로젝트 유지보수성과 확장성 강화
