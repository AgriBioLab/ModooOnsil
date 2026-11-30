package kr.swdl.modooonsil.cultivation.diary.service;

import kr.swdl.modooonsil.cultivation.diary.domain.CultivationDiary;
import kr.swdl.modooonsil.cultivation.diary.domain.DiaryPlan;
import kr.swdl.modooonsil.cultivation.diary.dto.CreateRequest;
import kr.swdl.modooonsil.cultivation.diary.dto.DiaryDetailResponse;
import kr.swdl.modooonsil.cultivation.diary.dto.StageOptionsResponse;
import kr.swdl.modooonsil.cultivation.diary.dto.TaskInput;
import kr.swdl.modooonsil.cultivation.diary.repository.CultivationDiaryRepository;
import kr.swdl.modooonsil.cultivation.diary.task.domain.CultivationDiaryTask;
import kr.swdl.modooonsil.cultivation.plan.domain.vo.CultivationPlan;
import kr.swdl.modooonsil.cultivation.plan.repository.CultivationPlanRepository;
import kr.swdl.modooonsil.common.dto.PageRequest;
import kr.swdl.modooonsil.greenhouse.repository.GreenhouseRepository;
import kr.swdl.modooonsil.member.repository.MemberRepository;
import kr.swdl.modooonsil.TestFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.transaction.TestTransaction;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

@SpringBootTest
@Transactional
class CultivationDiaryServiceTest {
    private long memberId;
    private long otherMemberId;

    @Autowired
    private CultivationDiaryService service;

    @Autowired
    private CultivationPlanRepository plans;

    @Autowired
    private CultivationDiaryRepository diaries;

    @Autowired
    private MemberRepository members;

    @Autowired
    private GreenhouseRepository greenhouses;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long planId;
    private LocalDate workDate;
    private boolean committedFixture;

    @BeforeEach
    void 진행_중인_테스트_작기를_준비한다() {
        cleanUpStaleCommittedFixtures();
        memberId = TestFixtures.createMember(members);
        otherMemberId = TestFixtures.createMember(members);
        workDate = LocalDate.now();
        planId = createActivePlan("재배일지 서비스 테스트 작기");
    }

    private void cleanUpStaleCommittedFixtures() {
        String marker = "통합 테스트용 농장";
        jdbcTemplate.update("DELETE t FROM cultivation_diary_task t " +
                "JOIN cultivation_diary d ON d.diary_id = t.diary_id " +
                "JOIN cultivation_plan p ON p.plan_id = d.plan_id " +
                "JOIN farm_member m ON m.member_id = p.member_id " +
                "WHERE m.farm_description = ? AND LEFT(m.username, 5) = 'test_'", marker);
        jdbcTemplate.update("DELETE d FROM cultivation_diary d " +
                "JOIN cultivation_plan p ON p.plan_id = d.plan_id " +
                "JOIN farm_member m ON m.member_id = p.member_id " +
                "WHERE m.farm_description = ? AND LEFT(m.username, 5) = 'test_'", marker);
        jdbcTemplate.update("DELETE p FROM cultivation_plan p JOIN farm_member m ON m.member_id = p.member_id " +
                "WHERE m.farm_description = ? AND LEFT(m.username, 5) = 'test_'", marker);
        jdbcTemplate.update("DELETE g FROM greenhouse g JOIN farm_member m ON m.member_id = g.member_id " +
                "WHERE m.farm_description = ? AND LEFT(m.username, 5) = 'test_'", marker);
        jdbcTemplate.update("DELETE FROM farm_member WHERE farm_description = ? AND LEFT(username, 5) = 'test_'", marker);
    }

    @Test
    void 단계_변경_사유와_작업을_함께_등록한다() {
        StageOptionsResponse options = service.stageOptions(memberId, planId, workDate);
        assertThat(options.getCurrentStage()).isEqualTo("영양생장기");
        assertThat(options.getNextStage()).isEqualTo("꽃눈유도기");
        assertThat(options.isDuplicate()).isFalse();

        Long diaryId = service.create(memberId, new CreateRequest(planId, workDate,
                "꽃눈유도기", " 꽃눈 관찰 ", List.of(task(null, "관수 작업", 9))));

        DiaryDetailResponse saved = service.findDetail(memberId, diaryId);
        assertThat(saved.getDiary().getWorkedAt()).isEqualTo(workDate.atStartOfDay());
        assertThat(saved.getDiary().getGrowthStage()).isEqualTo("꽃눈유도기");
        assertThat(saved.getDiary().getStageChangeReason()).isEqualTo("꽃눈 관찰");
        assertThat(saved.getTasks()).extracting(CultivationDiaryTask::getTaskName, CultivationDiaryTask::getTaskTime)
                .containsExactly(tuple("관수 작업", workDate.atTime(9, 30)));
    }

    @Test
    void 같은_작기의_같은_날짜에_일지를_두_번_등록할_수_없다() {
        CreateRequest request = new CreateRequest(planId, workDate, "영양생장기", null, List.of());
        Long diaryId = service.create(memberId, request);

        assertThatThrownBy(() -> service.create(memberId, request))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));

        assertThat(service.findAll(memberId, "재배일지 서비스 테스트 작기", null, null, workDate, null))
                .hasSize(1);
        assertThat(service.findDetail(memberId, diaryId).getTasks()).isEmpty();
        assertThat(service.stageOptions(memberId, planId, workDate).isDuplicate()).isTrue();
    }

    @Test
    void 재배일지_목록을_페이지로_조회한다() {
        Long secondPlanId = createActivePlan("페이지 테스트 두 번째 작기");
        Long thirdPlanId = createActivePlan("페이지 테스트 세 번째 작기");
        service.create(memberId, new CreateRequest(planId, workDate, "영양생장기", null, List.of()));
        service.create(memberId, new CreateRequest(secondPlanId, workDate, "영양생장기", null, List.of()));
        service.create(memberId, new CreateRequest(thirdPlanId, workDate, "영양생장기", null, List.of()));

        var firstPage = service.findPage(memberId, null, null, null, workDate, null, new PageRequest(1, 2));
        var secondPage = service.findPage(memberId, null, null, null, workDate, null, new PageRequest(2, 2));

        assertThat(firstPage.getTotal()).isEqualTo(3);
        assertThat(firstPage.getTotalPages()).isEqualTo(2);
        assertThat(firstPage.getItems()).hasSize(2);
        assertThat(secondPage.getPage()).isEqualTo(2);
        assertThat(secondPage.getItems()).hasSize(1);
        assertThat(firstPage.getItems()).extracting(row -> row.getDiaryId())
                .doesNotContain(secondPage.getItems().getFirst().getDiaryId());
    }

    @Test
    void 작기_시작일_이전이나_미래의_작업일은_단계_조회에서_거절한다() {
        assertThatThrownBy(() -> service.stageOptions(memberId, planId, workDate.minusDays(1)))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
        assertThatThrownBy(() -> service.stageOptions(memberId, planId, workDate.plusDays(1)))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
        assertThatThrownBy(() -> service.stageOptions(otherMemberId, planId, workDate))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void 빈_작업명은_재배일지에_등록할_수_없다() {
        TaskInput invalidTask = new TaskInput(null, "  ", "관수", workDate.atTime(9, 30), "완료", "");

        assertThatThrownBy(() -> service.create(memberId,
                new CreateRequest(planId, workDate, "영양생장기", null, List.of(invalidTask))))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    void 허용되지_않은_작업유형과_상태는_재배일지에_등록할_수_없다() {
        TaskInput invalidTask = new TaskInput(null, "작업", "미분류", workDate.atTime(9, 30), "대기", "");

        assertThatThrownBy(() -> service.create(memberId,
                new CreateRequest(planId, workDate, "영양생장기", null, List.of(invalidTask))))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    void 이후_일지가_있으면_과거_일지에서_단계를_앞당길_수_없다() {
        CultivationDiary laterDiary = CultivationDiary.builder()
                .planId(planId).workedAt(workDate.plusDays(1).atStartOfDay())
                .growthStage("영양생장기").build();
        diaries.addDiary(memberId, laterDiary);

        StageOptionsResponse options = service.stageOptions(memberId, planId, workDate);
        assertThat(options.isDuplicate()).isFalse();
        assertThat(options.getNextStage()).isNull();
        assertThatThrownBy(() -> service.create(memberId, new CreateRequest(planId, workDate,
                "꽃눈유도기", "꽃눈 관찰", List.of())))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
        assertThat(service.stageOptions(memberId, planId, workDate).isDuplicate()).isFalse();
    }

    @Test
    void 수정에서_신규_기존_삭제_작업을_반영한다() {
        Long diaryId = createDiary(List.of(task(null, "기존 작업", 8), task(null, "삭제할 작업", 9)));
        Long existingId = service.findDetail(memberId, diaryId).getTasks().getFirst().getTaskId();

        service.updateTasks(memberId, diaryId,
                List.of(task(existingId, "수정한 작업", 10), task(null, "새 작업", 11)));

        DiaryDetailResponse saved = service.findDetail(memberId, diaryId);
        assertThat(saved.getTasks()).extracting(CultivationDiaryTask::getTaskName)
                .containsExactly("수정한 작업", "새 작업");
        assertThat(saved.getTasks().getFirst().getTaskId()).isEqualTo(existingId);
        assertThat(saved.getDiary().getUpdatedAt()).isAfterOrEqualTo(saved.getDiary().getCreatedAt());
    }

    @Test
    void 다른_일지의_작업_식별자를_수정에_사용할_수_없다() {
        Long diaryId = createDiary(List.of(task(null, "기존 작업", 8)));
        Long otherPlanId = createActivePlan("다른 일지의 작기");
        Long otherDiaryId = service.create(memberId, new CreateRequest(otherPlanId, workDate, "영양생장기", null,
                List.of(task(null, "다른 일지 작업", 9))));
        Long otherTaskId = service.findDetail(memberId, otherDiaryId).getTasks().getFirst().getTaskId();

        assertThatThrownBy(() -> service.updateTasks(memberId, diaryId, List.of(task(otherTaskId, "변경 시도", 9))))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));

        assertThat(service.findDetail(memberId, diaryId).getTasks()).extracting(CultivationDiaryTask::getTaskName)
                .containsExactly("기존 작업");
        assertThat(service.findDetail(memberId, otherDiaryId).getTasks()).extracting(CultivationDiaryTask::getTaskName)
                .containsExactly("다른 일지 작업");
    }

    @Test
    void 소유하지_않은_일지는_조회하거나_삭제할_수_없다() {
        Long diaryId = createDiary(List.of());

        assertThatThrownBy(() -> service.findDetail(otherMemberId, diaryId))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
        assertThatThrownBy(() -> service.delete(otherMemberId, diaryId))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));

        assertThat(service.findDetail(memberId, diaryId).getDiary().getDiaryId()).isEqualTo(diaryId);
    }

    @Test
    void 작업_검증에_실패하면_등록한_일지도_롤백된다() {
        // 테스트 트랜잭션을 끝내고 서비스가 자체 트랜잭션을 시작하도록 한다.
        committedFixture = true;
        TestTransaction.flagForCommit();
        TestTransaction.end();
        Long existingPlanId = planId;
        DiaryPlan existingPlan = service.findActivePlans(memberId).stream()
                .filter(plan -> plan.getPlanId().equals(existingPlanId))
                .findFirst()
                .orElseThrow();
        LocalDate availableDate = existingPlan.getActualStartDate().toLocalDate().datesUntil(workDate.plusDays(1))
                .filter(date -> !diaries.existsOnDate(existingPlanId, date))
                .findFirst()
                .orElseThrow();
        String growthStage = service.stageOptions(memberId, existingPlanId, availableDate).getCurrentStage();
        TaskInput invalidTask = new TaskInput(null, "관수 작업", "관수",
                availableDate.plusDays(1).atTime(9, 30), "완료", "");
        CreateRequest request = new CreateRequest(existingPlanId, availableDate, growthStage, null, List.of(invalidTask));

        assertThatThrownBy(() -> service.create(memberId, request))
                .isInstanceOfSatisfying(ResponseStatusException.class, error -> {
                    assertThat(error.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(error.getReason()).isEqualTo("작업시간이 실제 작업일과 일치하지 않습니다.");
                });

        assertThat(diaries.existsOnDate(existingPlanId, availableDate)).isFalse();
    }

    @AfterEach
    void 커밋한_롤백검증용_테스트데이터를_정리한다() {
        if (!committedFixture) {
            return;
        }
        jdbcTemplate.update("DELETE t FROM cultivation_diary_task t " +
                "JOIN cultivation_diary d ON d.diary_id = t.diary_id " +
                "JOIN cultivation_plan p ON p.plan_id = d.plan_id WHERE p.member_id = ?", memberId);
        jdbcTemplate.update("DELETE d FROM cultivation_diary d " +
                "JOIN cultivation_plan p ON p.plan_id = d.plan_id WHERE p.member_id = ?", memberId);
        jdbcTemplate.update("DELETE FROM cultivation_plan WHERE member_id = ?", memberId);
        jdbcTemplate.update("DELETE FROM greenhouse WHERE member_id = ?", memberId);
        jdbcTemplate.update("DELETE FROM farm_member WHERE member_id = ?", memberId);
        jdbcTemplate.update("DELETE FROM farm_member WHERE member_id = ?", otherMemberId);
    }

    @Test
    void 수정에서_빈_작업_목록을_보내면_기존_작업을_모두_삭제한다() {
        Long diaryId = createDiary(List.of(task(null, "관수 작업", 8), task(null, "두 번째 관수", 9)));

        service.updateTasks(memberId, diaryId, List.of());

        assertThat(service.findDetail(memberId, diaryId).getTasks()).isEmpty();
    }

    @Test
    void 수정에서_작업_목록이_null이면_거절하고_기존_작업을_유지한다() {
        Long diaryId = createDiary(List.of(task(null, "기존 작업", 8)));
        Long taskId = service.findDetail(memberId, diaryId).getTasks().getFirst().getTaskId();

        assertThatThrownBy(() -> service.updateTasks(memberId, diaryId, null))
                .isInstanceOfSatisfying(ResponseStatusException.class, error -> {
                    assertThat(error.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(error.getReason()).isEqualTo("작업 목록을 입력하세요.");
                });

        assertThat(service.findDetail(memberId, diaryId).getTasks())
                .extracting(CultivationDiaryTask::getTaskId, CultivationDiaryTask::getTaskName)
                .containsExactly(tuple(taskId, "기존 작업"));
    }

    private Long createActivePlan(String planName) {
        Long greenhouseId = TestFixtures.createGreenhouse(greenhouses, memberId, "재배일지 서비스 테스트 온실");
        Long standardId = jdbcTemplate.queryForObject(
                "SELECT standard_id FROM crop_stage_standard ORDER BY standard_id LIMIT 1", Long.class);
        CultivationPlan plan = CultivationPlan.builder()
                                              .memberId(memberId).greenhouseId(greenhouseId).standardId(standardId)
                                              .planName(planName)
                                              .plannedStartDate(workDate.atStartOfDay())
                                              .plannedEndDate(workDate.plusMonths(1).atStartOfDay())
                                              .build();
        plans.addCultivationPlan(plan);
        plans.updateCultivationPlanStart(memberId, plan.getPlanId());
        return plan.getPlanId();
    }

    private Long createDiary(List<TaskInput> tasks) {
        return service.create(memberId, new CreateRequest(planId, workDate, "영양생장기", null, tasks));
    }

    private TaskInput task(Long id, String name, int hour) {
        return new TaskInput(id, name, "관수", workDate.atTime(hour, 30), "완료", "");
    }
}
