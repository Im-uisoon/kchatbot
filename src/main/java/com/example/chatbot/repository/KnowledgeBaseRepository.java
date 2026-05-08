package com.example.chatbot.repository;

import com.example.chatbot.entity.KnowledgeBase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KnowledgeBaseRepository extends JpaRepository<KnowledgeBase, Long> {

    // 1. 시트 동기화용: UUID(sheetId)로 기존 데이터 존재 여부 확인
    Optional<KnowledgeBase> findBySheetId(String sheetId);

    // 2. 시트 동기화용: 시트 리스트에 없는 ID들을 일괄 삭제 처리 (Soft Delete)
    @Modifying
    @Query("UPDATE KnowledgeBase k SET k.isDeleted = true, k.updatedAt = CURRENT_TIMESTAMP " +
           "WHERE k.sheetId NOT IN :currentSheetIds AND k.isDeleted = false")
    void updateIsDeletedBySheetIdNotIn(@Param("currentSheetIds") List<String> currentSheetIds);

    // 3. 핵심 검색용: 벡터 유사도 검색 (Cosine Similarity)
    // pgvector의 <=> 연산자(Cosine Distance)를 사용합니다. 
    // 결과값은 거리이므로 1에서 빼주면 유사도가 됩니다.
    @Query(value = "SELECT * FROM knowledge_base k " +
           "WHERE k.is_deleted = false " +
           "AND k.role = :role " +
           "ORDER BY k.embedding <=> CAST(:queryVector AS vector) " +
           "LIMIT :limit", nativeQuery = true)
    List<KnowledgeBase> findSimilarQuestions(
            @Param("queryVector") String queryVector, 
            @Param("role") String role, 
            @Param("limit") int limit);
}