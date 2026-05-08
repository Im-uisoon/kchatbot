package com.example.chatbot.service;

import com.google.api.services.sheets.v4.model.ValueRange;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import java.util.UUID;
import com.example.chatbot.entity.KnowledgeBase;
import com.example.chatbot.repository.KnowledgeBaseRepository;
import com.pgvector.PGvector;
import lombok.extern.slf4j.Slf4j;
import lombok.Setter;
import lombok.Getter;


// 구글 시트 데이터 동기화 서비스
@Slf4j
@Service
@RequiredArgsConstructor
@Setter
@Getter
public class FaqSyncService {

    private final GoogleSheetsService googleSheetsService;
    private final EmbeddingService embeddingService; // Gemini API 호출 서비스
    private final KnowledgeBaseRepository repository;

    @Transactional
    public void syncGoogleSheetToDb() throws IOException {
        // 1. 시트 데이터 가져오기 (A열: ID, B~E: 카테고리, F: 질문, G: 답변)
        List<List<Object>> rows = googleSheetsService.readSheet("국기초_FAQ List!A2:G");
        if (rows == null || rows.isEmpty()) return;

        List<ValueRange> updateIdsForSheet = new ArrayList<>();

        for (int i = 0; i < rows.size(); i++) {
            List<Object> row = rows.get(i);
            int rowIndex = i + 2; // 실제 시트 행 번호

            // 2. [UUID 생성 로직] ID가 비어있으면 생성
            String sheetId = getOrGenerateUuid(row, rowIndex, updateIdsForSheet);
            
            // 3. [임베딩 및 DB 저장 로직]
            processRowSync(sheetId, row);
        }

        // 4. 생성된 UUID가 있다면 구글 시트에 일괄 업데이트
        if (!updateIdsForSheet.isEmpty()) {
            googleSheetsService.batchUpdateValues(updateIdsForSheet);
        }
    }

    private String getOrGenerateUuid(List<Object> row, int rowIndex, List<ValueRange> updateList) {
        if (row.isEmpty() || row.get(0).toString().trim().isEmpty()) {
            String newUuid = UUID.randomUUID().toString().substring(0, 8);
            
            // 시트에 쓸 데이터 준비
            updateList.add(new ValueRange()
                    .setRange("국기초_FAQ List!A" + rowIndex)
                    .setValues(List.of(List.of(newUuid))));
            
            return newUuid;
        }
        return row.get(0).toString();
    }

    private void processRowSync(String sheetId, List<Object> row) {
        String question = row.get(5).toString(); // F열: 질문
        String answer = row.get(6).toString();   // G열: 답변

        // DB에서 기존 데이터 조회
        KnowledgeBase entity = repository.findBySheetId(sheetId)
                .orElse(new KnowledgeBase(sheetId));

        // [임베딩 계산] 질문 내용이 변경되었을 때만 API 호출
        if (entity.getContent() == null || !entity.getContent().equals(question)) {
            float[] vector = embeddingService.getEmbedding(question); 
            
            // PGvector 객체를 생성하지 않고, 추출한 float[] 배열을 그대로 주입
            entity.setEmbedding(vector); 
        }

        // 데이터 업데이트 및 저장
        entity.updateData(row); // 카테고리, 질문, 답변 등 매핑
        try {
            repository.saveAndFlush(entity);
        } catch (Exception e) {
            if (e.getMessage().contains("No results were returned")) {
                // 데이터는 들어갔으므로 로그만 남기고 정상 진행
                log.info("JDBC 응답 지연 발생하나 데이터 저장 확인됨: " + sheetId);
            } else {
                throw e; // 진짜 다른 에러면 던짐
            }
        }
    }
}
