package com.example.chatbot.entity;

import java.util.Arrays;

/**
 * 시트 D열(사용자 역할)과 매칭. 한글 표기는 {@link #getKoreanLabel()}, 시트 셀 파싱은 {@link #fromSheetValue(String)}.
 */
public enum UserRole {

	CLASS_TEACHER("담임교사"),
	SUBJECT_TEACHER("교과목교사"),
	STUDENT("학생"),
	PARENT("학부모"),
	SUPPORT_TEACHER("학습지원담당교원");

	private final String koreanLabel;

	UserRole(String koreanLabel) {
		this.koreanLabel = koreanLabel;
	}

	public String getKoreanLabel() {
		return koreanLabel;
	}

	/**
	 * 시트 값이 {@code CLASS_TEACHER} 같은 enum 이름이거나, {@code 담임교사} 같은 한글 라벨일 때 변환.
	 */
	public static UserRole fromSheetValue(String raw) {
		if (raw == null || raw.isBlank()) {
			throw new IllegalArgumentException("사용자 역할 값이 비어 있습니다.");
		}
		String t = raw.trim();
		try {
			return UserRole.valueOf(t);
		} catch (IllegalArgumentException ignored) {
			return Arrays.stream(values())
				.filter(r -> r.koreanLabel.equals(t))
				.findFirst()
				.orElseThrow(() -> new IllegalArgumentException("알 수 없는 사용자 역할: " + t));
		}
	}
}
