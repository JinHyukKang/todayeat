package com.todayeat.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.Map;

// 구글 API와 직접 통신하는 역할만 담당하는 클래스
// 26강의 KakaoService 와 구조가 거의 동일하다 — OAuth2 흐름이 같기 때문
// 다른 점: ①client_secret 필수 전송 ②요청/응답 URL ③응답 JSON 구조(평면)
@Service
public class GoogleService {

    // application.properties 의 google.client-id 값 자동 주입 (앱 식별자)
    @Value("${google.client-id}")
    private String clientId;

    // application.properties 의 google.client-secret 값 자동 주입
    // 카카오와 가장 큰 차이 — 구글은 토큰 요청 시 이 값을 반드시 함께 보내야 함
    @Value("${google.client-secret}")
    private String clientSecret;

    // application.properties 의 google.redirect-uri 값 자동 주입
    @Value("${google.redirect-uri}")
    private String redirectUri;

    // RestClient — 서버에서 외부 HTTP 요청을 보내는 도구 (Spring 6.1+ 내장)
    private final RestClient restClient = RestClient.create();


    // ─────────────────────────────────────────────────────────────────
    // 구글 로그인 페이지 URL 생성
    // MemberController 의 GET /member/google 에서 사용 (서버 링크 방식)
    // ─────────────────────────────────────────────────────────────────
    public String getAuthorizationUrl() {

        // 구글 인증 서버 주소 + 필수 파라미터 조합
        // scope=email profile — 이메일과 프로필(이름) 정보를 요청
        //   URL 에 공백을 직접 넣을 수 없어 %20(공백의 URL 인코딩)으로 표기
        // response_type=code — "인가코드를 달라"는 의미
        return "https://accounts.google.com/o/oauth2/v2/auth"
                + "?client_id="     + clientId      // 우리 앱의 클라이언트 ID
                + "&redirect_uri="  + redirectUri   // 로그인 후 돌아올 우리 서버 주소
                + "&response_type=code"             // 인가코드 방식 사용
                + "&scope=email%20profile";         // 요청할 정보 범위 (이메일+프로필)
    }


    // ─────────────────────────────────────────────────────────────────
    // 인가코드 → 액세스 토큰 교환
    // 구글 서버에 POST 요청으로 인가코드를 보내고, 액세스 토큰을 받아옴
    // ─────────────────────────────────────────────────────────────────
    public String getAccessToken(String code) {

        // 구글 토큰 요청에 필요한 파라미터를 Map 에 담기
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("grant_type",    "authorization_code"); // 인가코드 방식 고정값
        params.add("client_id",     clientId);             // 클라이언트 ID
        params.add("client_secret", clientSecret);         // ★ 구글은 client_secret 필수!
        params.add("redirect_uri",  redirectUri);          // 등록한 Redirect URI
        params.add("code",          code);                 // 방금 받은 인가코드

        // RestClient 로 구글 토큰 서버에 POST 요청 → 응답 JSON 을 Map 으로 변환
        Map response = restClient.post()
                .uri("https://oauth2.googleapis.com/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED) // form 형식으로 전송
                .body(params)
                .retrieve()
                .body(Map.class);

        // 응답에서 액세스 토큰만 꺼내 반환
        return (String) response.get("access_token");
    }


    // ─────────────────────────────────────────────────────────────────
    // 액세스 토큰 → 구글 사용자 정보 조회
    // 구글 API 서버에 GET 요청으로 로그인한 사람의 정보를 받아옴
    // ─────────────────────────────────────────────────────────────────
    @SuppressWarnings("unchecked") // Map 캐스팅 경고 무시
    public Map<String, Object> getUserInfo(String accessToken) {

        // Authorization 헤더에 "Bearer {토큰}" 형식으로 액세스 토큰 전달
        return (Map<String, Object>) restClient.get()
                .uri("https://www.googleapis.com/oauth2/v2/userinfo")
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(Map.class);

        // 응답 JSON 구조 예시 (카카오와 달리 평면 구조 — 한 단계로 끝남):
        // {
        //   "id": "123456789012345",   ← 구글 회원 고유번호 (socialKey 로 사용)
        //   "email": "user@gmail.com",
        //   "name": "홍길동",
        //   "picture": "https://..."
        // }
    }
}
