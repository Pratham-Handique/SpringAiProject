package com.springAi.project.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController()
@RequestMapping("hello motto")
public class DocumentController {

    @PostMapping()
    public ResponseEntity<String> uploaddocuments(){
        return ResponseEntity.ok("say hello ");
    }
}
