package kr.swdl.modooonsil.cultivation.diary.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class CultivationDiaryController {
    @GetMapping("/cultivation-diaries")
    public String list() {
        return "forward:/cultivation/diary/cultivationDiaryList.html";
    }

    @GetMapping("/cultivation-diaries/new")
    public String createForm() {
        return "forward:/cultivation/diary/cultivationDiaryForm.html";
    }

    @GetMapping("/cultivation-diaries/{diaryId}")
    public String detail(@PathVariable Long diaryId) {
        return "forward:/cultivation/diary/cultivationDiaryDetail.html";
    }

    @GetMapping("/cultivation-diaries/{diaryId}/edit")
    public String editForm(@PathVariable Long diaryId) {
        return "forward:/cultivation/diary/cultivationDiaryForm.html";
    }
}
