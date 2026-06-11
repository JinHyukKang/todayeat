package com.todayeat.dto;

import lombok.Data;

// @Data — getter, setter, toString 등을 Lombok이 자동으로 생성
@Data
public class CommentDTO {

    // ── COMMENT 테이블 컬럼 ───────────────────────────────────
    // application.properties의 map-underscore-to-camel-case=true 덕분에
    // MyBatis가 COMMENT_ID → commentId, COMMENT_CONTENT → commentContent 로 자동 변환
    private int commentId;            // COMMENT_ID (댓글 번호)
    private int postId;               // POST_ID (어느 게시글의 댓글인지)
    private int memberId;             // MEMBER_ID (작성자 번호)
    private String commentContent;    // COMMENT_CONTENT (댓글 내용)
    private String commentCreatedAt;  // COMMENT_CREATED_AT (작성일시)

    // ── JOIN으로 가져오는 필드 (DB 컬럼 아님) ────────────────
    // MEMBER 테이블과 JOIN해서 작성자 이름을 함께 가져옴
    private String memberName;        // MEMBER.MEMBER_NAME

    // POST 테이블과 JOIN해서 가져오는 게시글 제목 (관리자 댓글 목록용)
    // 일반 댓글 조회(findByPostId)에서는 채워지지 않고 null 로 남아도 문제없음
    private String postTitle;         // POST.POST_TITLE

    // ── 서버에서 계산해서 설정하는 필드 (DB 컬럼 아님) ───────
    // 현재 로그인한 사용자의 댓글인지 여부
    // true: 본인 댓글 → 삭제 버튼 표시
    // false: 타인 댓글 → 삭제 버튼 숨김
    // JSON으로 변환 시 "myComment": true 형태로 포함됨
    private boolean myComment;
}
