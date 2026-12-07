package kr.swdl.modooonsil.greenhouse.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/greenhouses")
public class GreenhouseController {
    @GetMapping
    public String list() {
        return "forward:/greenhouse/greenhouseList.html";
    }

    @GetMapping("/new")
    public String createForm() {
        return "forward:/greenhouse/greenhouseForm.html";
    }

    @GetMapping("/{greenhouseId}")
    public String detail(@PathVariable Long greenhouseId) {
        return "forward:/greenhouse/greenhouseDetail.html";
    }

    @GetMapping("/{greenhouseId}/edit")
    public String editForm(@PathVariable Long greenhouseId) {
        return "forward:/greenhouse/greenhouseForm.html";
    }
}
