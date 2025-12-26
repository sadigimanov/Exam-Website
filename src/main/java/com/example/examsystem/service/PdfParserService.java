package com.example.examsystem.service;

import com.example.examsystem.entity.Option;
import com.example.examsystem.entity.Question;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PdfParserService {

    public List<Question> parse(MultipartFile file) {

        try {
            PDDocument document = PDDocument.load(file.getInputStream());
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            document.close();

            System.out.println("====== PDF CONTENT START ======");
            System.out.println(text);
            System.out.println("====== PDF CONTENT END ========");

            // BURASI VACİBDİR → sualları çıxarırıq
            return extractQuestions(text);

        } catch (IOException e) {
            throw new RuntimeException("PDF oxuna bilmədi: " + e.getMessage());
        }
    }

    private List<Question> extractQuestions(String text) {

        List<Question> questions = new ArrayList<>();

        String[] lines = text.split("\n");

        Question current = null;
        List<Option> currentOptions = new ArrayList<>();

        for (String line : lines) {
            line = line.trim();

            // SUAL BAŞLANĞICI: "700." kimi
            if (line.matches("^\\d+\\..*")) {

                // köhnə sual varsa, onu saxla
                if (current != null) {
                    current.setOptions(currentOptions);
                    questions.add(current);
                }

                // yeni sual aç
                current = new Question();
                currentOptions = new ArrayList<>();

                // "700." hissəsini silib sualı alırıq
                String questionText = line.replaceFirst("^\\d+\\.\\s*", "");
                current.setText(questionText);
            }

            // DOĞRU CAVAB: "√ variant"
            else if (
                    line.startsWith("√") ||
                            line.startsWith("✓") ||
                            line.startsWith("✔") ||
                            line.startsWith("") ||
                            line.startsWith("■")
            ) {


                String correctText = line.replaceFirst("√\\s*", "");

                Option opt = new Option();
                opt.setText(correctText);
                opt.setCorrect(true);

                currentOptions.add(opt);
            }

            // DİGƏR VARİANTLAR: "• variant"
            else if (line.startsWith("•")) {

                String optText = line.replaceFirst("•\\s*", "");

                Option opt = new Option();
                opt.setText(optText);
                opt.setCorrect(false);

                currentOptions.add(opt);
            }
        }

        // Sonuncu sualı əlavə edirik
        if (current != null) {
            current.setOptions(currentOptions);
            questions.add(current);
        }

        return questions;
    }

}
