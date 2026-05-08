package com.example.chatbot.dto;

import com.example.chatbot.entity.UserRole;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class FaqRequestDto {

	/** 비우면 역할 조건 없이 조회 */
	private UserRole role;

	/** 선택 시에만 필터 (null/빈 문자열이면 해당 분류 조건 없음) */
	private String majorCategory;
	private String middleCategory;
	private String minorCategory;

	/** 선택 시에만 필터 — 시트 질문 열에 부분 일치(대소문자 무시). 비우면 질문 조건 없음 */
	private String question;
}
