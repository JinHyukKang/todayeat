package com.todayeat.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.todayeat.dto.MemberDTO;
import com.todayeat.dto.PostDTO;
import com.todayeat.service.GoogleService;
import com.todayeat.service.KakaoService;
import com.todayeat.service.MemberService;
import com.todayeat.service.PostService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

// @RequestMapping("/member") — 이 클래스 안의 모든 URL 앞에 /member 가 자동으로 붙음
// 예: @GetMapping("/join-form") → 실제 URL은 /member/join-form
@Controller
@RequestMapping("/member")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;
    private final PostService   postService;
    private final KakaoService  kakaoService;
    private final GoogleService googleService;

    // application.properties 의 todayeat.upload.path 값을 가져옴
    @Value("${todayeat.upload.path}")
    private String uploadPath;

    // GET /member/join-form → 회원가입 화면 출력
    @GetMapping("/join-form")
    public String joinForm() {
        return "member/join-form"; // templates/member/join-form.html
    }

    // POST /member/join → 회원가입 처리
    // MemberDTO memberDTO — 폼에서 입력한 데이터가 자동으로 DTO에 담겨 들어옴
    // Model model — Controller에서 HTML로 데이터를 전달하는 운반 도구
    @PostMapping("/join")
    public String join(MemberDTO memberDTO, Model model) {

        // [1단계] 비밀번호 일치 확인
        // memberPwd(첫 번째 입력) vs memberPwdCheck(두 번째 입력)
        if (!memberDTO.getMemberPwd().equals(memberDTO.getMemberPwdCheck())) {
            // 불일치 → 오류 메시지를 화면에 전달하고 회원가입 폼으로 되돌아감
            model.addAttribute("errorMsg", "비밀번호가 일치하지 않습니다.");
            return "member/join-form";
        }

        // [2단계] 회원가입 처리 (아이디 중복 확인 포함)
        boolean result = memberService.join(memberDTO);

        // [3단계] 결과에 따라 분기
        if (!result) {
            // 아이디 중복 → 오류 메시지를 화면에 전달하고 폼으로 되돌아감
            model.addAttribute("errorMsg", "이미 사용 중인 아이디입니다.");
            return "member/join-form";
        }

        // [4단계] 가입 성공 → 로그인 화면으로 이동
        // redirect: — 다른 URL로 페이지를 이동 (새로고침해도 중복 가입 방지)
        return "redirect:/member/login-form";
    }

    // GET /member/login-form → 로그인 화면 출력
    @GetMapping("/login-form")
    public String loginForm() {
        return "member/login-form"; // templates/member/login-form.html
    }

    // POST /member/login → 로그인 처리
    // HttpSession session — 세션을 사용하기 위한 객체 (Spring이 자동으로 넣어줌)
    @PostMapping("/login")
    public String login(MemberDTO memberDTO, Model model, HttpSession session) {

        // [1단계] 로그인 처리 (아이디·비밀번호 확인)
        MemberDTO loginMember = memberService.login(memberDTO);
        System.out.println(loginMember);

        // [2단계] 로그인 실패 → 오류 메시지와 함께 로그인 폼으로 되돌아감
        if (loginMember == null) {
            model.addAttribute("errorMsg", "아이디 또는 비밀번호가 틀렸습니다.");
            return "member/login-form";
        }

        // [3단계] 로그인 성공 → 세션에 회원 정보 저장
        // "loginMember" 라는 이름으로 저장 → HTML에서 session.loginMember 로 꺼냄
        session.setAttribute("loginMember", loginMember);
        System.out.println(session.getAttribute("loginMember"));

        // [4단계] 메인 화면으로 이동
        return "redirect:/";
    }

    // GET /member/logout → 로그아웃 처리
    @GetMapping("/logout")
    public String logout(HttpSession session) {

        // 세션 전체 삭제 — 저장된 모든 로그인 정보가 사라짐
        session.invalidate();

        // 메인 화면으로 이동
        return "redirect:/";
    }

    // GET /member/mypage → 마이페이지 출력
    // HttpSession session — 로그인 여부 확인용
    // Model model — DB에서 조회한 최신 회원 정보를 HTML로 전달
    @GetMapping("/mypage")
    public String mypage(HttpSession session, Model model) {

        // [1단계] 로그인 여부 확인 — 세션에 loginMember가 없으면 로그인 화면으로 이동
        MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
        if (loginMember == null) {
            return "redirect:/member/login-form";
        }

        // [2단계] DB에서 최신 회원 정보 조회
        MemberDTO member = memberService.findById(loginMember.getMemberId());
        model.addAttribute("member", member);

        // [3단계] 내가 쓴 후기 목록 조회
        List<PostDTO> postList = postService.findByMemberId(loginMember.getMemberId());
        model.addAttribute("postList", postList);

        return "member/mypage"; // templates/member/mypage.html
    }

    // POST /member/update → 회원 정보 수정 처리
    // RedirectAttributes redirectAttrs — redirect 후에도 메시지를 한 번 전달할 수 있는 도구
    // (일반 Model은 redirect 시 데이터가 사라지지만, RedirectAttributes는 한 번 유지됨)
    // throws IOException — 파일 저장 중 문제가 생기면 예외를 던짐 (Spring이 에러 페이지로 처리)
    @PostMapping("/update")
    public String update(MemberDTO memberDTO, HttpSession session, RedirectAttributes redirectAttrs) throws IOException {

        // [1단계] 로그인 여부 확인
        MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
        if (loginMember == null) {
            return "redirect:/member/login-form";
        }

        // [2단계] 위변조 방지 — 폼의 hidden 값 대신 세션의 memberId를 직접 주입
        // 폼 데이터는 사용자가 조작할 수 있으므로 신뢰하지 않음
        memberDTO.setMemberId(loginMember.getMemberId());

        // [3단계] 이름 수정 — DB에 UPDATE 실행
        memberService.updateInfo(memberDTO);

        // [4단계] 프로필 사진이 선택된 경우에만 저장 처리
        if (memberDTO.getMemberProfileImgFile() != null
                && !memberDTO.getMemberProfileImgFile().isEmpty()) {

            // PostController 의 saveFile() 과 동일한 로직으로 파일 저장
            String savedFileName = saveFile(memberDTO.getMemberProfileImgFile());

            // memberDTO 에 새 파일명 세팅 후 DB 업데이트
            memberDTO.setMemberProfileImg(savedFileName);
            memberService.updateProfileImg(memberDTO);
        }

        // [5단계] 세션 갱신 — 이름 수정 직후 즉시 처리
        // 비밀번호 변경 성공·실패와 무관하게 이름은 항상 헤더에 즉시 반영되어야 하므로
        // 비밀번호 조건 분기보다 먼저 실행
        loginMember.setMemberName(memberDTO.getMemberName());
        session.setAttribute("loginMember", loginMember);

        // [6단계] 비밀번호 변경 요청 여부 확인
        // currentPwd 가 입력된 경우에만 비밀번호 변경 시도
        if (memberDTO.getCurrentPwd() != null && !memberDTO.getCurrentPwd().isEmpty()) {

            boolean pwdResult = memberService.changePwd(
                loginMember.getMemberId(),
                memberDTO.getCurrentPwd(),   // 사용자가 입력한 현재 비밀번호
                memberDTO.getMemberPwd()     // 사용자가 입력한 새 비밀번호
            );

            if (!pwdResult) {
                // 현재 비밀번호 불일치 → 이름은 이미 저장됨, 비밀번호 오류 메시지와 함께 마이페이지로 돌아감
                redirectAttrs.addFlashAttribute("errorMsg", "현재 비밀번호가 일치하지 않습니다.");
                return "redirect:/member/mypage";
            }

            redirectAttrs.addFlashAttribute("successMsg", "비밀번호가 변경되었습니다.");

        } else {
            redirectAttrs.addFlashAttribute("successMsg", "회원정보가 수정되었습니다.");
        }

        return "redirect:/member/mypage";
    }

    // 파일 저장 전용 메서드 — PostController.saveFile() 과 동일한 로직
    private String saveFile(org.springframework.web.multipart.MultipartFile file) throws IOException {
        // [1단계] 원본 파일명에서 확장자 추출
        String originalName = file.getOriginalFilename();
        String ext = originalName.substring(originalName.lastIndexOf("."));

        // [2단계] UUID로 고유한 새 파일명 생성
        String savedName = UUID.randomUUID().toString() + ext;

        // [3단계] 업로드 폴더가 없으면 자동 생성
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // [4단계] 파일 실제 저장
        Path savePath = Paths.get(uploadPath + savedName);
        Files.copy(file.getInputStream(), savePath);

        // [5단계] DB 에 저장할 파일명만 반환
        return savedName;
    }

    // GET /member/kakao/callback?code=xxx
    // 카카오 로그인 성공 후 카카오가 인가코드를 들고 우리 서버로 돌아오는 주소
    @GetMapping("/kakao/callback")
    public String kakaoCallback(@RequestParam(name = "code") String code, HttpSession session) {
        MemberDTO loginMember = memberService.kakaoLogin(code);
        session.setAttribute("loginMember", loginMember);
        return "redirect:/";
    }

    // GET /member/google
    // [구글로 로그인] 버튼(링크)을 클릭하면 이 URL 로 옴
    // → 구글 로그인 페이지로 리다이렉트 (서버 링크 방식)
    @GetMapping("/google")
    public String googleLogin() {

        // googleService 가 만들어 준 구글 로그인 URL 로 이동
        // redirect: 접두어 → 브라우저가 해당 주소로 다시 이동
        return "redirect:" + googleService.getAuthorizationUrl();
    }

    // GET /member/google/callback?code=xxx
    // 구글 로그인 성공 후 구글이 인가코드를 들고 우리 서버로 돌아오는 주소
    // ⚠️ @RequestParam(name = "code") — Spring 7 에서는 name 속성을 반드시 명시해야 함
    @GetMapping("/google/callback")
    public String googleCallback(@RequestParam(name = "code") String code, HttpSession session) {
        MemberDTO loginMember = memberService.googleLogin(code);
        session.setAttribute("loginMember", loginMember);
        return "redirect:/";
    }

    // POST /member/delete → 회원 탈퇴 처리
    @PostMapping("/delete")
    public String withdraw(HttpSession session) {

        // [1단계] 로그인 여부 확인
        MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
        if (loginMember == null) {
            return "redirect:/member/login-form";
        }

        // [2단계] 소프트 삭제 — MEMBER_STATUS 를 'DELETED' 로 변경
        // 실제 데이터는 DB에 남아 있고 상태만 변경됨 (복구 가능)
        memberService.withdraw(loginMember.getMemberId());

        // [3단계] 세션 전체 삭제 — 탈퇴 후 자동 로그아웃
        session.invalidate();

        // [4단계] 메인 화면으로 이동
        return "redirect:/";
    }
}
