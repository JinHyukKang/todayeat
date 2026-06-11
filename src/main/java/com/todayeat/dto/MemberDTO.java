package com.todayeat.dto;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

// @Data — Lombok이 getter, setter, toString, equals를 자동으로 만들어줌
// 직접 작성하면 수십 줄이 될 코드를 이 어노테이션 하나로 대체
@Data
public class MemberDTO {

	// DB MEMBER 테이블의 컬럼과 1:1로 매핑되는 필드들
	// MyBatis가 MEMBER_ID → memberId 로 자동 변환 (application.properties 설정)
	private int memberId; // MEMBER_ID
	private String memberLoginId; // MEMBER_LOGINID
	private String memberPwd; // MEMBER_PWD
	private String memberName; // MEMBER_NAME
	private String memberEmail; // MEMBER_EMAIL
	private String memberProfileImg; // MEMBER_PROFILE_IMG
	private String memberRole; // MEMBER_ROLE (DB 기본값: USER)
	private String memberStatus; // MEMBER_STATUS (DB 기본값: ACTIVE)
	private String memberCreatedAt; // MEMBER_CREATED_AT

	// ↓ DB 컬럼에는 없는 필드 — 비밀번호 확인용으로만 사용
	// 사용자가 비밀번호를 두 번 입력했을 때 두 번째 값을 받는 임시 보관함
	private String memberPwdCheck;

	// 현재 비밀번호 확인용 (DB 없음) — 비밀번호 변경 시 사용
	// mypage.html 의 <input name="currentPwd"> 와 이름이 일치해야
	// Spring 이 자동으로 이 필드에 값을 넣어줌
	private String currentPwd;

	// 폼에서 업로드한 프로필 사진 파일을 받는 그릇
	// mypage.html 의 <input type="file" name="memberProfileImgFile"> 과 이름 일치 필요
	//
	// memberProfileImg     — DB 저장용 (String, 파일명)
	// memberProfileImgFile — 폼 수신용 (MultipartFile, 실제 파일)
	// 둘을 분리하는 이유: DB 컬럼과 폼 입력 타입이 다르기 때문
	private MultipartFile memberProfileImgFile;
}