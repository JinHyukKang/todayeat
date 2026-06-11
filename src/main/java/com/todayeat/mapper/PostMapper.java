package com.todayeat.mapper;

import com.todayeat.dto.PostDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

// @Mapper — MyBatis가 이 인터페이스를 보고 자동으로 구현체를 만들어줌
@Mapper
public interface PostMapper {

	// 게시글 저장 (INSERT)
	void write(PostDTO postDTO);

	// 검색 + 페이징 게시글 목록 조회 (SELECT + JOIN)
	// @Param — 파라미터가 여러 개이므로 XML에서 이름으로 구별하기 위해 붙임
	// keyword: 검색어 (없으면 빈 문자열 "")
	// offset:  건너뛸 게시글 수 (OFFSET 값)
	// size:    가져올 게시글 수 (LIMIT 값)
	List<PostDTO> findAll(@Param("keyword") String keyword,
	                      @Param("offset")  int    offset,
	                      @Param("size")    int    size);

	// 검색 결과 전체 개수 조회 — 총 페이지 수 계산(PageInfo 생성)에 사용
	int countAll(@Param("keyword") String keyword);

	// /map 전체 지도용 — 모든 게시글의 좌표·제목·별점을 한꺼번에 조회
	// 페이지네이션 없이 전체 반환 (지도에 핀을 모두 찍기 위해)
	List<PostDTO> findAllForMap();

	// 특정 회원이 작성한 게시글 목록 조회 — 마이페이지에서 사용
	// 최신순 정렬, 좋아요·댓글 수 포함
	List<PostDTO> findByMemberId(int memberId);

	// 특정 게시글 한 건 조회 — postId에 해당하는 게시글과 작성자 이름을 함께 반환
    // 조회 결과가 없으면 null 반환 (존재하지 않는 번호로 접근 시)
    PostDTO findById(int postId);

    // 게시글 수정 — 제목, 내용, 별점을 새 값으로 UPDATE
    // POST_UPDATED_AT 은 XML에서 NOW() 로 자동 기록
    void update(PostDTO postDTO);

    // 게시글 삭제 — postId로 해당 행 DELETE
    void delete(int postId);

    // 관리자 통계 — 전체 게시글 수
    int countAllPosts();

    // 관리자용 최근 게시글 목록 (최근 10개)
    List<PostDTO> findRecentPostsForAdmin();

    // ─── 28강(재작성) 추가 ───
    // 특정 회원이 쓴 게시글들의 번호(ID) 목록 — 연쇄 삭제 때 하나씩 처리하려고
    List<Integer> findIdsByMember(int memberId);
}

