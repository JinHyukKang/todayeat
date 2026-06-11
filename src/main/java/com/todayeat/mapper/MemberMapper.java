package com.todayeat.mapper;

import com.todayeat.dto.MemberDTO;
import com.todayeat.dto.MemberSocialDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

// @Mapper — MyBatis가 이 인터페이스를 보고 자동으로 구현체를 만들어줌
// 우리가 직접 구현 클래스를 만들지 않아도 됨
@Mapper
public interface MemberMapper {

	// 회원 저장 — INSERT SQL 실행 (3번 XML에서 정의)
	// MemberDTO 안의 아이디, 비밀번호, 이름, 이메일을 DB에 저장
	void join(MemberDTO memberDTO);

	// 아이디로 회원 조회 — SELECT SQL 실행 (3번 XML에서 정의)
	// 아이디 중복 확인에 사용: 결과가 null이면 사용 가능, 값이 있으면 중복
	MemberDTO findByLoginId(String memberLoginId);

	// 회원 번호(PK)로 회원 1명 조회 — 마이페이지 표시에 사용
	MemberDTO findById(int memberId);

	// 회원 이름 수정
	void updateInfo(MemberDTO memberDTO);

	// 비밀번호 변경 — memberDTO.memberId 와 memberDTO.memberPwd 사용
	void updatePwd(MemberDTO memberDTO);

	// 회원 탈퇴 (소프트 삭제) — MEMBER_STATUS 를 'DELETED' 로 변경
	void withdraw(int memberId);

	// 프로필 사진만 별도로 수정
	// updateInfo 와 분리한 이유: 사진 업로드 여부와 이름 수정 여부가 서로 독립적이기 때문
	// updateInfo 에 MEMBER_PROFILE_IMG 를 합치면 사진을 올리지 않을 때 기존 사진이 지워질 수 있음
	void updateProfileImg(MemberDTO memberDTO);

	// 소셜 타입 + 소셜 키로 연동된 회원 조회
	// 카카오 로그인 시 "이미 가입한 회원인지" 확인할 때 사용
	// @Param — 파라미터가 2개 이상일 때 이름을 붙여줘야 XML에서 #{socialType} 으로 구분 가능
	MemberDTO findBySocial(@Param("socialType") String socialType,
	                       @Param("socialKey")  String socialKey);

	// MEMBER_SOCIAL 테이블에 소셜 연동 정보 저장
	// 카카오 첫 로그인 시 (신규 회원 자동 가입 후) 실행
	void saveSocial(MemberSocialDTO socialDTO);

	// 관리자 통계 — 전체 활성 회원 수 (탈퇴 제외)
	int countAllMembers();

	// 관리자 통계 — 오늘 신규 가입 수
	int countTodayMembers();

	// 관리자 회원 목록 — 검색어 포함 전체 건수 (페이지네이션 분모)
	int countMembersForAdmin(@Param("keyword") String keyword);

	// 관리자 회원 목록 — 검색 + 페이지네이션 적용 목록
	List<MemberDTO> findMembersForAdmin(@Param("keyword") String keyword,
	                                    @Param("offset")  int    offset,
	                                    @Param("size")    int    size);

	// ─── 28강(재작성) 추가 ──────────────────────────────────────

	// 통계 — 정상(ACTIVE) 회원 수
	int countActiveMembers();

	// 통계 — 탈퇴 신청(WITHDRAW) 회원 수
	int countWithdrawMembers();

	// 탈퇴 신청(WITHDRAW) 회원 목록
	List<MemberDTO> findWithdrawMembers();

	// 연쇄 삭제용 — 이 회원의 소셜 로그인 연결(MEMBER_SOCIAL) 삭제
	void deleteSocialByMember(int memberId);

	// 연쇄 삭제용 — 회원 본인 하드 삭제 (행 자체 제거)
	void deleteById(int memberId);
}