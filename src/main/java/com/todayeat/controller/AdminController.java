package com.todayeat.controller;

import com.todayeat.dto.CommentDTO;
import com.todayeat.dto.MemberDTO;
import com.todayeat.dto.PageInfo;
import com.todayeat.dto.PostDTO;
import com.todayeat.service.AdminService;
import com.todayeat.service.CommentService;
import com.todayeat.service.MemberService;
import com.todayeat.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

// 권한 체크는 AdminInterceptor 가 담당하므로
// 이 Controller 에 도달하는 요청은 이미 ADMIN 임이 확인된 상태
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final MemberService  memberService;
    private final PostService    postService;
    private final CommentService commentService;
    private final AdminService   adminService;   // 삭제 전담(연쇄/트랜잭션)


    // GET /admin?keyword=xxx&page=1
    // 관리자 메인 화면 — 통계 + 회원/탈퇴신청/게시글/댓글 목록
    @GetMapping("")
    public String index(@RequestParam(name = "keyword", defaultValue = "") String keyword,
                        @RequestParam(name = "page",    defaultValue = "1") int    page,
                        Model model) {

        // ① 통계 카드 4개
        model.addAttribute("totalMember",   memberService.countActiveMembers());
        model.addAttribute("withdrawCount", memberService.countWithdrawMembers());
        model.addAttribute("totalPost",     postService.countAllPosts());
        model.addAttribute("totalComment",  commentService.countAllComments());

        // ② 회원 목록 — 정상 회원, 검색 + 페이지네이션 (23강 PageInfo 재사용)
        int pageSize   = 10;
        int totalCount = memberService.countMembersForAdmin(keyword);
        PageInfo        pageInfo   = new PageInfo(page, totalCount, pageSize);
        List<MemberDTO> memberList = memberService.findMembersForAdmin(
                keyword, pageInfo.getOffset(), pageSize);
        model.addAttribute("memberList", memberList);
        model.addAttribute("pageInfo",   pageInfo);
        model.addAttribute("keyword",    keyword);

        // ③ 탈퇴 신청 회원 목록
        model.addAttribute("withdrawList", memberService.findWithdrawMembers());

        // ④ 게시글 목록 — 최근 10개
        List<PostDTO> postList = postService.findRecentPostsForAdmin();
        model.addAttribute("postList", postList);

        // ⑤ 댓글 목록 — 최근 10개
        List<CommentDTO> commentList = commentService.findRecentCommentsForAdmin();
        model.addAttribute("commentList", commentList);

        return "admin/index"; // templates/admin/index.html
    }


    // POST /admin/member/delete/{memberId}
    // 회원 강제탈퇴 / 탈퇴신청 승인 — 둘 다 "완전 삭제"이므로 같은 메서드 재사용
    @PostMapping("/member/delete/{memberId}")
    public String deleteMember(@PathVariable(name = "memberId") int memberId) {
        // AdminService 에서 연쇄 하드 삭제 (@Transactional)
        adminService.deleteMember(memberId);
        return "redirect:/admin";
    }


    // POST /admin/post/delete/{postId}
    // 게시글 강제삭제 — 댓글·좋아요까지 연쇄 삭제
    @PostMapping("/post/delete/{postId}")
    public String deletePost(@PathVariable(name = "postId") int postId) {
        adminService.deletePost(postId);
        return "redirect:/admin";
    }


    // POST /admin/comment/delete/{commentId}
    // 댓글 강제삭제 — 관리자 전용(본인 확인 없음)
    @PostMapping("/comment/delete/{commentId}")
    public String deleteComment(@PathVariable(name = "commentId") int commentId) {
        adminService.deleteComment(commentId);
        return "redirect:/admin";
    }
}
