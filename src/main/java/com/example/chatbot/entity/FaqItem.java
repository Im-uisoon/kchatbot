package com.example.chatbot.entity;

/**
 * FAQ_raw data 시트 한 행과 대응 (필수 열 A~F). 대/중/소분류 값 자체는 시트 데이터이므로 String으로 둡니다.
 */
public record FaqItem(
	String majorCategory,   // 대분류 (시트 A열) [cite: 57]
	String middleCategory, // 중분류 (시트 B열)
	String minorCategory,  // 소분류 (시트 C열) [cite: 58]
	UserRole role,         // 사용자 역할 (시트 D열) [cite: 38]
	String question,       // 질문 (시트 E열) [cite: 107]
	String answer          // 답변 (시트 F열) [cite: 107]
) {
}
