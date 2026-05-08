package com.example.chatbot.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.AccessLevel;
import java.time.LocalDateTime;

@Entity
@Table(name = "unresolved_queries")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class UnresolvedQuery {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String categoryId;

    @Column(unique = true)
    private String rawQuery; // 실패한 질문 원문

    @Builder.Default
    private Integer hitCount = 1; // 동일 질문 누적 횟수

    @Builder.Default
    private LocalDateTime lastOccurredAt = LocalDateTime.now();

    // 동일 질문 발생 시 카운트 증가 로직
    public void incrementHit() {
        this.hitCount++;
        this.lastOccurredAt = LocalDateTime.now();
    }
}