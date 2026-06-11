package com.todayeat.service;

import com.todayeat.mapper.CommentMapper;
import com.todayeat.mapper.LikeMapper;
import com.todayeat.mapper.MemberMapper;
import com.todayeat.mapper.PostMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// 관리자 전용 "삭제" 로직 모음
// 여러 테이블을 건드리므로 트랜잭션 단위로 묶기 위해 별도 서비스로 분리
@Service
@RequiredArgsConstructor
public class AdminService {

    private final MemberMapper  memberMapper;
    private final PostMapper    postMapper;
    private final CommentMapper commentMapper;
    private final LikeMapper    likeMapper;

    // ─────────────────────────────────────────────────────────
    // 게시글 완전 삭제 (관리자 강제삭제)
    //   게시글에는 댓글·좋아요가 외래키(FK)로 붙어 있으므로 자식부터 삭제
    //   @Transactional — 셋 중 하나라도 실패하면 전부 취소(rollback)
    // ─────────────────────────────────────────────────────────
    @Transactional
    public void deletePost(int postId) {
        commentMapper.deleteByPost(postId); // ① 이 글의 댓글 전부
        likeMapper.deleteByPost(postId);    // ② 이 글의 좋아요 전부
        postMapper.delete(postId);          // ③ 게시글 본문
    }

    // ─────────────────────────────────────────────────────────
    // 댓글 강제삭제 (관리자) — 댓글은 자식이 없으므로 한 줄
    // ─────────────────────────────────────────────────────────
    public void deleteComment(int commentId) {
        commentMapper.deleteByAdmin(commentId);
    }

    // ─────────────────────────────────────────────────────────
    // 회원 완전 삭제 (강제탈퇴 / 탈퇴신청 승인 공통)
    //   가장 복잡한 연쇄 삭제 — 잎 → 가지 → 뿌리 순서
    //   @Transactional 로 중간 실패 시 전부 롤백
    // ─────────────────────────────────────────────────────────
    @Transactional
    public void deleteMember(int memberId) {

        // ① 이 회원이 쓴 게시글 번호 목록
        List<Integer> postIds = postMapper.findIdsByMember(memberId);

        // ② 각 게시글의 댓글·좋아요(남이 단 것 포함)부터 지우고 게시글 삭제
        for (int postId : postIds) {
            commentMapper.deleteByPost(postId);
            likeMapper.deleteByPost(postId);
            postMapper.delete(postId);
        }

        // ③ 이 회원이 "다른 글"에 단 댓글 삭제
        commentMapper.deleteByMember(memberId);

        // ④ 이 회원이 누른 좋아요 삭제
        likeMapper.deleteByMember(memberId);

        // ⑤ 소셜 로그인 연결 삭제
        memberMapper.deleteSocialByMember(memberId);

        // ⑥ 마지막으로 회원 본인 삭제 (자식이 다 사라진 뒤라야 성공)
        memberMapper.deleteById(memberId);
    }
}
