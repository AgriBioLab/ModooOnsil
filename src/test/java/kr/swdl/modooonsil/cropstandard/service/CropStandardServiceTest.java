package kr.swdl.modooonsil.cropstandard.service;

import kr.swdl.modooonsil.cropstandard.domain.CropOption;
import kr.swdl.modooonsil.cropstandard.domain.CropStandard;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class CropStandardServiceTest {

    @Autowired
    private CropStandardService service;

    @Test
    void 품목과_품종_선택_목록을_조회한다() {
        CropOption crop = service.findCrops().stream()
                .filter(option -> "장미".equals(option.getCropName()) && "레드나오미".equals(option.getVarietyName()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("장미/레드나오미 품종 선택지가 없습니다."));

        assertEquals("장미", crop.getCropName());
        assertEquals("레드나오미", crop.getVarietyName());
    }

    @Test
    void 선택한_품목의_환경기준을_생육단계_순서대로_조회한다() {
        Long cropId = service.findCrops().stream()
                .filter(option -> "장미".equals(option.getCropName()) && "레드나오미".equals(option.getVarietyName()))
                .map(CropOption::getCropId)
                .findFirst()
                .orElseThrow(() -> new AssertionError("장미/레드나오미 품종 선택지가 없습니다."));
        List<CropStandard> standards = service.findCropStandardByCropId(cropId);
        List<Integer> stageOrders = standards.stream().map(CropStandard::getStageOrder).toList();

        assertTrue(!standards.isEmpty());
        assertTrue(standards.stream().allMatch(standard -> cropId.equals(standard.getCropId())));
        assertTrue(stageOrders.stream().noneMatch(java.util.Objects::isNull));
        assertTrue(stageOrders.stream().sorted().toList().equals(stageOrders));
    }

    @Test
    void 존재하지_않는_품목의_환경기준을_조회하면_빈_목록을_반환한다() {
        assertTrue(service.findCropStandardByCropId(-1L).isEmpty());
    }
}
