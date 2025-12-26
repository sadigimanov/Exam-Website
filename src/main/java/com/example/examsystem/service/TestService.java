package com.example.examsystem.service;

import com.example.examsystem.dto.SubmitRequest;
import com.example.examsystem.entity.Option;
import com.example.examsystem.entity.Question;
import com.example.examsystem.entity.Test;
import com.example.examsystem.repository.OptionRepository;
import com.example.examsystem.repository.QuestionRepository;
import com.example.examsystem.repository.TestRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TestService {

    private final TestRepository testRepository;
    private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;
    private final PdfParserService pdfParserService;

    // =====================================
    // 📌 YENİ: PDF-dən Test yarat
    // =====================================
    public Test createTestFromPdf(MultipartFile file, String title) {

        // 1️⃣ PDF-i parse edirik → suallar alınır
        List<Question> parsedQuestions = pdfParserService.parse(file);

        // 2️⃣ Test obyektini yaradırıq
        Test test = new Test();
        test.setTitle(title);
        test = testRepository.save(test);

        // 3️⃣ Parse olunmuş sualları testə əlavə edirik
        for (Question q : parsedQuestions) {

            q.setTest(test);
            Question savedQuestion = questionRepository.save(q);

            for (Option option : q.getOptions()) {
                option.setQuestion(savedQuestion);
                optionRepository.save(option);
            }
        }

        return test;
    }


    // =============================== EXISTING CODE ===============================

    public Test createNewTest(String title) {
        Test test = new Test();
        test.setTitle(title);
        return testRepository.save(test);
    }

    public void saveQuestions(Long testId, List<Question> questions) {

        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new RuntimeException("Test not found"));

        for (Question q : questions) {
            q.setTest(test);
            Question savedQuestion = questionRepository.save(q);

            for (Option opt : q.getOptions()) {
                opt.setQuestion(savedQuestion);
                optionRepository.save(opt);
            }
        }
    }

    public @Nullable Object getAllTests() {
        return testRepository.findAll();
    }

    public Test getTestById(Long id) {
        return testRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test tapılmadı: " + id));
    }

    public @Nullable Object getQuestions(Long testId, Integer from, Integer to) {
        List<Question> all = questionRepository.findByTestId(testId);

        if (from != null && to != null) {
            int start = Math.max(0, from - 1);
            int end = Math.min(all.size(), to);
            return all.subList(start, end);
        }

        return all;
    }

    public @Nullable Object getCorrectOption(Long questionId) {
        List<Option> options = optionRepository.findByQuestionId(questionId);

        return options.stream()
                .filter(Option::isCorrect)
                .findFirst()
                .orElseThrow()
                .getId();
    }

    public Map<String, Integer> calculateResult(Long testId, SubmitRequest req) {

        int correct = 0;

        for (SubmitRequest.AnswerDTO ans : req.getAnswers()) {

            List<Option> options = optionRepository.findByQuestionId(ans.getQuestionId());

            boolean isCorrect = options.stream()
                    .anyMatch(o -> o.getId().equals(ans.getOptionId()) && o.isCorrect());

            if (isCorrect) correct++;
        }

        int total = req.getAnswers().size();
        int wrong = total - correct;

        Map<String, Integer> map = new HashMap<>();
        map.put("total", total);
        map.put("correct", correct);
        map.put("wrong", wrong);

        return map;
    }

    public void deleteTest(Long id) {
        if (!testRepository.existsById(id)) {
            throw new RuntimeException("Test tapılmadı: " + id);
        }

        testRepository.deleteById(id);
    }

}
