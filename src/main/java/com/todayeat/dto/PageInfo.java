package com.todayeat.dto;

import lombok.Getter;

@Getter
public class PageInfo {

    // ─── 외부에서 받아오는 값 ────────────────────────────────────────
    private int currentPage; // 현재 페이지 번호 (사용자가 요청한 페이지)
    private int totalCount;  // 전체 게시글 수 (DB에서 COUNT로 가져옴)
    private int pageSize;    // 한 페이지에 보여줄 게시글 수 (예: 6)

    // ─── 생성자에서 계산해서 만들어지는 값 ─────────────────────────
    private int totalPages;       // 전체 페이지 수
    private int offset;           // SQL에 쓸 OFFSET 값 (몇 개를 건너뛸지)
    private int startPage;        // 현재 블록의 첫 번째 페이지 번호
    private int endPage;          // 현재 블록의 마지막 페이지 번호
    private boolean hasPrevBlock; // 이전 블록이 있으면 true (◀ 버튼 표시 여부)
    private boolean hasNextBlock; // 다음 블록이 있으면 true (▶ 버튼 표시 여부)

    // ─── 생성자 ──────────────────────────────────────────────────────
    // new PageInfo(현재페이지, 전체개수, 페이지크기) 처럼 사용하면
    // 이 블록이 실행되면서 모든 값을 한 번에 계산함
    public PageInfo(int currentPage, int totalCount, int pageSize) {
        this.currentPage = currentPage;
        this.totalCount  = totalCount;
        this.pageSize    = pageSize;

        // ① 전체 페이지 수 계산
        // Math.ceil() — 소수점이 있으면 무조건 올림
        // 게시글 43개, 페이지당 6개 → 43 ÷ 6 = 7.16... → 올림 → 8페이지
        // (double) 캐스팅: 정수끼리 나누면 소수점이 버려지므로 실수로 바꿔서 계산
        this.totalPages = (int) Math.ceil((double) totalCount / pageSize);

        // ② OFFSET 계산 (SQL에서 몇 개를 건너뛸지)
        // 1페이지 → (1-1) × 6 =  0 (아무것도 건너뛰지 않음)
        // 2페이지 → (2-1) × 6 =  6 (앞 6개를 건너뛰고 7번째부터)
        // 3페이지 → (3-1) × 6 = 12 (앞 12개를 건너뛰고 13번째부터)
        this.offset = (currentPage - 1) * pageSize;

        // ③ 현재 블록의 시작 페이지 번호 계산
        // Java 정수 나눗셈은 소수점을 버림 (자동 내림)
        //  1~10페이지: ((1~10 - 1) / 10) × 10 + 1 = 0 × 10 + 1 =  1
        // 11~20페이지: ((11~20 - 1) / 10) × 10 + 1 = 1 × 10 + 1 = 11
        this.startPage = ((currentPage - 1) / 10) * 10 + 1;

        // ④ 현재 블록의 끝 페이지 번호 계산
        // 시작번호 + 9가 전체 페이지 수를 넘지 않도록 Math.min()으로 제한
        // 총 8페이지, startPage=1  → min(1+9, 8) = min(10, 8) = 8
        this.endPage = Math.min(startPage + 9, totalPages);

        // ⑤ 이전 블록 존재 여부 — ◀ 버튼을 보여줄지 결정
        this.hasPrevBlock = startPage > 1;

        // ⑥ 다음 블록 존재 여부 — ▶ 버튼을 보여줄지 결정
        this.hasNextBlock = endPage < totalPages;
    }
}
