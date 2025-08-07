package org.example.controller;

import org.example.service.ImmeubleService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {
    private final ImmeubleService immeubleService;

    public PageController(ImmeubleService immeubleService) {
        this.immeubleService = immeubleService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/immeubles")
    public String immeubles(Model model) {
        model.addAttribute("immeubles", immeubleService.findAll(PageRequest.of(0, 20)).getContent());
        return "immeubles";
    }
}
