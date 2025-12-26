package com.example.examsystem.controller;

import com.example.examsystem.dto.SubmitRequest;
import com.example.examsystem.entity.Question;
import com.example.examsystem.entity.Test;
import com.example.examsystem.service.PdfParserService;
import com.example.examsystem.service.TestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TestController {

    private final TestService testService;
    private final PdfParserService pdfParserService;

    // ================================
    // Mövcud endpointlər (sənin kodun)
    // ================================

    @GetMapping("/tests")
    public ResponseEntity<?> getTests() {
        return ResponseEntity.ok(testService.getAllTests());
    }

    @GetMapping("/tests/{id}")
    public ResponseEntity<?> getTestById(@PathVariable Long id) {
        return ResponseEntity.ok(testService.getTestById(id));
    }

    @GetMapping("/tests/{id}/questions")
    public ResponseEntity<?> getQuestions(
            @PathVariable Long id,
            @RequestParam(required = false) Integer from,
            @RequestParam(required = false) Integer to
    ) {
        return ResponseEntity.ok(testService.getQuestions(id, from, to));
    }

    @GetMapping("/questions/{id}/correct")
    public ResponseEntity<?> getCorrectOption(@PathVariable Long id) {
        return ResponseEntity.ok(testService.getCorrectOption(id));
    }

    @PostMapping("/tests/{id}/submit")
    public ResponseEntity<?> submit(
            @PathVariable Long id,
            @RequestBody SubmitRequest request
    ) {
        return ResponseEntity.ok(testService.calculateResult(id, request));
    }

    @DeleteMapping("/test/delete/{id}")
    public ResponseEntity<?> deleteTest(@PathVariable Long id) {
        testService.deleteTest(id);
        return ResponseEntity.ok("Test " + id + " silindi");
    }


    // ==========================================
    // 📌 YENİ: PDF Yüklə və Test yarat
    // ==========================================
    @PostMapping("/tests/upload")
    public ResponseEntity<?> uploadPdf(@RequestParam("file") MultipartFile file) {

        // 1) PDF-dən sualları parse et
        List<Question> questions = pdfParserService.parse(file);

        if (questions.isEmpty()) {
            return ResponseEntity.badRequest().body("PDF-dən sual tapılmadı");
        }

        // 2) Yeni test yarat
        Test test = testService.createNewTest(file.getOriginalFilename());

        // 3) Sualları testə yaz
        testService.saveQuestions(test.getId(), questions);

        return ResponseEntity.ok(test);
    }



}
