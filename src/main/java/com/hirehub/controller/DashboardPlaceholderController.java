package com.hirehub.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardPlaceholderController {

    @GetMapping({
            "/hiring-manager/dashboard"
    })
    String dashboard() {
        return "dashboard/placeholder";
    }
}
