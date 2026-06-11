package com.todayeat.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.todayeat.dto.MemberDTO;
import com.todayeat.dto.PostDTO;
import com.todayeat.service.LikeService;
import com.todayeat.service.PlaceService;
import com.todayeat.service.PostService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class PostController {

	private final PostService  postService;
	private final LikeService  likeService;
	private final PlaceService placeService; // ← 이번 강의에서 추가

	// application.properties 의 todayeat.upload.path 값을 가져옴
	@Value("${todayeat.upload.path}")
	private String uploadPath;

	// ─── 이번 강의에서 추가 ────────────────────────────────────────
	// application.properties 의 kakao.map.key 값
	// 카카오맵 SDK URL에 appkey 파라미터로 전달됨
	@Value("${kakao.map.key}")
	private String kakaoKey;

	// GET /post/write — 게시글 작성 폼 출력
	@GetMapping("/post/write")
	public String writeForm(HttpSession session, Model model) {
		if (session.getAttribute("loginMember") == null) {
			return "redirect:/member/login-form";
		}
		// ─── 이번 강의에서 추가 ────────────────────────────────────
		// write.html에서 카카오맵 SDK를 로드할 때 kakaoKey 필요
		model.addAttribute("kakaoKey", kakaoKey);
		return "post/write";
	}

	// POST /post/write → 게시글 저장
	@PostMapping("/post/write")
	public String write(PostDTO postDTO, HttpSession session) throws IOException {
		if (session.getAttribute("loginMember") == null) {
			return "redirect:/member/login-form";
		}

		// ─── 이번 강의에서 추가 — 장소 필수 검증 ─────────────────
		// kakaoPlaceId가 비어 있다 = 장소를 선택하지 않고 등록 버튼을 눌렀다는 뜻
		// 장소 없이 POST INSERT하면 PLACE_ID NOT NULL 제약 위반으로 DB 오류 발생
		if (postDTO.getKakaoPlaceId() == null || postDTO.getKakaoPlaceId().isEmpty()) {
			return "redirect:/post/write";
		}

		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
		postDTO.setMemberId(loginMember.getMemberId());

		// ─── 이번 강의에서 추가 — 장소 저장 ─────────────────────
		// PlaceService: 이미 있는 장소면 그 PLACE_ID 반환, 없으면 INSERT 후 새 PLACE_ID 반환
		int placeId = placeService.getOrSave(postDTO);
		postDTO.setPlaceId(placeId);

		// 이미지 파일이 선택된 경우에만 저장 처리 (22강과 동일)
		if (postDTO.getImgFile() != null && !postDTO.getImgFile().isEmpty()) {
			String savedFileName = saveFile(postDTO.getImgFile());
			postDTO.setPostImg(savedFileName);
		}

		postService.write(postDTO);
		return "redirect:/";
	}

	// 파일 저장 전용 메서드 — 반환값: DB에 저장할 새 파일명 (UUID 기반)
	private String saveFile(org.springframework.web.multipart.MultipartFile file) throws IOException {
		String originalName = file.getOriginalFilename();
		String ext          = originalName.substring(originalName.lastIndexOf("."));
		String savedName    = UUID.randomUUID().toString() + ext;

		File uploadDir = new File(uploadPath);
		if (!uploadDir.exists()) {
			uploadDir.mkdirs();
		}

		Path savePath = Paths.get(uploadPath + savedName);
		Files.copy(file.getInputStream(), savePath);

		return savedName;
	}

	// GET /post/{postId} → 게시글 상세 화면
	@GetMapping("/post/{postId}")
	public String detail(@PathVariable("postId") int postId, Model model, HttpSession session) {

		PostDTO post = postService.findById(postId);
		model.addAttribute("post", post);

		int likeCount = likeService.countByPostId(postId);
		model.addAttribute("likeCount", likeCount);

		boolean liked = false;
		if (session.getAttribute("loginMember") != null) {
			MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
			liked = likeService.isLiked(postId, loginMember.getMemberId());
		}
		model.addAttribute("liked", liked);

		// ─── 이번 강의에서 추가 ────────────────────────────────────
		// detail.html에서 카카오맵 SDK를 로드할 때 kakaoKey 필요
		model.addAttribute("kakaoKey", kakaoKey);

		return "post/detail";
	}

	// GET /post/update/{postId} → 게시글 수정 폼 (변경 없음)
	@GetMapping("/post/update/{postId}")
	public String updateForm(@PathVariable("postId") int postId, Model model, HttpSession session) {
		if (session.getAttribute("loginMember") == null) {
			return "redirect:/member/login-form";
		}
		PostDTO post = postService.findById(postId);
		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
		if (loginMember.getMemberId() != post.getMemberId()) {
			return "redirect:/post/" + postId;
		}
		model.addAttribute("post", post);
		return "post/update";
	}

	// POST /post/update/{postId} → 게시글 수정 처리 (변경 없음)
	@PostMapping("/post/update/{postId}")
	public String update(@PathVariable("postId") int postId, PostDTO postDTO, HttpSession session) throws IOException {
		if (session.getAttribute("loginMember") == null) {
			return "redirect:/member/login-form";
		}
		PostDTO existPost = postService.findById(postId);
		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
		if (loginMember.getMemberId() != existPost.getMemberId()) {
			return "redirect:/post/" + postId;
		}
		postDTO.setPostId(postId);
		if (postDTO.getImgFile() != null && !postDTO.getImgFile().isEmpty()) {
			String savedFileName = saveFile(postDTO.getImgFile());
			postDTO.setPostImg(savedFileName);
		}
		postService.update(postDTO);
		return "redirect:/post/" + postId;
	}

	// POST /post/delete/{postId} → 게시글 삭제 처리 (변경 없음)
	@PostMapping("/post/delete/{postId}")
	public String delete(@PathVariable("postId") int postId, HttpSession session) {
		if (session.getAttribute("loginMember") == null) {
			return "redirect:/member/login-form";
		}
		PostDTO existPost = postService.findById(postId);
		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
		if (loginMember.getMemberId() != existPost.getMemberId()) {
			return "redirect:/post/" + postId;
		}
		postService.delete(postId);
		return "redirect:/";
	}
}
