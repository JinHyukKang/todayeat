package com.todayeat.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.todayeat.dto.PostDTO;
import com.todayeat.mapper.PostMapper;

import lombok.RequiredArgsConstructor;

// @Service — 이 클래스가 서비스 레이어임을 Spring에게 알림
@Service
// @RequiredArgsConstructor — final 필드를 생성자 주입(DI)으로 자동 처리
@RequiredArgsConstructor
public class PostService {

    private final PostMapper postMapper;

    // 게시글 저장
    public void write(PostDTO postDTO) {
        postMapper.write(postDTO);
    }

    // 검색 + 페이징 게시글 목록 조회
    // keyword: 검색어 (없으면 빈 문자열 "")
    // offset:  건너뛸 개수 (PageInfo가 계산한 값을 Controller에서 전달)
    // size:    가져올 개수 (페이지당 게시글 수)
    public List<PostDTO> findAll(String keyword, int offset, int size) {
        return postMapper.findAll(keyword, offset, size);
    }

    // 검색 결과 전체 개수 조회 — PageInfo 생성에 필요한 totalCount 값
    public int countAll(String keyword) {
        return postMapper.countAll(keyword);
    }
    
    // /map 지도용 — 모든 게시글 좌표 목록 반환 (페이지네이션 없음)
    public List<PostDTO> findAllForMap() {
        return postMapper.findAllForMap();
    }

    // 특정 회원이 작성한 게시글 목록 조회 (마이페이지용)
    public List<PostDTO> findByMemberId(int memberId) {
        return postMapper.findByMemberId(memberId);
    }

 // 특정 게시글 한 건 조회
    public PostDTO findById(int postId) {
        return postMapper.findById(postId);
    }

    // 게시글 수정
    public void update(PostDTO postDTO) {
        postMapper.update(postDTO);
    }

    // 게시글 삭제
    public void delete(int postId) {
        postMapper.delete(postId);
    }

    // 관리자 통계 — 전체 게시글 수
    public int countAllPosts() {
        return postMapper.countAllPosts();
    }

    // 관리자용 최근 게시글 목록
    public List<PostDTO> findRecentPostsForAdmin() {
        return postMapper.findRecentPostsForAdmin();
    }
}