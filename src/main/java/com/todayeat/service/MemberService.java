package com.todayeat.service;

import com.todayeat.dto.MemberDTO;
import com.todayeat.dto.MemberSocialDTO;
import com.todayeat.mapper.MemberMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

// @Service — 이 클래스가 비즈니스 로직을 담당하는 Service임을 Spring에 알림
@Service
// @RequiredArgsConstructor — final로 선언된 필드를 자동으로 주입해주는 Lombok 어노테이션
@RequiredArgsConstructor
public class MemberService {

    // final — 한 번 주입되면 변경 불가 (안전한 의존성 주입 방식)
    private final MemberMapper memberMapper;
    private final KakaoService kakaoService;
    private final GoogleService googleService;

    // 회원가입 처리
    // 반환값: true = 가입 성공 / false = 아이디 중복
    public boolean join(MemberDTO memberDTO) {

        // [1단계] 아이디 중복 확인 — DB에서 동일한 아이디 조회
        MemberDTO existMember = memberMapper.findByLoginId(memberDTO.getMemberLoginId());

        // [2단계] 이미 같은 아이디가 있으면 false 반환 (가입 중단)
        if (existMember != null) {
            return false;
        }

        // [3단계] 중복이 없으면 DB에 저장
        memberMapper.join(memberDTO);

        // [4단계] 저장 성공 — true 반환
        return true;
    }

    // 로그인 처리
    // 반환값: 로그인 성공 → MemberDTO (회원 정보) / 실패 → null
    public MemberDTO login(MemberDTO memberDTO) {

        // [1단계] 아이디로 DB 조회
        MemberDTO findMember = memberMapper.findByLoginId(memberDTO.getMemberLoginId());

        // [2단계] 아이디가 존재하지 않으면 null 반환 (로그인 실패)
        if (findMember == null) {
            return null;
        }

        // [3단계] 정상(ACTIVE) 회원만 로그인 허용
        //   탈퇴 신청(WITHDRAW) 등 ACTIVE 가 아니면 로그인 거부
        //   !"ACTIVE".equals(...) — null 안전 비교 (status 가 null 이어도 안전)
        if (!"ACTIVE".equals(findMember.getMemberStatus())) {
            return null;
        }

        // [4단계] 비밀번호 비교 — 입력한 비밀번호 vs DB에 저장된 비밀번호
        if (!findMember.getMemberPwd().equals(memberDTO.getMemberPwd())) {
            return null;
        }

        // [5단계] 아이디·비밀번호 모두 일치 → 회원 정보 반환 (로그인 성공)
        return findMember;
    }

    // 회원 조회 — 마이페이지 표시용
    // 세션의 memberId 로 최신 회원 정보를 DB 에서 직접 가져옴
    public MemberDTO findById(int memberId) {
        return memberMapper.findById(memberId);
    }

    // 회원 이름 수정
    public void updateInfo(MemberDTO memberDTO) {
        memberMapper.updateInfo(memberDTO);
    }

    // 비밀번호 변경
    // 반환값: true = 변경 성공 / false = 현재 비밀번호 불일치
    public boolean changePwd(int memberId, String currentPwd, String newPwd) {

        // [1단계] DB에서 현재 저장된 비밀번호 가져오기
        MemberDTO findMember = memberMapper.findById(memberId);

        // [2단계] 사용자가 입력한 currentPwd 와 DB 의 비밀번호 비교
        if (!findMember.getMemberPwd().equals(currentPwd)) {
            return false;
        }

        // [3단계] 새 비밀번호로 UPDATE
        MemberDTO updateDTO = new MemberDTO();
        updateDTO.setMemberId(memberId);
        updateDTO.setMemberPwd(newPwd);
        memberMapper.updatePwd(updateDTO);

        return true;
    }

    // 회원 탈퇴 (소프트 삭제)
    // MEMBER_STATUS 를 'DELETED' 로 변경 — 세션 삭제는 Controller 에서 처리
    public void withdraw(int memberId) {
        memberMapper.withdraw(memberId);
    }

    // 프로필 사진 경로 수정
    public void updateProfileImg(MemberDTO memberDTO) {
        memberMapper.updateProfileImg(memberDTO);
    }

    // 카카오 소셜 로그인 처리
    // 파라미터: code — 카카오가 전달한 인가코드
    // 반환값: 로그인된 회원 정보 (MemberDTO)
    @SuppressWarnings("unchecked")
    public MemberDTO kakaoLogin(String code) {

        // [1단계] 인가코드 → 액세스 토큰 교환
        String accessToken = kakaoService.getAccessToken(code);

        // [2단계] 액세스 토큰 → 카카오 사용자 정보 조회
        Map<String, Object> userInfo = kakaoService.getUserInfo(accessToken);

        // [3단계] 사용자 정보 추출
        // 카카오 회원번호 — 카카오가 각 회원에게 부여하는 고유 숫자
        String socialKey = String.valueOf(userInfo.get("id"));

        String nickname = "카카오회원"; // 닉네임 기본값 (동의 안 한 경우 대비)
        String email    = "";           // 이메일 기본값 (선택 동의 항목)

        Map<String, Object> kakaoAccount = (Map<String, Object>) userInfo.get("kakao_account");
        if (kakaoAccount != null) {
            Map<String, Object> profile = (Map<String, Object>) kakaoAccount.get("profile");
            if (profile != null && profile.get("nickname") != null) {
                nickname = (String) profile.get("nickname");
            }
            if (kakaoAccount.get("email") != null) {
                email = (String) kakaoAccount.get("email");
            }
        }

        // [4단계] 기존 소셜 회원 확인 — 이미 카카오로 가입한 회원이면 바로 반환
        MemberDTO existMember = memberMapper.findBySocial("KAKAO", socialKey);
        if (existMember != null) {
            return existMember;
        }

        // [5단계] 신규 회원 자동 가입 — MEMBER 테이블에 저장
        MemberDTO newMember = new MemberDTO();
        newMember.setMemberLoginId("kakao_" + socialKey); // 아이디: kakao_카카오번호
        newMember.setMemberName(nickname);
        newMember.setMemberEmail(email);
        newMember.setMemberPwd("KAKAO_SOCIAL"); // 소셜 로그인은 비밀번호 직접 입력 안 함

        memberMapper.join(newMember);

        // [6단계] MEMBER_SOCIAL 연동 정보 저장
        // findByLoginId 로 방금 저장한 회원의 MEMBER_ID 를 가져옴
        MemberDTO savedMember = memberMapper.findByLoginId("kakao_" + socialKey);

        MemberSocialDTO socialDTO = new MemberSocialDTO();
        socialDTO.setMemberId(savedMember.getMemberId());
        socialDTO.setSocialType("KAKAO");
        socialDTO.setSocialKey(socialKey);

        memberMapper.saveSocial(socialDTO);

        return savedMember;
    }

    // 구글 소셜 로그인 처리
    // 파라미터: code — 구글이 전달한 인가코드
    // 반환값: 로그인된 회원 정보 (MemberDTO)
    // 카카오(kakaoLogin)와 거의 동일하나, 구글 응답이 평면 구조라 정보 추출이 더 단순함
    public MemberDTO googleLogin(String code) {

        // [1단계] 인가코드 → 액세스 토큰 교환
        String accessToken = googleService.getAccessToken(code);

        // [2단계] 액세스 토큰 → 구글 사용자 정보 조회
        Map<String, Object> userInfo = googleService.getUserInfo(accessToken);

        // [3단계] 사용자 정보 추출
        // 구글은 카카오와 달리 평면 구조 — kakao_account 처럼 한 단계 더 들어갈 필요 없음
        String socialKey = String.valueOf(userInfo.get("id")); // 구글 회원 고유번호

        String nickname = "구글회원"; // 이름 기본값
        String email    = "";         // 이메일 기본값

        if (userInfo.get("name") != null) {
            nickname = (String) userInfo.get("name");
        }
        if (userInfo.get("email") != null) {
            email = (String) userInfo.get("email");
        }

        // [4단계] 기존 소셜 회원 확인 — SOCIAL_TYPE 만 "GOOGLE" 로 다름 (매퍼는 카카오와 공용)
        MemberDTO existMember = memberMapper.findBySocial("GOOGLE", socialKey);
        if (existMember != null) {
            return existMember;
        }

        // [5단계] 신규 회원 자동 가입 — MEMBER 테이블에 저장
        MemberDTO newMember = new MemberDTO();
        newMember.setMemberLoginId("google_" + socialKey); // 아이디: google_구글번호
        newMember.setMemberName(nickname);
        newMember.setMemberEmail(email);
        newMember.setMemberPwd("GOOGLE_SOCIAL"); // 소셜 로그인은 비밀번호 직접 입력 안 함

        memberMapper.join(newMember);

        // [6단계] MEMBER_SOCIAL 연동 정보 저장
        MemberDTO savedMember = memberMapper.findByLoginId("google_" + socialKey);

        MemberSocialDTO socialDTO = new MemberSocialDTO();
        socialDTO.setMemberId(savedMember.getMemberId());
        socialDTO.setSocialType("GOOGLE");
        socialDTO.setSocialKey(socialKey);

        memberMapper.saveSocial(socialDTO);

        return savedMember;
    }

    // 관리자 통계 — 전체 활성 회원 수
    public int countAllMembers() {
        return memberMapper.countAllMembers();
    }

    // 관리자 통계 — 오늘 신규 가입 수
    public int countTodayMembers() {
        return memberMapper.countTodayMembers();
    }

    // 관리자 회원 목록 — 검색어 포함 전체 건수 (페이지네이션 분모)
    public int countMembersForAdmin(String keyword) {
        return memberMapper.countMembersForAdmin(keyword);
    }

    // 관리자 회원 목록 — 검색 + 페이지네이션 적용 목록
    public List<MemberDTO> findMembersForAdmin(String keyword, int offset, int size) {
        return memberMapper.findMembersForAdmin(keyword, offset, size);
    }

    // ─── 28강(재작성) 추가 ───

    // 관리자 통계 — 정상(ACTIVE) 회원 수
    public int countActiveMembers() {
        return memberMapper.countActiveMembers();
    }

    // 관리자 통계 — 탈퇴 신청(WITHDRAW) 회원 수
    public int countWithdrawMembers() {
        return memberMapper.countWithdrawMembers();
    }

    // 탈퇴 신청 회원 목록
    public List<MemberDTO> findWithdrawMembers() {
        return memberMapper.findWithdrawMembers();
    }

}
