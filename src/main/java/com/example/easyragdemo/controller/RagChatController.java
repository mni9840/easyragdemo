package com.example.easyragdemo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.easyragdemo.service.Assistant;

import lombok.AllArgsConstructor;

@RestController
@AllArgsConstructor
public class RagChatController {
    private final Assistant assistant;

    @GetMapping("/chat")
    public String chat(String userMessage) {
        return assistant.chat(userMessage);
    }

}
