# 개인정보 처리방침 — HangCraft (`com.northfield.hangcraft`)

**시행일:** 2026년 12월 27일  
**개발자:** Northfield Software LTD (Maani Singh)  
**등록 주소:** 89 Queens Head Road, Birmingham, UK  
**문의 이메일:** maanindersinghsidhu@gmail.com  
**온라인 정책 URL:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft)

## 1. 오프라인 우선 및 제로 추적 약속
HangCraft는 핵심 갤러리 월 측정, 57인치 아이레벨 중심선 정렬, 톱니/와이어/D-링 못 좌표 계산, 설계도 공유를 **광고 SDK 없이**, **타사 행동 분석 없이** **100% 오프라인**에서 실행할 수 있도록 제작되었습니다.

## 2. 기기 권한 및 사진 선택기
- **카메라 (`android.permission.CAMERA`):** 광학 스케일 보정을 위해 선택적 라이브 CameraX 벽 배경을 활성화한 경우에만 독점적으로 사용됩니다. 카메라 프레임은 휘발성 기기 메모리에만 엄격하게 유지되며 기록되거나 업로드되지 않습니다.
- **Android 사진 선택기 및 공유 대상:** HangCraft에서 선택하거나 공유한 아트워크 사진은 범위 지정된 Android 콘텐츠 URI를 통해 액세스되며 기기에 로컬로 유지됩니다.

## 3. 선택적 Pro 클라우드 기능
- **Google Play 결제:** 구독 및 평생 이용권 잠금 해제는 Google Play에서 직접 처리합니다. HangCraft는 결제 카드 세부 정보를 수집하거나 저장하지 않습니다.
- **선택적 Google 로그인 및 클라우드 Firestore 동기화:** 스튜디오 설정 및 동기화 내에서 명시적으로 로그인한 경우에만 저장된 벽 레이아웃 프로젝트가 전송 중 암호화되어 개인 테넌트가 격리된 Firestore 워크스페이스(`fleet-02-maani` / 데이터베이스 `hang-craft`)에 저장되므로 자신의 기기 간에 백업하고 복원할 수 있습니다.
- **선택적 Gemini 2.5 Flash 월 큐레이터 (Pro):** "벽 평가" 또는 "방 사진 분석"을 명시적으로 탭한 경우에만 선택한 벽 치수와 선택적 방 사진이 레이아웃 및 매트 추천을 반환할 목적으로만 Firebase AI Logic을 통해 Google Gemini로 전송됩니다.

## 4. 데이터 보관 및 삭제
모든 로컬 벽 프로젝트는 기기의 개인 Room 데이터베이스에 상주하며 언제든지 삭제하거나 JSON으로 내보낼 수 있습니다. 선택적으로 클라우드에 동기화된 벽 레코드의 삭제를 요청하려면 `maanindersinghsidhu@gmail.com`으로 이메일을 보내주세요.
