package com.todayeat.service;

import com.todayeat.dto.PlaceDTO;
import com.todayeat.dto.PostDTO;
import com.todayeat.mapper.PlaceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PlaceService {

    private final PlaceMapper placeMapper;

    // 장소를 저장하고 PLACE_ID를 반환하는 메서드
    // "있으면 재사용, 없으면 INSERT" 패턴 — PLACE 테이블에 같은 장소가 두 번 저장되지 않도록 보장
    public int getOrSave(PostDTO postDTO) {

        // ① 이미 저장된 장소인지 카카오 장소 ID로 조회
        PlaceDTO existing = placeMapper.findByKakaoId(postDTO.getKakaoPlaceId());

        if (existing != null) {
            // 이미 있는 장소 → 새로 저장하지 않고 기존 PLACE_ID 반환
            return existing.getPlaceId();
        }

        // ② 처음 나온 장소 → PlaceDTO 생성 후 INSERT
        PlaceDTO newPlace = new PlaceDTO();
        newPlace.setKakaoPlaceId(postDTO.getKakaoPlaceId());
        newPlace.setPlaceName(postDTO.getPlaceName());
        newPlace.setPlaceAddress(postDTO.getPlaceAddress());
        newPlace.setPlaceLat(postDTO.getPlaceLat());
        newPlace.setPlaceLng(postDTO.getPlaceLng());

        // INSERT 실행 — useGeneratedKeys 설정으로 newPlace.placeId에 생성된 PK가 자동 세팅됨
        placeMapper.save(newPlace);

        // ③ 방금 생성된 PLACE_ID 반환
        return newPlace.getPlaceId();
    }
}
