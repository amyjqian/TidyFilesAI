package com.smartsort.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SettingsController {

    @Value("${tidyfiles.source-directory}")
    private String sourceDirectory;

    @Value("${tidyfiles.target-directory-base}")
    private String targetDirectoryBase;

    @GetMapping("/settings")
    public String settings(Model model) {
        model.addAttribute("sourceDirectory", sourceDirectory);
        model.addAttribute("targetDirectoryBase", targetDirectoryBase);
        return "settings";
    }

    @PostMapping("/settings")
    public String updateSettings(@RequestParam("targetDirectoryBase") String newTargetDirectory, Model model) {
        // In a real app, we would update the service and persist this change.
        // For this demo, we'll just update the local field (which won't affect the
        // service since it uses its own @Value)
        // To make it real, we'd need a central ConfigurationService using
        // @ConfigurationProperties

        // TODO: Implement actual configuration update logic
        this.targetDirectoryBase = newTargetDirectory;

        model.addAttribute("sourceDirectory", sourceDirectory);
        model.addAttribute("targetDirectoryBase", targetDirectoryBase);
        model.addAttribute("message", "Settings updated (InMemory only for demo)");

        return "settings";
    }
}
