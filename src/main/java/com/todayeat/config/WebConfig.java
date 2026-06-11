package com.todayeat.config;

import com.todayeat.interceptor.AdminInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// @Configuration — 이 클래스가 Spring 설정 파일임을 알림
// 서버 시작 시 자동으로 읽혀서 설정이 적용됨
@Configuration
public class WebConfig implements WebMvcConfigurer {

    // @Value — application.properties 의 값을 자바 변수로 가져오는 방법
    // ${todayeat.upload.path} → "C:/upload/todayeat/" 값이 uploadPath 에 자동으로 들어옴
    @Value("${todayeat.upload.path}")
    private String uploadPath;

    @Autowired
    private AdminInterceptor adminInterceptor;

    // addResourceHandlers — "어떤 URL 요청이 오면 어떤 폴더에서 파일을 찾아줄지" 등록하는 메서드
    // Spring이 서버 시작 시 이 메서드를 자동으로 호출함
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        registry
            // addResourceHandler("/upload/**")
            //   → 브라우저가 /upload/ 로 시작하는 URL을 요청하면 이 규칙을 적용
            //   → ** 는 "그 뒤에 어떤 경로가 오든 상관없음"을 의미
            //   → 예) /upload/pizza.jpg, /upload/profile.png 모두 해당
            .addResourceHandler("/upload/**")

            // addResourceLocations("file:///" + uploadPath)
            //   → 위 URL 요청이 왔을 때 실제 파일을 찾을 폴더 경로
            //   → "file:///" 은 로컬 파일 시스템을 가리키는 접두사 (윈도우/맥 공통)
            //   → 결과: file:///C:/upload/todayeat/
            .addResourceLocations("file:///" + uploadPath);
    }

    // addInterceptors — 어떤 인터셉터를 어떤 URL에 적용할지 등록하는 메서드
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry
            .addInterceptor(adminInterceptor)
            // "/admin" 자체 + "/admin/**" (하위 경로) 모두 등록
            // "/admin/**" 만 쓰면 "/admin" 경로 자체는 패턴에서 빠짐
            .addPathPatterns("/admin", "/admin/**");
    }
}
