package com.example.chatbot.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FaqResponseDto {
    private String question;
    private String answer;
    private String imageUrl;
}
