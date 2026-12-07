package kr.swdl.modooonsil.environment.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 온실 환경 이슈 화면 라우팅을 담당하는 MVC 컨트롤러.
 */
@Controller
public class EnvironmentIssueController {

    @GetMapping({"/greenhouses/environment-issues", "/environment-issues"})
    public String environmentIssueList() {
        return "forward:/greenhouse/environmentIssueList.html";
    }
}
