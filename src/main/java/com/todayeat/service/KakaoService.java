package com.todayeat.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class KakaoService {

    @Value("${kakao.rest-api-key}")
    private String restApiKey;

    @Value("${kakao.redirect-uri}")
    private String redirectUri;

    private final RestClient restClient = RestClient.create();


    // 인가코드 → 액세스 토큰 교환
    public String getAccessToken(String code) {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("grant_type",   "authorization_code");
        params.add("client_id",    restApiKey);
        params.add("redirect_uri", redirectUri);
        params.add("code",         code);

        Map response = restClient.post()
                .uri("https://kauth.kakao.com/oauth/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(params)
                .retrieve()
                .body(Map.class);

        return (String) response.get("access_token");
    }


    // 액세스 토큰 → 카카오 사용자 정보 조회
    @SuppressWarnings("unchecked")
    public Map<String, Object> getUserInfo(String accessToken) {

        // Authorization 헤더에 "Bearer {토큰}" 형식으로 액세스 토큰 전달
        // 응답 JSON 구조:
        // {
        //   "id": 123456789,          ← 카카오 회원번호 (SOCIAL_KEY로 사용)
        //   "kakao_account": {
        //     "email": "user@kakao.com",
        //     "profile": { "nickname": "홍길동" }
        //   }
        // }
        return (Map<String, Object>) restClient.get()
                .uri("https://kapi.kakao.com/v2/user/me")
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(Map.class);
    }
}
