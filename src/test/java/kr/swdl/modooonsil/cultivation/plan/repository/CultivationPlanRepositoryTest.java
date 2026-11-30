package kr.swdl.modooonsil.cultivation.plan.repository;

import kr.swdl.modooonsil.cultivation.plan.domain.vo.CultivationPlan;
import kr.swdl.modooonsil.cultivation.plan.domain.vo.FindAllCultivationPlanVO;
import kr.swdl.modooonsil.cultivation.plan.domain.vo.FindCultivationPlanDetailVO;
import kr.swdl.modooonsil.cultivation.plan.domain.vo.UpdateCultivationPlan;
import kr.swdl.modooonsil.TestFixtures;
import kr.swdl.modooonsil.greenhouse.repository.GreenhouseRepository;
import kr.swdl.modooonsil.member.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class CultivationPlanRepositoryTest {

    @Autowired
    CultivationPlanRepository cultivationPlanRepository;

    @Autowired MemberRepository memberRepository;
    @Autowired GreenhouseRepository greenhouseRepository;
    @Autowired JdbcTemplate jdbcTemplate;

    private Long memberId;
    private Long greenhouseId;
    private Long standardId;
    private Long runningPlanId;
    private Long waitingPlanId;
    private String planName;
    private LocalDateTime plannedStart;
    private LocalDateTime plannedEnd;

    @BeforeEach
    void setUp() {
        memberId = TestFixtures.createMember(memberRepository);
        greenhouseId = TestFixtures.createGreenhouse(greenhouseRepository, memberId, "작기 저장소 테스트 온실");
        standardId = jdbcTemplate.queryForObject(
                "SELECT standard_id FROM crop_stage_standard ORDER BY standard_id LIMIT 1", Long.class);
        plannedStart = LocalDateTime.now().withNano(0).plusDays(1);
        plannedEnd = plannedStart.plusMonths(6);
        planName = "작기 저장소 테스트 장미 작기";
        runningPlanId = addPlan(planName + " 진행", "미진행");
        cultivationPlanRepository.updateCultivationPlanStart(memberId, runningPlanId);
        waitingPlanId = addPlan(planName + " 미진행", "미진행");
    }

    private Long addPlan(String name, String status) {
        CultivationPlan plan = CultivationPlan.builder().memberId(memberId).greenhouseId(greenhouseId)
                .standardId(standardId).planName(name).planStatus(status)
                .plannedStartDate(plannedStart).plannedEndDate(plannedEnd).build();
        cultivationPlanRepository.addCultivationPlan(plan);
        return plan.getPlanId();
    }

    @Test
    void 작기계획_조건_없는_목록_조회_성공() {
        FindAllCultivationPlanVO vo = FindAllCultivationPlanVO.builder()
                .memberId(memberId)
                .build();

        List<FindAllCultivationPlanVO> list = cultivationPlanRepository.findAll(vo);
        assertFalse(list.isEmpty());
        for (FindAllCultivationPlanVO plan : list)
            assertEquals(memberId, plan.getMemberId());
    }

    @Test
    void 작기계획_조건_없는_목록_조회_데이터_없음() {
        Long memberId = -1L;

        FindAllCultivationPlanVO vo = FindAllCultivationPlanVO.builder()
                .memberId(memberId)
                .build();

        List<FindAllCultivationPlanVO> list = cultivationPlanRepository.findAll(vo);
        assertTrue(list.isEmpty());
    }

    @Test
    void 작기계획_목록_작기명_조회() {
        String searchPlanName = "테스트 장미";

        FindAllCultivationPlanVO vo = FindAllCultivationPlanVO.builder()
                .memberId(memberId)
                .planName(searchPlanName)
                .build();

        List<FindAllCultivationPlanVO> list = cultivationPlanRepository.findAll(vo);
        assertFalse(list.isEmpty());
        for (FindAllCultivationPlanVO plan : list)
            assertTrue(plan.getPlanName().contains(searchPlanName));
    }

    @Test
    void 작기계획_목록_온실명_조회() {
        String greenhouseName = cultivationPlanRepository.findByMemberIdAndPlanId(memberId, runningPlanId).getGreenhouseName();

        FindAllCultivationPlanVO vo = FindAllCultivationPlanVO.builder()
                .memberId(memberId)
                .greenhouseName(greenhouseName)
                .build();

        List<FindAllCultivationPlanVO> list = cultivationPlanRepository.findAll(vo);
        assertFalse(list.isEmpty());
        for (FindAllCultivationPlanVO plan : list)
            assertEquals(greenhouseName, plan.getGreenhouseName());
    }

    @Test
    void 작기계획_목록_품목명_조회() {
        String cropName = cultivationPlanRepository.findByMemberIdAndPlanId(memberId, runningPlanId).getCropName();

        FindAllCultivationPlanVO vo = FindAllCultivationPlanVO.builder()
                .memberId(memberId)
                .cropName(cropName)
                .build();

        List<FindAllCultivationPlanVO> list = cultivationPlanRepository.findAll(vo);
        assertFalse(list.isEmpty());
        for (FindAllCultivationPlanVO plan : list)
            assertEquals(cropName, plan.getCropName());
    }

    @Test
    void 작기계획_목록_작기계획상태_조회() {
        Long memberId = this.memberId;

        FindAllCultivationPlanVO vo = FindAllCultivationPlanVO.builder()
                .memberId(memberId)
                .planStatus("진행")
                .build();

        List<FindAllCultivationPlanVO> list = cultivationPlanRepository.findAll(vo);
        assertFalse(list.isEmpty());
        for (FindAllCultivationPlanVO plan : list)
            assertTrue(plan.getPlanStatus().contains("진행"));
    }

    @Test
    void 작기계획_목록_계획기간_조회() {
        LocalDateTime testStartDate = plannedStart.minusDays(1);
        LocalDateTime testEndDate = plannedEnd.plusDays(1);

        FindAllCultivationPlanVO vo = FindAllCultivationPlanVO.builder()
                .memberId(memberId)
                .plannedStartDate(testStartDate)
                .plannedEndDate(testEndDate)
                .build();

        List<FindAllCultivationPlanVO> list = cultivationPlanRepository.findAll(vo);
        assertFalse(list.isEmpty());
        for (FindAllCultivationPlanVO plan : list) {
            assertEquals(memberId, plan.getMemberId());
            assertFalse(plan.getPlannedEndDate().isBefore(testStartDate));
            assertFalse(plan.getPlannedStartDate().isAfter(testEndDate));
        }
    }

    @Test
    void 작기계획_목록_실제기간_조회() {
        LocalDateTime testStartDate = LocalDateTime.now().minusYears(1);
        LocalDateTime testEndDate = LocalDateTime.now().plusYears(1);

        FindAllCultivationPlanVO vo = FindAllCultivationPlanVO.builder()
                .memberId(memberId)
                .actualStartDate(testStartDate)
                .actualEndDate(testEndDate)
                .build();

        List<FindAllCultivationPlanVO> list = cultivationPlanRepository.findAll(vo);
        for (FindAllCultivationPlanVO plan : list) {
            assertEquals(memberId, plan.getMemberId());
            assertFalse(plan.getActualStartDate().isAfter(testEndDate));
            if (plan.getActualEndDate() != null)
                assertFalse(plan.getActualEndDate().isBefore(testStartDate));
        }
    }

    @Test
    void 작기계획_상세조회() {
        Long planId = runningPlanId;

        FindCultivationPlanDetailVO vo = cultivationPlanRepository.findByMemberIdAndPlanId(memberId, planId);
        assertNotNull(vo);
        assertEquals(planId, vo.getPlanId());
        assertEquals(planName + " 진행", vo.getPlanName());
    }

    @Test
    void 작기계획_등록() {
        CultivationPlan newCultivationPlan = CultivationPlan.builder()
                .greenhouseId(greenhouseId)
                .memberId(memberId)
                .standardId(standardId)
                .planName("테스트 작기계획")
                .planStatus("미진행")
                .plannedStartDate(LocalDateTime.of(2026, 11, 17, 0, 0, 0))
                .plannedEndDate(LocalDateTime.of(2027, 11, 17, 0, 0, 0))
                .build();

        cultivationPlanRepository.addCultivationPlan(newCultivationPlan);

        FindCultivationPlanDetailVO getCultivationPlan = cultivationPlanRepository.findByMemberIdAndPlanId(newCultivationPlan.getMemberId(), newCultivationPlan.getPlanId());
        assertEquals(newCultivationPlan.getPlanName(), getCultivationPlan.getPlanName());
        assertEquals(newCultivationPlan.getPlannedStartDate(), getCultivationPlan.getPlannedStartDate());
    }

    @Test
    void 작기계획_수정() {
        UpdateCultivationPlan updateCultivationPlan = UpdateCultivationPlan.builder()
                .planId(waitingPlanId)
                .memberId(memberId)
                .greenhouseId(greenhouseId)
                .standardId(standardId)
                .planName("테스트 작기계획")
                .plannedStartDate(LocalDateTime.of(2026, 11, 17, 0, 0, 0))
                .plannedEndDate(LocalDateTime.of(2027, 11, 17, 0, 0, 0))
                .build();

        cultivationPlanRepository.updateCultivationPlan(updateCultivationPlan);

        FindCultivationPlanDetailVO getCultivationPlan = cultivationPlanRepository.findByMemberIdAndPlanId(updateCultivationPlan.getMemberId(), updateCultivationPlan.getPlanId());
        assertEquals(updateCultivationPlan.getPlanId(), getCultivationPlan.getPlanId());
        assertEquals(updateCultivationPlan.getPlanName(), getCultivationPlan.getPlanName());
        assertEquals(updateCultivationPlan.getPlannedStartDate(), getCultivationPlan.getPlannedStartDate());
    }

    @Test
    void 작기계획_시작상태_변경() {
        Long memberId = this.memberId;
        Long planId = runningPlanId;
        cultivationPlanRepository.updateCultivationPlanStart(memberId, planId);

        FindCultivationPlanDetailVO getCultivationPlan = cultivationPlanRepository.findByMemberIdAndPlanId(memberId, planId);
        assertEquals(planId, getCultivationPlan.getPlanId());
        assertEquals("진행", getCultivationPlan.getPlanStatus());
        assertNotNull(getCultivationPlan.getActualStartDate());
    }

    @Test
    void 작기계획_종료상태_변경() {
        Long testMemberId = memberId;
        Long testPlanId = runningPlanId;
        String testEndReason = "테스트 종료";

        CultivationPlan endCultivationPlan = CultivationPlan.builder()
                .memberId(testMemberId)
                .planId(testPlanId)
                .endReason(testEndReason)
                .build();

        cultivationPlanRepository.updateCultivationPlanEnd(endCultivationPlan);

        FindCultivationPlanDetailVO getCultivationPlan = cultivationPlanRepository.findByMemberIdAndPlanId(testMemberId, testPlanId);
        assertEquals(testPlanId, getCultivationPlan.getPlanId());
        assertEquals("종료", getCultivationPlan.getPlanStatus());
        assertEquals(testEndReason, getCultivationPlan.getEndReason());
        assertNotNull(getCultivationPlan.getActualStartDate());
    }

    @Test
    void 미진행_작기계획_삭제() {
        Long testMemberId = memberId;
        Long testPlanId = waitingPlanId;

        cultivationPlanRepository.deleteCultivationPlan(testMemberId, testPlanId);
        FindCultivationPlanDetailVO getCultivationPlan = cultivationPlanRepository.findDeletedByMemberIdAndPlanId(testMemberId, testPlanId);
        assertEquals(testPlanId, getCultivationPlan.getPlanId());
        assertEquals("미진행", getCultivationPlan.getPlanStatus());
        assertNotNull(getCultivationPlan.getDeletedAt());
    }
}
