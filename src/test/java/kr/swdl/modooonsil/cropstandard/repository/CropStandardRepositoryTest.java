package kr.swdl.modooonsil.cropstandard.repository;

import kr.swdl.modooonsil.cropstandard.domain.CropOption;
import kr.swdl.modooonsil.cropstandard.domain.CropStandard;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CropStandardRepositoryTest {

    @Autowired
    CropStandardRepository cropStandardRepository;

    @Test
    void 품목과_품종_선택_목록_조회() {
        CropOption crop = cropStandardRepository.findCrops().stream()
                .filter(option -> "장미".equals(option.getCropName()) && "레드나오미".equals(option.getVarietyName()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("장미/레드나오미 품종 선택지가 없습니다."));

        assertEquals("장미", crop.getCropName());
        assertEquals("레드나오미", crop.getVarietyName());
    }

    @Test
    void 환경기준_조회_성공() {
        Long cropId = cropStandardRepository.findCrops().stream()
                .filter(option -> "장미".equals(option.getCropName()) && "레드나오미".equals(option.getVarietyName()))
                .map(CropOption::getCropId)
                .findFirst()
                .orElseThrow(() -> new AssertionError("장미/레드나오미 품종 선택지가 없습니다."));

        List<CropStandard> cropStandardList =  cropStandardRepository.findCropStandardByCropId(cropId);

        assertFalse(cropStandardList.isEmpty());
        assertFalse(cropStandardList.isEmpty());

        for (CropStandard cropStandard : cropStandardList) {
            assertEquals(cropId, cropStandard.getCropId());
            assertNotNull(cropStandard.getStandardId());
            assertEquals("장미", cropStandard.getCropName());
            assertEquals("레드나오미", cropStandard.getVarietyName());
        }
    }
}
