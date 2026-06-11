package com.todayeat.service;

import com.todayeat.dto.CommentDTO;
import com.todayeat.mapper.CommentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentMapper commentMapper;

    // 댓글 등록
    // write() 호출 후 MyBatis가 자동 생성된 commentId를 commentDTO에 채워줌 (useGeneratedKeys)
    // 채워진 commentDTO를 그대로 반환 → Controller에서 JSON으로 변환해서 JavaScript에 전달
    public CommentDTO write(CommentDTO commentDTO) {
        commentMapper.write(commentDTO);
        return commentDTO;
    }

    // 특정 게시글의 댓글 목록 조회
    // 반환된 List를 Controller에서 myComment 설정 후 JSON으로 반환
    public List<CommentDTO> findByPostId(int postId) {
        return commentMapper.findByPostId(postId);
    }

    // 댓글 삭제 — memberId를 함께 전달해 본인 댓글만 삭제되도록 함
    public void delete(int commentId, int memberId) {
        commentMapper.delete(commentId, memberId);
    }

    // 관리자 통계 — 전체 댓글 수
    public int countAllComments() {
        return commentMapper.countAllComments();
    }

    // 관리자용 최근 댓글 목록 (작성자 이름 + 게시글 제목 포함)
    public List<CommentDTO> findRecentCommentsForAdmin() {
        return commentMapper.findRecentCommentsForAdmin();
    }
}
