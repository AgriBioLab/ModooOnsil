package kr.swdl.modooonsil.cultivation.plan.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cultivation-plans")
public class CultivationPlanController {
    @GetMapping
    public String list() {
        return "forward:/cultivation/plan/cultivationPlanList.html";
    }

    @GetMapping("/new")
    public String create() {
        return "forward:/cultivation/plan/cultivationPlanList.html";
    }

    @GetMapping("/{planId}")
    public String detail(@PathVariable Long planId) {
        return "forward:/cultivation/plan/cultivationPlanList.html";
    }

    @GetMapping("/{planId}/edit")
    public String edit(@PathVariable Long planId) {
        return "forward:/cultivation/plan/cultivationPlanList.html";
    }
}
