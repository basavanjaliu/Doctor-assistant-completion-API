package com.doctors.assistant.controller;

import com.doctors.assistant.service.DoctorAssistantService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assistant")
public class DoctorAssistantController {

    private final DoctorAssistantService assistantService;

    public DoctorAssistantController(DoctorAssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @PostMapping("/chat")
    public String chat(@RequestBody String message, @RequestParam(required = false, defaultValue = "default-session") String sessionId) {
        return assistantService.chat(sessionId, message);
    }
}