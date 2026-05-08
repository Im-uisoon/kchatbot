package com.example.chatbot.entity;

/**
 * FAQ_raw data 시트 열 정의 (A~I). {@link #columnIndex}는 0 기반( A열 = 0 ).
 */
public enum FaqSheetColumn {

	MAJOR_CATEGORY(0, "대분류"),
	MIDDLE_CATEGORY(1, "중분류"),
	MINOR_CATEGORY(2, "소분류"),
	USER_ROLE(3, "사용자 역할"),
	QUESTION(4, "질문"),
	ANSWER(5, "답변"),
	ANSWER_DATE(6, "답변 일자"),
	REVISED_ANSWER(7, "수정답변"),
	REMARKS(8, "비고");

	private final int columnIndex;
	private final String koreanHeader;

	FaqSheetColumn(int columnIndex, String koreanHeader) {
		this.columnIndex = columnIndex;
		this.koreanHeader = koreanHeader;
	}

	public int getColumnIndex() {
		return columnIndex;
	}

	/** 시트 1행(또는 헤더 행)에 표시되는 한글 열 이름 */
	public String getKoreanHeader() {
		return koreanHeader;
	}
}
