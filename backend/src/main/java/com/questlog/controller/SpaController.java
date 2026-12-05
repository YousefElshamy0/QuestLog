package com.questlog.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * When the Angular app is bundled into the jar, refreshing a page such as /tasks
 * must return index.html so the Angular router can handle the URL.
 */
@Controller
public class SpaController {

    @GetMapping({"/login", "/tasks", "/tasks/**"})
    public String forwardToAngular() {
        return "forward:/index.html";
    }
}
