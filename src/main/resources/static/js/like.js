// like.js — 게시글 상세 페이지 좋아요 기능
//
// 이 파일보다 먼저 로드해야 하는 파일:
//   page-data.js — postId, isLoggedIn 전역 변수를 data-* 속성에서 읽어서 설정함

function toggleLike() {

    // [1단계] 로그인 확인 — 비로그인이면 로그인 페이지로 이동
    if (!isLoggedIn) {
        alert('로그인이 필요합니다.');
        window.location.href = '/member/login-form';
        return;
    }

    // [2단계] 서버에 좋아요 토글 요청
    fetch('/like/' + postId, {
        method: 'POST'
    })
    .then(function(response) {
        // [3단계] 세션 만료(401)이면 로그인 페이지로 이동
        if (response.status === 401) {
            window.location.href = '/member/login-form';
            return null;
        }
        return response.json();
    })
    .then(function(data) {
        if (!data) return;

        // [4단계] 좋아요 수 업데이트
        document.getElementById('like-count').textContent = data.likeCount;

        // [5단계] 버튼 클래스 변경 (색상 토글)
        const btn = document.getElementById('like-btn');
        if (data.liked) {
            btn.className = 'like-btn liked';
        } else {
            btn.className = 'like-btn';
        }
    });
}
