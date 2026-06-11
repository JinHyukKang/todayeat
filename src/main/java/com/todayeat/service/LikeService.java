package com.todayeat.service;

import com.todayeat.dto.LikeDTO;
import com.todayeat.mapper.LikeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LikeService {

	private final LikeMapper likeMapper;

	// 좋아요 토글 처리
	// 이미 좋아요가 있으면 취소(DELETE), 없으면 추가(INSERT)
	// 처리 후 최신 좋아요 수와 현재 상태를 LikeDTO에 담아 반환
	public LikeDTO toggle(int postId, int memberId) {

		// [1단계] 현재 좋아요 여부 확인
		// isLiked()가 1을 반환하면 true (이미 눌렀음), 0이면 false (안 눌렀음)
		boolean isLiked = likeMapper.isLiked(postId, memberId) > 0;

		// [2단계] 토글 처리
		if (isLiked) {
			likeMapper.delete(postId, memberId); // 이미 눌렀으면 → 취소
		} else {
			likeMapper.insert(postId, memberId); // 안 눌렀으면 → 추가
		}

		// [3단계] 최신 좋아요 수 조회
		int likeCount = likeMapper.countByPostId(postId);

		// [4단계] 결과 DTO 구성 후 반환
		LikeDTO result = new LikeDTO();
		result.setLiked(!isLiked); // 토글 후 상태: 기존과 반대
		result.setLikeCount(likeCount); // 최신 좋아요 수
		return result;
	}

	// 특정 게시글의 전체 좋아요 수 조회
	// 상세 페이지 첫 진입 시 초기값을 화면에 표시하기 위해 사용
	public int countByPostId(int postId) {
		return likeMapper.countByPostId(postId);
	}

	// 특정 사용자가 이 게시글에 좋아요를 눌렀는지 확인
	// 상세 페이지 첫 진입 시 버튼 초기 상태(눌린 색 / 안 눌린 색)를 설정하기 위해 사용
	public boolean isLiked(int postId, int memberId) {
		return likeMapper.isLiked(postId, memberId) > 0;
	}
}