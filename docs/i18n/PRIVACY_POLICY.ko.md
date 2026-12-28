# 개인정보 처리방침 — OptiMill (`com.northfield.optimill`)

**시행일:** 2026년 12월 28일  
**개발사:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**연락처:** maanindersinghsidhu@gmail.com  
**웹 참조:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#opti-mill

## 1. 로컬 우선 광학 처리
OptiMill은 동공간 거리(PD), 단안 OD/OS 대칭성, 누진 초점 높이 및 ANSI 프레임 피팅 비율을 기기 내에서 완전히 계산합니다. 계정 등록이 필요하지 않으며, OptiMill에는 광고 SDK나 타사 행동 분석 도구가 포함되어 있지 않습니다.

## 2. 카메라 및 사진 선택기 접근
- **Android 사진 선택기:** 캘리브레이션 리그 또는 처방전 스캐너에 로드하기 위해 선택한 단일 이미지에 대해서만 일회성 읽기 권한을 부여합니다.
- **카메라 (`android.permission.CAMERA`):** 캘리브레이션 또는 처방전 사진을 명시적으로 촬영하기로 선택한 경우에만 사용됩니다. 내보내기 또는 Pro 클라우드 동기화 작업을 명시적으로 호출하지 않는 한 사진은 휘발성 메모리 또는 로컬 앱 저장소에 유지됩니다.

## 3. 선택적 Pro 서비스
- **Google Play Billing:** 구독 및 평생 구매는 Google Play를 통해 안전하게 처리됩니다.
- **Gemini 2.5 Flash 처방전 OCR (Pro):** 처방전 또는 프레임 암 OCR을 실행하면, 제출된 처방전 텍스트 또는 선택한 사진만 Firebase AI Logic을 통해 전송되어 구조화된 광학 파라미터를 분석합니다.
- **선택적 클라우드 광학 Vault (Pro):** 실험실 설정에서 Google Credential Manager로 로그인하기로 선택한 경우, 광학 프로필은 Cloud Firestore의 테넌트 범위 사용자 레코드(`users/{uid}`)에 저장됩니다. 언제든지 로그아웃하거나 프로필을 삭제할 수 있습니다.

## 4. 데이터 내보내기 및 삭제
측정값을 일반 텍스트, CSV 또는 안경사용 PDF 시트로 내보내거나 Vault 탭 내에서 저장된 프로필을 직접 삭제할 수 있습니다. 데이터 삭제 또는 지원 문의는 maanindersinghsidhu@gmail.com으로 이메일을 보내주세요.
