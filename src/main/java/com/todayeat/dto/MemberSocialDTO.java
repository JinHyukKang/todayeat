package com.todayeat.dto;

import lombok.Data;

// MEMBER_SOCIAL 테이블 한 행(row)을 담는 그릇
// MEMBER_SOCIAL — 소셜 로그인 연동 정보를 저장하는 테이블
//   SOCIAL_ID   : 자동 증가 번호 (PK)
//   MEMBER_ID   : 우리 회원 번호 (MEMBER 테이블 참조)
//   SOCIAL_TYPE : 소셜 종류 — "KAKAO" 또는 "GOOGLE"
//   SOCIAL_KEY  : 카카오가 부여한 회원 고유 번호 (카카오 회원번호)
@Data
public class MemberSocialDTO {

    private int    socialId;    // SOCIAL_ID   — 자동 증가, 직접 입력하지 않음
    private int    memberId;    // MEMBER_ID   — 우리 DB의 회원 번호
    private String socialType;  // SOCIAL_TYPE — "KAKAO" / "GOOGLE"
    private String socialKey;   // SOCIAL_KEY  — 카카오가 발급한 회원 고유 번호
}
