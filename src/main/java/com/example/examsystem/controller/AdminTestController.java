package com.example.examsystem.controller;

import com.example.examsystem.entity.Question;
import com.example.examsystem.entity.Test;
import com.example.examsystem.service.TestService;
import com.example.examsystem.service.PdfParserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminTestController {

    private final TestService testService;
    private final PdfParserService pdfParserService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadPdf(@RequestParam("file") MultipartFile[] files) {

        List<Long> testIds = new ArrayList<>();

        for (MultipartFile file : files) {

            Test test = testService.createNewTest(file.getOriginalFilename());

            List<Question> questions = pdfParserService.parse(file);

            testService.saveQuestions(test.getId(), questions);

            testIds.add(test.getId());
        }

        return ResponseEntity.ok("Created tests: " + testIds);
    }
}
