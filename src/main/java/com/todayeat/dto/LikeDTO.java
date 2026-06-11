package com.todayeat.dto;

import lombok.Data;

// 좋아요 토글 후 서버가 반환하는 응답 데이터
// 이 객체가 JSON으로 자동 변환되어 JavaScript에 전달됨
// → { "liked": true, "likeCount": 15 }
@Data
public class LikeDTO {

    // 토글 처리 후 현재 사용자의 좋아요 상태
    // true: 좋아요를 누른 상태, false: 좋아요를 취소한 상태
    private boolean liked;

    // 토글 처리 후 이 게시글의 전체 좋아요 수
    private int likeCount;
}