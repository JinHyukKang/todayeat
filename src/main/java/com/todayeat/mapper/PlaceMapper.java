package com.todayeat.mapper;

import com.todayeat.dto.PlaceDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

// @Mapper — MyBatis가 이 인터페이스를 보고 자동으로 구현체를 만들어줌
@Mapper
public interface PlaceMapper {

    // 카카오맵 장소 ID로 기존 장소 조회
    // 이미 저장된 장소인지 확인할 때 사용 — 같은 카카오 장소 ID가 있으면 중복 저장 방지
    // 없으면 null 반환
    PlaceDTO findByKakaoId(@Param("kakaoPlaceId") String kakaoPlaceId);

    // 새 장소 저장 (INSERT)
    // useGeneratedKeys 설정으로 INSERT 후 생성된 PLACE_ID가 placeDTO.placeId에 자동 세팅됨
    void save(PlaceDTO placeDTO);
}
