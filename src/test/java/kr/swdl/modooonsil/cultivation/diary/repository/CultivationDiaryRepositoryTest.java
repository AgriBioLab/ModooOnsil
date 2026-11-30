package kr.swdl.modooonsil.cultivation.diary.repository;

import kr.swdl.modooonsil.cultivation.diary.domain.CultivationDiary;
import kr.swdl.modooonsil.cultivation.diary.domain.FindAllCultivationDiaryVO;
import kr.swdl.modooonsil.cultivation.diary.domain.FindCultivationDiaryDetailVO;
import kr.swdl.modooonsil.cultivation.plan.domain.vo.CultivationPlan;
import kr.swdl.modooonsil.cultivation.plan.repository.CultivationPlanRepository;
import kr.swdl.modooonsil.greenhouse.repository.GreenhouseRepository;
import kr.swdl.modooonsil.member.repository.MemberRepository;
import kr.swdl.modooonsil.TestFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class CultivationDiaryRepositoryTest {
    private long memberId;
    private long otherMemberId;
    private long planId;
    private String planName;
    private String greenhouseName;

    @Autowired
    private CultivationDiaryRepository cultivationDiaryRepository;

    @Autowired private MemberRepository memberRepository;
    @Autowired private GreenhouseRepository greenhouseRepository;
    @Autowired private CultivationPlanRepository planRepository;
    @Autowired private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        memberId = TestFixtures.createMember(memberRepository);
        otherMemberId = TestFixtures.createMember(memberRepository);
        planName = "저장소 테스트 작기";
        Long greenhouseId = TestFixtures.createGreenhouse(greenhouseRepository, memberId, "저장소 테스트 온실");
        greenhouseName = greenhouseRepository.findById(memberId, greenhouseId).getGreenhouseName();
        Long standardId = jdbcTemplate.queryForObject(
                "SELECT standard_id FROM crop_stage_standard ORDER BY standard_id LIMIT 1", Long.class);
        CultivationPlan plan = CultivationPlan.builder().memberId(memberId).greenhouseId(greenhouseId)
                .standardId(standardId).planName(planName)
                .plannedStartDate(LocalDateTime.of(2026, 1, 1, 0, 0))
                .plannedEndDate(LocalDateTime.of(2027, 1, 1, 0, 0)).build();
        planRepository.addCultivationPlan(plan);
        planId = plan.getPlanId();
        planRepository.updateCultivationPlanStart(memberId, planId);
        addSampleDiary(LocalDateTime.of(2026, 10, 1, 0, 0), "영양생장기", null);
        addSampleDiary(LocalDateTime.of(2026, 10, 5, 0, 0), "꽃눈유도기", "꽃눈 확인");
        addSampleDiary(LocalDateTime.of(2026, 11, 12, 0, 0), "생식생장기", null);
    }

    private void addSampleDiary(LocalDateTime workedAt, String stage, String reason) {
        cultivationDiaryRepository.addDiary(memberId, CultivationDiary.builder().planId(planId)
                .workedAt(workedAt).growthStage(stage).stageChangeReason(reason).build());
    }

    @Test
    void 등록_가능한_작기를_조회하고_확정된_생육단계를_유지한다() {
        long planId = this.planId;
        LocalDate workedDate = LocalDate.of(2099, 1, 1);
        assertThat(cultivationDiaryRepository.findActivePlans(memberId))
                .anySatisfy(plan -> {
                    assertThat(plan.getPlanId()).isEqualTo(planId);
                    assertThat(plan.getActualStartDate()).isNotNull();
                });
        assertThat(cultivationDiaryRepository.lockActivePlan(memberId, planId)).isEqualTo(planId);
        assertThat(cultivationDiaryRepository.lockActivePlan(otherMemberId, planId)).isNull();

        CultivationDiary diary = CultivationDiary.builder().planId(planId).workedAt(workedDate.atStartOfDay())
                .growthStage("생식생장기").stageChangeReason("생육단계 확인").build();
        cultivationDiaryRepository.addDiary(memberId, diary);
        assertThat(cultivationDiaryRepository.existsOnDate(planId, workedDate)).isTrue();
        assertThat(cultivationDiaryRepository.lockDiary(memberId, diary.getDiaryId())).isEqualTo(diary.getDiaryId());

        cultivationDiaryRepository.deleteDiaryById(memberId, diary.getDiaryId());

        assertThat(cultivationDiaryRepository.existsOnDate(planId, workedDate)).isFalse();
        assertThat(cultivationDiaryRepository.findStageAtDate(planId, workedDate)).isEqualTo("생식생장기");
        assertThat(cultivationDiaryRepository.existsAfterDate(planId, workedDate.minusDays(1))).isTrue();
    }

    @Test
    void 재배일지_등록() {
        CultivationDiary diary = CultivationDiary.builder()
                .planId(planId)
                .workedAt(LocalDateTime.of(2026, 11, 10, 0, 0))
                .growthStage("꽃눈유도기")
                .stageChangeReason("꽃눈 형성을 확인함")
                .build();

        cultivationDiaryRepository.addDiary(memberId, diary);
        assertThat(diary.getDiaryId()).isNotNull();

        FindCultivationDiaryDetailVO saved = cultivationDiaryRepository.findByMemberIdAndDiaryId(memberId, diary.getDiaryId());
        assertThat(saved).isNotNull();
        assertThat(saved.getPlanName()).isEqualTo(planName);
        assertThat(saved.getWorkedAt()).isEqualTo(diary.getWorkedAt());
        assertThat(saved.getGrowthStage()).isEqualTo(diary.getGrowthStage());
        assertThat(saved.getStageChangeReason()).isEqualTo(diary.getStageChangeReason());
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void 재배일지_목록_조회_최신순() {
        assertThat(cultivationDiaryRepository.findAll(memberId, null, null, null, null, null))
                .isNotEmpty()
                .isSortedAccordingTo(Comparator
                        .comparing(kr.swdl.modooonsil.cultivation.diary.domain.FindAllCultivationDiaryVO::getWorkedAt)
                        .thenComparing(kr.swdl.modooonsil.cultivation.diary.domain.FindAllCultivationDiaryVO::getDiaryId)
                        .reversed());
    }

    @Test
    void 작기명과_온실명으로_검색() {
        FindAllCultivationDiaryVO sample = sampleDiary();
        assertThat(cultivationDiaryRepository.findAll(memberId, sample.getPlanName(), null, null, null, null))
                .isNotEmpty().allSatisfy(diary -> assertThat(diary.getPlanName()).isEqualTo(sample.getPlanName()));
        assertThat(cultivationDiaryRepository.findAll(memberId, null, null, null, null, sample.getGreenhouseName()))
                .isNotEmpty().allSatisfy(diary -> assertThat(diary.getGreenhouseName()).isEqualTo(sample.getGreenhouseName()));
    }

    @Test
    void 품목과_품종으로_검색() {
        FindAllCultivationDiaryVO sample = sampleDiary();
        assertThat(cultivationDiaryRepository.findAll(memberId, null, sample.getCropName(), null, null, null))
                .isNotEmpty().allSatisfy(diary -> assertThat(diary.getCropName()).isEqualTo(sample.getCropName()));
        assertThat(cultivationDiaryRepository.findAll(memberId, null, sample.getCropName(), sample.getVarietyName(), null, null))
                .isNotEmpty().allSatisfy(diary -> {
                    assertThat(diary.getCropName()).isEqualTo(sample.getCropName());
                    assertThat(diary.getVarietyName()).isEqualTo(sample.getVarietyName());
                });
    }

    @Test
    void 실제_작업일로_검색() {
        FindAllCultivationDiaryVO sample = sampleDiary();
        LocalDate workedDate = sample.getWorkedAt().toLocalDate();

        assertThat(cultivationDiaryRepository.findAll(memberId, null, null, null, workedDate, null))
                .isNotEmpty().allSatisfy(diary -> assertThat(diary.getWorkedAt().toLocalDate()).isEqualTo(workedDate));
        assertThat(cultivationDiaryRepository.findAll(memberId, sample.getPlanName(), sample.getCropName(), sample.getVarietyName(), workedDate, sample.getGreenhouseName()))
                .isNotEmpty().allSatisfy(diary -> {
                    assertThat(diary.getPlanName()).isEqualTo(sample.getPlanName());
                    assertThat(diary.getCropName()).isEqualTo(sample.getCropName());
                    assertThat(diary.getVarietyName()).isEqualTo(sample.getVarietyName());
                    assertThat(diary.getWorkedAt().toLocalDate()).isEqualTo(workedDate);
                    assertThat(diary.getGreenhouseName()).isEqualTo(sample.getGreenhouseName());
                });
    }

    @Test
    void 다른_회원의_재배일지목록은_조회_불가() {
        FindAllCultivationDiaryVO sample = sampleDiary();
        assertThat(cultivationDiaryRepository.findAll(memberId, sample.getPlanName(), null, null, null, null)).isNotEmpty();
        assertThat(cultivationDiaryRepository.findAll(otherMemberId, sample.getPlanName(), null, null, null, null)).isEmpty();
    }

    @Test
    void 논리_삭제된_일지는_조회와_집계에서_제외() {
        long diaryId = sampleDiary().getDiaryId();
        int beforeCount = cultivationDiaryRepository.findAll(memberId, null, null, null, null, null).size();
        assertThat(cultivationDiaryRepository.findByMemberIdAndDiaryId(memberId, diaryId)).isNotNull();

        cultivationDiaryRepository.deleteDiaryById(memberId, diaryId);

        assertThat(cultivationDiaryRepository.findByMemberIdAndDiaryId(memberId, diaryId)).isNull();
        assertThat(cultivationDiaryRepository.findAll(memberId, null, null, null, null, null))
                .hasSize(beforeCount - 1)
                .noneSatisfy(diary -> assertThat(diary.getDiaryId()).isEqualTo(diaryId));
    }

    @Test
    void 진행_중인_작기의_이름_조회() {
        assertThat(cultivationDiaryRepository.findStartedPlanNames(memberId)).containsExactly(planName);
    }

    @Test
    void 품목_선택지_조회() {
        assertThat(cultivationDiaryRepository.findCropNames()).isNotEmpty().doesNotHaveDuplicates();
    }

    @Test
    void 품종_선택지_조회() {
        assertThat(cultivationDiaryRepository.findVarietyNames(null)).isNotEmpty().doesNotHaveDuplicates();
        assertThat(cultivationDiaryRepository.findVarietyNames("없는 품목")).isEmpty();
    }

    @Test
    void 회원의_온실_선택지_조회() {
        assertThat(cultivationDiaryRepository.findGreenhouseNames(memberId)).containsExactly(greenhouseName);
    }

    @Test
    void 재배일지_기본정보_상세_조회() {
        long diaryId = sampleDiary().getDiaryId();
        FindCultivationDiaryDetailVO detail = cultivationDiaryRepository.findByMemberIdAndDiaryId(memberId, diaryId);
        assertThat(detail).isNotNull();
        assertThat(detail.getDiaryId()).isEqualTo(diaryId);
        assertThat(detail.getPlanName()).isEqualTo(sampleDiary().getPlanName());
        assertThat(cultivationDiaryRepository.findByMemberIdAndDiaryId(otherMemberId, diaryId)).isNull();
    }

    @Test
    void 기준일_이전의_가장_최근_일지의_생육단계_조회() {
        String growthStage = cultivationDiaryRepository.findPreviousDiaryGrowthStage(
                memberId, planId, LocalDate.of(2026, 11, 10));
        assertThat(growthStage).isEqualTo("꽃눈유도기");
    }

    @Test
    void 기준일_이후_가장_가까운_일지의_생육단계_조회() {
        String growthStage = cultivationDiaryRepository.findNextDiaryGrowthStage(
                memberId, planId, LocalDate.of(2026, 10, 2));
        assertThat(growthStage).isEqualTo("꽃눈유도기");
    }

    @Test
    void 기준일_당일_일지만_있으면_다음_생육단계는_조회_불가() {
        assertThat(cultivationDiaryRepository.findNextDiaryGrowthStage(
                memberId, planId, LocalDate.of(2026, 11, 12)))
                .isNull();
    }

    @Test
    void 재배일지_논리_삭제() {
        long diaryId = sampleDiary().getDiaryId();

        assertThat(cultivationDiaryRepository.findByMemberIdAndDiaryId(memberId, diaryId))
                .isNotNull();

        cultivationDiaryRepository.deleteDiaryById(memberId, diaryId);

        assertThat(cultivationDiaryRepository
                .findByMemberIdAndDiaryId(memberId, diaryId))
                .isNull();
    }

    private FindAllCultivationDiaryVO sampleDiary() {
        return cultivationDiaryRepository.findAll(memberId, null, null, null, null, null).get(0);
    }

}
