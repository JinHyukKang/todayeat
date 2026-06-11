package com.todayeat.controller;

import com.todayeat.dto.PageInfo;
import com.todayeat.dto.PostDTO;
import com.todayeat.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class MainController {

    private final PostService postService;

    // application.properties 의 kakao.map.key 값
    // map.html 에서 카카오 SDK를 로드할 때 필요
    @Value("${kakao.map.key}")
    private String kakaoKey;

    // @RequestParam — URL 쿼리 파라미터(?keyword=...&page=...)를 메서드 파라미터로 받음
    // name         — URL 파라미터 이름을 명시 (Spring 7부터 필수 — 없으면 이름을 인식 못함)
    // defaultValue — URL에 해당 파라미터가 없을 때 사용할 기본값
    //   keyword 기본값: ""  → 파라미터 없으면 빈 문자열 (검색 없음, 전체 조회)
    //   page    기본값: "1" → 파라미터 없으면 1페이지
    @GetMapping("/")
    public String main(@RequestParam(name = "keyword", defaultValue = "")  String keyword,
                       @RequestParam(name = "page",    defaultValue = "1") int    page,
                       Model model) {

        int pageSize = 6;

        int totalCount = postService.countAll(keyword);
        PageInfo pageInfo = new PageInfo(page, totalCount, pageSize);
        List<PostDTO> postList = postService.findAll(keyword, pageInfo.getOffset(), pageSize);

        model.addAttribute("postList", postList);
        model.addAttribute("keyword",  keyword);
        model.addAttribute("pageInfo", pageInfo);

        return "main";
    }

    // GET /map — map.html 에 kakaoKey 전달
    @GetMapping("/map")
    public String map(Model model) {
        model.addAttribute("kakaoKey", kakaoKey);
        return "map";
    }

    // @ResponseBody — 화면(HTML) 대신 JSON 데이터를 직접 반환
    // 이 메서드 하나만 JSON을 반환함 (@RestController 와 달리 클래스 전체 적용 아님)
    // map.js 의 fetch('/api/map/posts') 요청에 응답
    @GetMapping("/api/map/posts")
    @ResponseBody
    public List<PostDTO> mapPosts() {
        return postService.findAllForMap();
    }
}
