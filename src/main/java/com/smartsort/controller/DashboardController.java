package com.smartsort.controller;

import com.smartsort.repository.FileHistoryRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final FileHistoryRepository fileHistoryRepository;
    private final com.smartsort.service.FileOrganizerService fileOrganizerService;

    public DashboardController(FileHistoryRepository fileHistoryRepository,
            com.smartsort.service.FileOrganizerService fileOrganizerService) {
        this.fileHistoryRepository = fileHistoryRepository;
        this.fileOrganizerService = fileOrganizerService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("history", fileHistoryRepository.findTop10ByOrderByProcessedAtDesc());
        return "dashboard";
    }

    @org.springframework.web.bind.annotation.PostMapping("/process-existing")
    public String processExistingFiles(
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        fileOrganizerService.processExistingFiles();
        redirectAttributes.addFlashAttribute("message", "Started processing existing files.");
        return "redirect:/";
    }
}
