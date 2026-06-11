package com.todayeat.controller;

import com.todayeat.dto.CommentDTO;
import com.todayeat.dto.MemberDTO;
import com.todayeat.service.CommentService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// @RestController — @Controller + @ResponseBody 합친 것
// 이 클래스의 모든 메서드는 HTML이 아닌 JSON 데이터를 반환함
@RestController
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    // ─── GET /comment/{postId} — 댓글 목록 조회 ──────────────────
    // 페이지 로드 시 JavaScript가 자동으로 호출
    // 반환: List<CommentDTO> → JSON 배열 [ {...}, {...} ]
    @GetMapping("/comment/{postId}")
    public List<CommentDTO> findByPostId(@PathVariable("postId") int postId,
                                         HttpSession session) {

        // [1단계] 댓글 목록 조회
        List<CommentDTO> comments = commentService.findByPostId(postId);

        // [2단계] 현재 로그인한 사용자의 memberId 확인
        // 비로그인이면 0 (어떤 댓글의 memberId도 0이 아니므로 myComment=false)
        int loginMemberId = 0;
        if (session.getAttribute("loginMember") != null) {
            MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
            loginMemberId = loginMember.getMemberId();
        }

        // [3단계] 각 댓글에 myComment 필드 설정
        // 로그인한 사람의 memberId와 댓글 작성자의 memberId가 같으면 본인 댓글
        final int finalLoginMemberId = loginMemberId; // 람다 안에서 사용하려면 final 필요
        comments.forEach(comment ->
            comment.setMyComment(comment.getMemberId() == finalLoginMemberId)
        );

        return comments;
    }

    // ─── POST /comment/write — 댓글 등록 ─────────────────────────
    // fetch가 JSON body로 { postId, commentContent } 를 전송
    // @RequestBody — fetch가 보낸 JSON을 CommentDTO 객체로 자동 변환
    @PostMapping("/comment/write")
    public ResponseEntity<CommentDTO> write(@RequestBody CommentDTO commentDTO,
                                             HttpSession session) {
        // [1단계] 로그인 확인
        if (session.getAttribute("loginMember") == null) {
            // HTTP 401: 인증이 필요하다는 표준 상태 코드
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // [2단계] 세션에서 회원 정보 가져와서 DTO에 설정
        // fetch가 보낸 JSON에는 memberId, memberName이 없으므로 서버에서 직접 채워줌
        MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
        commentDTO.setMemberId(loginMember.getMemberId());

        // [3단계] DB에 댓글 저장 (useGeneratedKeys로 commentId 자동 채워짐)
        CommentDTO saved = commentService.write(commentDTO);

        // [4단계] JavaScript에 반환할 DTO에 작성자 이름과 본인 여부 추가
        saved.setMemberName(loginMember.getMemberName());
        saved.setMyComment(true); // 방금 내가 쓴 댓글이므로 항상 true

        return ResponseEntity.ok(saved);
    }

    // ─── POST /comment/delete/{commentId} — 댓글 삭제 ───────────
    // memberId를 서버에서 직접 가져와 삭제 조건에 포함 → 본인 댓글만 삭제 가능
    // 반환: { "success": true } JSON
    // Map.of() — 키-값 쌍 한 개짜리 Map을 간단히 만드는 Java 표준 메서드
    @PostMapping("/comment/delete/{commentId}")
    public ResponseEntity<Map<String, Boolean>> delete(
            @PathVariable("commentId") int commentId,
            HttpSession session) {

        // [1단계] 로그인 확인
        if (session.getAttribute("loginMember") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // [2단계] 댓글 삭제 — memberId를 함께 전달해서 본인 댓글만 삭제되도록 함
        MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
        commentService.delete(commentId, loginMember.getMemberId());

        // [3단계] 성공 응답 반환
        return ResponseEntity.ok(Map.of("success", true));
    }
}
