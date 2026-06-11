package com.todayeat.mapper;

import com.todayeat.dto.CommentDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

// @Mapper — MyBatis가 이 인터페이스를 보고 자동으로 구현체를 만들어줌
@Mapper
public interface CommentMapper {

    // 댓글 등록 — COMMENT 테이블에 행 삽입
    // useGeneratedKeys 설정을 XML에서 지정해서
    // INSERT 후 자동 생성된 COMMENT_ID가 commentDTO.commentId 에 자동으로 채워짐
    void write(CommentDTO commentDTO);

    // 특정 게시글의 댓글 목록 조회 — 작성자 이름(MEMBER_NAME) JOIN 포함
    // 반환 타입 List<CommentDTO> — 댓글이 여러 개이므로 목록 형태
    List<CommentDTO> findByPostId(int postId);

    // 댓글 삭제
    // memberId를 함께 받아서 DELETE 조건에 포함 — 본인 댓글만 삭제 가능
    // @Param: 파라미터가 2개이므로 이름 명시 필수
    void delete(@Param("commentId") int commentId, @Param("memberId") int memberId);

    // 관리자 통계 — 전체 댓글 수
    int countAllComments();

    // ─── 28강(재작성) 추가 ───

    // 특정 게시글의 댓글 전부 삭제 (그 글이 사라질 때 함께)
    void deleteByPost(int postId);

    // 특정 회원이 쓴 댓글 전부 삭제 (그 회원이 사라질 때 함께)
    void deleteByMember(int memberId);

    // 관리자 댓글 강제삭제 — 본인확인(MEMBER_ID) 없이 댓글 번호만으로 삭제
    void deleteByAdmin(int commentId);

    // 관리자용 최근 댓글 목록 (작성자 이름 + 게시글 제목 포함)
    List<CommentDTO> findRecentCommentsForAdmin();
}
