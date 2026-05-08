package com.example.chatbot.entity;

import com.pgvector.PGvector;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.AccessLevel;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "knowledge_base")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class KnowledgeBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 1. 필터링용 데이터 (SQL WHERE절용)
    private String role;           // 담임, 학부모 등
    private String largeCategory;  // 대분류
    private String middleCategory; // 중분류
    private String smallCategory;  // 소분류

    // 2. 검색 및 결과용 데이터
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;        // 질문 원문

    @Column(columnDefinition = "TEXT", nullable = false)
    private String answerText;     // 답변 원문

    // 3. 시스템 및 분석용 데이터
    @Column(columnDefinition = "vector(768)")
    private float[] embedding; // PGvector 대신 float[] 사용

    private String sheetId;        // 구글 시트 행 고유 ID

    @Column(name = "category_id")
    private String categoryId;     // 카테고리 마스터 테이블 연결용 키

    @Builder.Default
    private Integer hitCount = 0;

    @Builder.Default
    private Boolean isDeleted = false;

    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    // 조회수 증가 편의 메서드
    public void incrementHitCount() {
        this.hitCount++;
    }
    // 1. new KnowledgeBase(sheetId) 에러 해결: 특정 필드를 받는 생성자
    public KnowledgeBase(String sheetId) {
        this.sheetId = sheetId;
        this.hitCount = 0;
        this.isDeleted = false;
        this.updatedAt = LocalDateTime.now();
    }

    // 2. updateData(row) 에러 해결: 시트 데이터를 엔티티에 매핑
    public void updateData(List<Object> row) {
        // A열(0)은 이미 FaqSyncService에서 sheetId로 처리하므로 여기선 B열(1)부터 매핑
        this.largeCategory  = (row.size() > 1) ? row.get(1).toString().trim() : "";
        this.middleCategory = (row.size() > 2) ? row.get(2).toString().trim() : "";
        this.smallCategory  = (row.size() > 3) ? row.get(3).toString().trim() : "";
        
        // E열(4): 사용자 역할 (학부모, 학생 태그 데이터)
        this.role           = (row.size() > 4) ? row.get(4).toString().trim() : "";
        
        // F열(5): 질문 (임베딩의 핵심 데이터)
        this.content        = (row.size() > 5) ? row.get(5).toString().trim() : "";
        
        // G열(6) 또는 I열(8): 답변
        // 시트 구성상 '답변'이 I열(8)에 있다면 row.get(8)로 수정하세요.
        this.answerText     = (row.size() > 6) ? row.get(6).toString().trim() : "";
        
        this.updatedAt = LocalDateTime.now();
    }
    public void setEmbedding(float[] vector) {
        this.embedding = vector;
    }
}