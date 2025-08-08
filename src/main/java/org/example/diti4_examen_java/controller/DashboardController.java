package org.example.diti4_examen_java.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    @GetMapping({"/", "/dashboard"})
    public String dashboard() {
        return "dashboard";
    }
}
