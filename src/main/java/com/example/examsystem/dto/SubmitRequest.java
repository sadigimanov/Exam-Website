package com.example.examsystem.dto;

import lombok.Data;

import java.util.List;

@Data
public class SubmitRequest {
    private List<AnswerDTO> answers;

    @Data
    public static class AnswerDTO {
        private Long questionId;
        private Long optionId;
    }
}
