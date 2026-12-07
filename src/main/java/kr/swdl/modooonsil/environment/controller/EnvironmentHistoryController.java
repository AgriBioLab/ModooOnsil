package kr.swdl.modooonsil.environment.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 온실 환경변화 화면 라우팅을 담당하는 MVC 컨트롤러.
 */
@Controller
public class EnvironmentHistoryController {

    @GetMapping({"/greenhouses/environments", "/environments"})
    public String environmentChangeList() {
        return "forward:/greenhouse/environmentChangeList.html";
    }
}
