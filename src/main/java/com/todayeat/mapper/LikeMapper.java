package com.todayeat.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

// @Mapper — MyBatis가 이 인터페이스를 보고 자동으로 구현체를 만들어줌
@Mapper
public interface LikeMapper {

	// 좋아요 추가 — POST_LIKE 테이블에 행 삽입
	// @Param: 파라미터가 2개 이상일 때 MyBatis가 이름으로 구분할 수 있도록 명시
	void insert(@Param("postId") int postId, @Param("memberId") int memberId);

	// 좋아요 취소 — POST_LIKE 테이블에서 해당 행 삭제
	void delete(@Param("postId") int postId, @Param("memberId") int memberId);

	// 현재 사용자가 이 게시글에 좋아요를 눌렀는지 확인
	// COUNT(*) 결과 반환 — 1: 이미 눌렀음, 0: 아직 안 눌렀음
	int isLiked(@Param("postId") int postId, @Param("memberId") int memberId);

	// 특정 게시글의 전체 좋아요 수 (COUNT)
	// 파라미터가 1개이므로 @Param 생략 가능
	int countByPostId(int postId);

	// ─── 28강(재작성) 추가: 연쇄 삭제용 ───

	// 특정 게시글의 좋아요 전부 삭제 (그 글이 사라질 때 함께)
	void deleteByPost(int postId);

	// 특정 회원이 누른 좋아요 전부 삭제 (그 회원이 사라질 때 함께)
	void deleteByMember(int memberId);
}