package com.todayeat.dto;

import lombok.Data;

// PLACE 테이블 한 행을 담는 그릇
// 카카오맵에서 받은 장소 정보를 DB에 저장할 때 사용
@Data
public class PlaceDTO {

    // ── PLACE 테이블 컬럼 ──────────────────────────────────────────
    private int    placeId;      // PLACE_ID     (PK, AUTO_INCREMENT)
    private String kakaoPlaceId; // KAKAO_PLACE_ID — 카카오맵 장소 고유 ID (중복 방지 기준)
    private String placeName;    // PLACE_NAME   — 장소명 (예: "홍대 파스타 맛집")
    private String placeAddress; // PLACE_ADDRESS — 주소 (도로명 주소 우선)
    private String placeLat;     // PLACE_LAT    — 위도 (예: "37.5662952")
    private String placeLng;     // PLACE_LNG    — 경도 (예: "126.9779451")
}
