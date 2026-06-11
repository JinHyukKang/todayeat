// page-data.js — 서버에서 내려준 데이터를 전역 변수로 변환
//
// HTML의 <div id="page-data"> 태그에 저장된 값을 읽어
// window(전역) 변수로 설정함
// → like.js, comment.js 에서 postId, isLoggedIn 을 사용할 수 있게 됨
//
// ⚠️ 이 파일은 반드시 like.js, comment.js 보다 먼저 로드해야 함

(function () {
    // [1단계] page-data div 의 dataset(data-* 속성 모음) 읽기
    var dataset = document.getElementById('page-data').dataset;

    // [2단계] 현재 게시글 번호
    // dataset.postId 는 문자열 "3" 같은 형태로 읽힘
    // Number() 로 숫자로 변환
    window.postId = Number(dataset.postId);

    // [3단계] 로그인 여부
    // dataset.loggedIn 은 문자열 "true" 또는 "false" 로 읽힘
    // === 'true' 비교로 boolean 으로 변환
    window.isLoggedIn = dataset.loggedIn === 'true';
}());
