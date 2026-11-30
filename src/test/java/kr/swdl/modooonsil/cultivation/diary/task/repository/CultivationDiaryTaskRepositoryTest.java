package kr.swdl.modooonsil.cultivation.diary.task.repository;

import kr.swdl.modooonsil.TestFixtures;
import kr.swdl.modooonsil.cultivation.diary.domain.CultivationDiary;
import kr.swdl.modooonsil.cultivation.diary.repository.CultivationDiaryRepository;
import kr.swdl.modooonsil.cultivation.diary.task.domain.CultivationDiaryTask;
import kr.swdl.modooonsil.cultivation.plan.domain.vo.CultivationPlan;
import kr.swdl.modooonsil.cultivation.plan.repository.CultivationPlanRepository;
import kr.swdl.modooonsil.greenhouse.repository.GreenhouseRepository;
import kr.swdl.modooonsil.member.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class CultivationDiaryTaskRepositoryTest {
    @Autowired private CultivationDiaryTaskRepository taskRepository;
    @Autowired private CultivationDiaryRepository diaryRepository;
    @Autowired private CultivationPlanRepository planRepository;
    @Autowired private MemberRepository memberRepository;
    @Autowired private GreenhouseRepository greenhouseRepository;
    @Autowired private JdbcTemplate jdbcTemplate;

    private Long memberId;
    private Long diaryId;

    @BeforeEach
    void setUp() {
        memberId = TestFixtures.createMember(memberRepository);
        Long greenhouseId = TestFixtures.createGreenhouse(greenhouseRepository, memberId, "일지 작업 테스트 온실");
        Long standardId = jdbcTemplate.queryForObject(
                "SELECT standard_id FROM crop_stage_standard ORDER BY standard_id LIMIT 1", Long.class);
        CultivationPlan plan = CultivationPlan.builder()
                .memberId(memberId).greenhouseId(greenhouseId).standardId(standardId)
                .planName("일지 작업 테스트 작기")
                .plannedStartDate(LocalDateTime.of(2026, 10, 1, 0, 0))
                .plannedEndDate(LocalDateTime.of(2027, 1, 1, 0, 0)).build();
        planRepository.addCultivationPlan(plan);
        CultivationDiary diary = CultivationDiary.builder()
                .planId(plan.getPlanId()).workedAt(LocalDateTime.of(2026, 10, 2, 0, 0))
                .growthStage("영양생장기").build();
        diaryRepository.addDiary(memberId, diary);
        diaryId = diary.getDiaryId();
        taskRepository.addTasks(diaryId, List.of(task("오전 관수", 9, "미완료"), task("잎 상태 확인", 11, "완료")));
    }

    @Test
    void 재배일지_작업_일괄_등록() {
        int beforeCount = findTasks().size();
        List<CultivationDiaryTask> added = List.of(task("오후 관수", 14, "완료"), task("배지 점검", 16, "미완료"));

        taskRepository.addTasks(diaryId, added);

        assertThat(findTasks()).hasSize(beforeCount + 2)
                .extracting(CultivationDiaryTask::getTaskName)
                .contains("오후 관수", "배지 점검");
    }

    @Test
    void 재배일지_작업_일괄_수정() {
        List<CultivationDiaryTask> existing = findTasks();
        CultivationDiaryTask first = existing.get(0);
        CultivationDiaryTask second = existing.get(1);
        first.setTaskName("수정된 오전 관수");
        first.setTaskType("관수");
        first.setTaskTime(LocalDateTime.of(2026, 10, 2, 9, 30));
        first.setTaskStatus("완료");
        first.setTaskContent("수정된 내용 1");
        second.setTaskName("수정된 잎 점검");
        second.setTaskType("생육 관리");
        second.setTaskTime(LocalDateTime.of(2026, 10, 2, 10, 30));
        second.setTaskStatus("미완료");
        second.setTaskContent("수정된 내용 2");

        taskRepository.updateTasks(memberId, diaryId, List.of(first, second));

        assertThat(findTasks()).extracting(CultivationDiaryTask::getTaskId, CultivationDiaryTask::getTaskName,
                        CultivationDiaryTask::getTaskType, CultivationDiaryTask::getTaskTime,
                        CultivationDiaryTask::getTaskStatus, CultivationDiaryTask::getTaskContent)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(first.getTaskId(), first.getTaskName(), first.getTaskType(),
                                first.getTaskTime(), first.getTaskStatus(), first.getTaskContent()),
                        org.assertj.core.groups.Tuple.tuple(second.getTaskId(), second.getTaskName(), second.getTaskType(),
                                second.getTaskTime(), second.getTaskStatus(), second.getTaskContent()));
        assertThat(findTasks()).allSatisfy(task -> assertThat(task.getUpdatedAt()).isNotNull());
    }

    @Test
    void 일지_작업목록을_시간순_조회() {
        assertThat(findTasks()).hasSize(2)
                .isSortedAccordingTo(Comparator.comparing(CultivationDiaryTask::getTaskTime)
                        .thenComparing(CultivationDiaryTask::getTaskId));
    }

    @Test
    void 재배일지_작업을_일괄_삭제한다() {
        List<Long> taskIds = findTasks().stream().map(CultivationDiaryTask::getTaskId).toList();

        taskRepository.deleteTasks(memberId, diaryId, taskIds.subList(0, 1));

        assertThat(findTasks()).hasSize(1)
                .noneSatisfy(task -> assertThat(task.getTaskId()).isEqualTo(taskIds.get(0)));
    }

    private List<CultivationDiaryTask> findTasks() {
        return taskRepository.findAllByDiaryId(memberId, diaryId);
    }

    private CultivationDiaryTask task(String name, int hour, String status) {
        return CultivationDiaryTask.builder().taskName(name).taskType("생육 관리")
                .taskTime(LocalDateTime.of(2026, 10, 2, hour, 0)).taskStatus(status)
                .taskContent(name + " 설명").build();
    }
}
