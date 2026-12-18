# SeichiLogApp (일본 애니메이션 성지순례 기록 앱)

일본 지역별 애니메이션 성지 정보를 탐색하고, 방문 기록(날짜·별점·소감)과 가고 싶은 곳(북마크)을 로컬 데이터베이스에 저장·관리하는 Android 앱입니다.

- **개발자:** 정은찬 (2024621017)
- **패키지명:** `com.example.seichilogapp`
- **저장소:** https://github.com/krjec051219-tech/SeichiLogApp

---

## 주요 기능

1. **성지 탐색 목록 (`SpotListFragment`)**
    - 초기 성지 데이터 9곳(도쿄 4곳 · 간사이 3곳 · 기타 2곳) 자동 삽입
    - 지역 필터 칩(`전체` / `도쿄` / `간사이` / `기타`) 및 작품명·장소명 실시간 검색(`SearchView`)
    - Room `Flow` 기반 상단 **순례 달성률**(`방문 수 / 전체 수`, `%`, `LinearProgressIndicator`) 실시간 반영
    - 지역별 그라데이션 배너 카드(`TOKYO`, `KANSAI`, `REGIONAL`) 및 `방문 완료` / `미방문` 상태 뱃지

2. **성지 상세 정보 (`SpotDetailFragment`)**
    - 지역 배너, 작품명, 위치 주소, 등장 장면 설명 표시
    - 상단 북마크 버튼으로 **가고 싶은 곳** 추가/해제 토글
    - 방문 기록 작성(`순례 방문 기록 남기기` / `추가 방문 기록 남기기`) 화면 이동

3. **방문 기록 작성·수정 (`RecordApplyFragment`)**
    - `DatePickerDialog`를 이용한 방문 일자 선택, `RatingBar`(1~5점) 만족도 평가, 한줄 소감 메모 입력
    - 빈 메모 입력 방지 유효성 검사 및 중복 저장 방지 처리
    - `withTransaction`으로 기록 저장·수정과 `pilgrimage_spots.isVisited` 상태 동기화 처리

4. **내 순례 수첩 (`MyPilgrimageFragment`)**
    - `방문 기록` / `가고 싶은 곳` 탭 전환 및 건수 요약 표시
    - `PopupMenu` 기반 **최신순 / 별점순** 정렬 토글 (SQLite `ORDER BY` 분기)
    - 기록 수정 및 삭제 확인 다이얼로그 제공 (삭제 후 해당 성지의 남은 기록 수에 따라 `isVisited` 자동 갱신)

---

## 개발 환경 및 기술 스택

| 항목 | 버전 / 구성 |
| :--- | :--- |
| IDE / OS | Android Studio (Windows) |
| Language / JDK | Kotlin (AGP 내장), Java Compatibility 11 |
| Gradle / AGP | Gradle 9.3.1 / AGP 9.1.1 |
| SDK | `compileSdk` 37 / `targetSdk` 36 / `minSdk` 26 |
| UI | XML, ViewBinding, Material Components 1.14.0, ConstraintLayout 2.2.2 |
| List / Navigation | RecyclerView 1.4.0 (`ListAdapter` + `DiffUtil`), Navigation 2.9.0 (`Bundle` 인자 전달) |
| Local DB | Room 2.7.2 + KSP 2.3.4 (`anime_pilgrimage_database`, version 1) |
| Async / Lifecycle | Coroutines 1.10.2, Lifecycle 2.9.0, Fragment KTX 1.8.6 |
| Test Environment | Android Emulator (`myPhone`) |

---

## 데이터베이스 구조 (`anime_pilgrimage_database`)

- **`pilgrimage_spots`**: 성지 기본 정보 (`spotId` PK, `animeTitle`, `spotName`, `region`, `address`, `sceneDescription`, `isVisited`)
- **`visit_records`**: 방문 기록 (`recordId` PK, `spotId` FK `CASCADE`, `visitDate`, `rating`, `memo`)
- **`bookmarks`**: 가고 싶은 곳 (`bookmarkId` PK, `spotId` FK `CASCADE` UNIQUE, `priority`, `createdAt`)

앱 최초 실행 시 `AppDatabase.SeedCallback`(`onCreate`)을 통해 도쿄·간사이·기타 권역 성지 9곳이 자동으로 등록됩니다.

---

## 프로젝트 구조

```text
app/src/main/
├── java/com/example/seichilogapp/
│   ├── MainActivity.kt
│   ├── data/
│   │   ├── AppDatabase.kt
│   │   ├── SampleData.kt
│   │   ├── dao/
│   │   │   ├── BookmarkDao.kt
│   │   │   ├── SpotDao.kt
│   │   │   └── VisitRecordDao.kt
│   │   ├── entity/
│   │   │   ├── BookmarkEntity.kt
│   │   │   ├── SpotEntity.kt
│   │   │   └── VisitRecordEntity.kt
│   │   └── model/
│   │       └── VisitRecordWithSpot.kt
│   └── ui/
│       ├── adapter/
│       │   ├── SpotAdapter.kt
│       │   └── VisitRecordAdapter.kt
│       ├── common/
│       │   └── RegionBannerHelper.kt
│       ├── detail/
│       │   └── SpotDetailFragment.kt
│       ├── journal/
│       │   └── MyPilgrimageFragment.kt
│       ├── list/
│       │   └── SpotListFragment.kt
│       └── record/
│           └── RecordApplyFragment.kt
└── res/
    ├── drawable/   # 아이콘 5종, 지역 배너 3종, 뱃지 배경 1종
    ├── layout/     # activity_main, fragment 4종, item 2종
    ├── menu/       # bottom_nav_menu.xml
    └── navigation/ # nav_graph.xml
```

---

## 설치 및 실행 방법

1. 저장소 클론 또는 소스코드 압축 해제
   ```bash
   git clone [https://github.com/krjec051219-tech/SeichiLogApp.git](https://github.com/krjec051219-tech/SeichiLogApp.git)
   ```
2. Android Studio에서 `SeichiLogApp` 루트 폴더를 엽니다.
3. Gradle Sync가 완료될 때까지 대기합니다. (필요 시 `Tools > SDK Manager`에서 API 37 플랫폼 설치)
4. 에뮬레이터(`minSdk 26` 이상) 또는 실기기를 선택한 뒤 **Run(`▶`)** 버튼을 눌러 실행합니다.

---

## 트러블슈팅 및 기획 대비 변경 사항

- **AAR 메타데이터 호환성 오류 해결 (`:app:checkDebugAarMetadata`)**: 초기 `compileSdk 36` 설정과 기본 라이브러리 요구 버전 충돌을 해결하기 위해 `minSdk`/`targetSdk`는 유지하고 `compileSdk`만 `37`로 상향했습니다.
- **하단 탭 전환 오류 해결**: 방문 기록 저장 후 `내 순례 수첩`으로 이동했을 때 `성지 탐색` 탭으로 복귀하지 않던 현상을 수정하기 위해 `setupWithNavController` 대신 `MainActivity`에서 `setOnItemSelectedListener`와 `popBackStack`으로 탭 이동을 직접 제어하도록 변경했습니다.
- **기획 대비 변경 / 미구현 사항**:
    - 저작권 및 용량 문제를 고려해 실제 현장 사진 대신 XML 그라데이션 기반 지역별 배너(`bg_banner_tokyo`, `bg_banner_kansai`, `bg_banner_etc`)를 적용했습니다.
    - `bookmarks.priority`(방문 우선순위) 컬럼은 DB에 구현되어 있으며, 현재 기본값(`1`)으로 저장되고 별도 선택 UI는 추후 확장 항목으로 남겨 두었습니다.