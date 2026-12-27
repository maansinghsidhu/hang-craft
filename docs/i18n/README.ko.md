# HangCraft (`com.northfield.hangcraft`)

HangCraft는 Android용 오프라인 우선 전문 갤러리 월 레이아웃 스튜디오이자 정밀 못 좌표 계산기로, 제로 마케팅 유기적 다운로드를 위해 설계되었습니다.

## 아키텍처 및 기능

- **공간 팬/줌 캔버스 스튜디오**: Jetpack Compose 그래픽 및 멀티터치 제스처 감지기로 제작되어 사용자가 사용자 정의 가능한 벽 치수 위에서 픽셀 단위의 정밀함으로 액자 예술품을 배열할 수 있습니다.
- **뮤지엄 57인치 아이레벨 중심선 규칙**: 전문 갤러리 표준(바닥에서 프레임 중심선까지 57인치 / 145cm)을 기반으로 최적의 걸이 높이를 자동으로 계산합니다.
- **하드웨어 못 좌표 엔진**: 톱니형 행거, 와이어 행거, D-링 브래킷, 듀얼 포인트 클리트에 대한 정밀 오프셋 수학 모델입니다. 벽 상단 왼쪽 또는 바닥 기준에 대한 정확한 못 X/Y 좌표를 즉시 출력합니다.
- **카메라 벽 보정**: CameraX 및 기준 측정 개체(신용카드, 줄자 또는 AR 마커)를 사용하여 정확한 벽 스케일 비율을 보정합니다.
- **Gemini 2.5 Flash 월 큐레이터 Pro**: 온디바이스 / 클라우드 AI 레이아웃 제안 및 액자 색상 팔레트 조화 추천.
- **1:1 드릴링 PDF 설계도 내보내기**: 벽에 직접 테이프나 핀으로 고정할 수 있는 인쇄 가능한 전체 크기 드릴링 템플릿을 생성합니다.
- **Play Billing v8 Pro 티어 및 선택적 Firebase 클라우드 동기화**: Room을 통한 로컬 오프라인 저장소와 Firebase Firestore(`maani-apps`)를 통한 선택적 보안 테넌트 동기화를 모두 지원합니다.

## 듀얼 플레이버
- `foss`: 100% 오픈 소스, 분석 도구 없음, 트래커 없음, 독점 SDK 없음.
- `play`: Google Credential Manager OAuth, Firebase Auth, Play Billing 지원이 포함됩니다.

## 개인정보 처리방침
[개인정보 처리방침](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft)

## 라이선스
Apache License 2.0 - Copyright 2026 Northfield Software LTD
