package com.todayeat.dto;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

// @Data — getter, setter, toString 등을 Lombok이 자동으로 생성
@Data
public class PostDTO {

	// ── POST 테이블 컬럼 ────────────────────────────────────────────
	// application.properties의 map-underscore-to-camel-case=true 설정 덕분에
	// MyBatis가 POST_ID → postId, POST_TITLE → postTitle 로 자동 변환함

	private int postId; // POST_ID
	private int memberId; // MEMBER_ID (작성자 번호)
	private Integer placeId; // PLACE_ID (장소 번호, Kakao map 연동 전까지는 null)
	private String postTitle; // POST_TITLE
	private String postContent; // POST_CONTENT
	private String postImg; // POST_IMG (파일 업로드 구현 전까지는 null)
	// 추가 — 폼에서 업로드한 실제 파일을 받는 그릇
	// name="imgFile" 과 이름이 일치해야 Spring 이 자동으로 값을 넣어줌
	// 파일 업로드 기능 구현 수업에서 이 값을 처리할 예정
	private MultipartFile imgFile;
	private int postRating; // POST_RATING (별점 1~5)
	private String postCreatedAt; // POST_CREATED_AT
	private String postUpdatedAt; // POST_UPDATED_AT

	// ── JOIN으로 가져오는 필드 (DB 컬럼 아님) ─────────────────────
	// SELECT 시 MEMBER 테이블과 JOIN해서 작성자 이름을 함께 가져옴
	// 목록/상세 화면에서 "작성자: 홍길동"처럼 표시하기 위해 사용
	private String memberName; // MEMBER.MEMBER_NAME

	// ── 집계 필드 (DB 컬럼 아님) ─────────────────────────────────
	// findAll() 쿼리에서 서브쿼리로 계산해서 가져옴
	// map-underscore-to-camel-case 설정으로 LIKE_COUNT → likeCount 자동 변환
	private int likeCount;    // 이 게시글의 좋아요 수
	private int commentCount; // 이 게시글의 댓글 수

	// ── 게시글 작성 폼에서 받는 장소 정보 ───────────────────────
	// write.html 의 hidden 필드 이름과 일치해야 Spring이 자동으로 값을 넣어줌
	// Kakao Map API 연동 후 JavaScript가 이 값들을 채워줌
	// 지금은 비어 있어도 오류 없음 (PLACE_ID가 nullable이므로)
	private String kakaoPlaceId; // 카카오맵 장소 고유 ID
	private String placeName; // 장소명
	private String placeAddress; // 주소
	private String placeLat; // 위도
	private String placeLng; // 경도
}