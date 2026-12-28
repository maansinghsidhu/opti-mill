# OptiMill — 정밀 PD 및 안경테 자 (한국어)

**OptiMill** (`com.northfield.optimill`)은 **Northfield Software LTD**가 안경 주문 시 임상적 정확성을 제공하기 위해 개발한 안드로이드용 오프라인 우선 광학 동공간 거리(PD), 누진 다중초점 초점 높이 및 ANSI 프레임 피팅 측정 워크벤치입니다.

## 핵심 기능
- **카드 너비 원근 잠금:** ISO/IEC 7810 ID-1 카드(`85.60 mm`), 레퍼런스 동전(`24.26 mm`) 또는 `50.00 mm` 자 스팬에 대해 원근 기울기 보정이 포함된 평면 밀리미터 스케일링.
- **6배율 서브밀리미터 동공 돋보기:** OD(우안), OS(좌안) 및 콧날 정렬을 위한 대화형 분할 Compose `Canvas` 십자선(`0.5 mm` 버니어 눈금, 햅틱 피드백 및 `0.1 mm` 정밀 D패드 미세조정 포함).
- **누진 초점 높이 및 ANSI 프레임 피팅 실험실:** 하단 림 초점 높이, 프레임 PD(`A + DBL`), 눈당 편심 및 임상 피팅 판정 측정.
- **계정 없는 오프라인 처리 및 사진 선택기 가져오기:** 모든 핵심 PD 및 프레임 피팅 계산은 로그인, 광고, 유료 장벽 없이 로컬에서 실행됩니다.
- **OptiMill Pro (Google Play Billing v8):** Gemini 2.5 Flash 멀티모달 처방전 및 테ンプル 각인 OCR, 무제한 가족 광학 프로필, 안경사 제출용 브랜드 PDF 내보내기, 맞춤형 읽기 거리 수렴 프리셋, 옵션 테넌트 격리 클라우드 Vault 동기화를 잠금 해제합니다.

## 아키텍처 및 빌드
- **언어 및 UI:** Kotlin, Jetpack Compose, Material 3 (`Precision Optometry Lab` 팔레트, 표 형식 숫자), Jetpack Glance 홈 화면 위젯.
- **영속성:** Room (`exportSchema = true`) + DataStore Preferences.
- **클라우드 및 AI (선택 사항 / Pro):** Firebase AI Logic (`gemini-2.5-flash`), Google Credential Manager + 멀티테넌트 Firebase Auth (`opti-mill-v4zb0`), 네임드 Cloud Firestore (`opti-mill`).
- **SDK 타겟:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.
