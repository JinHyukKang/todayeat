package com.todayeat.interceptor;

import com.todayeat.dto.MemberDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

// @Component — Spring이 이 클래스를 자동으로 감지해서 Bean(부품)으로 등록
// WebConfig 에서 이 Bean 을 가져다가 인터셉터로 등록할 때 사용됨
@Component
public class AdminInterceptor implements HandlerInterceptor {

    // preHandle — "컨트롤러 실행 전(pre)에 처리(handle)하는 메서드"
    // 반환값: true  → 요청을 컨트롤러로 넘김 (통과)
    //         false → 요청을 여기서 막음 (차단, 컨트롤러 실행 안 됨)
    @Override
    public boolean preHandle(HttpServletRequest request,
                              HttpServletResponse response,
                              Object handler) throws Exception {

        // [1단계] 세션에서 로그인 정보 꺼내기
        MemberDTO loginMember = (MemberDTO) request.getSession()
                                                    .getAttribute("loginMember");

        // [2단계] 로그인하지 않은 경우 → 메인으로 돌려보냄
        if (loginMember == null) {
            response.sendRedirect("/");
            return false;
        }

        // [3단계] 로그인은 됐지만 ADMIN이 아닌 경우 → 메인으로 돌려보냄
        if (!"ADMIN".equals(loginMember.getMemberRole())) {
            response.sendRedirect("/");
            return false;
        }

        // [4단계] ADMIN 확인 완료 → 컨트롤러로 통과
        return true;
    }
}
