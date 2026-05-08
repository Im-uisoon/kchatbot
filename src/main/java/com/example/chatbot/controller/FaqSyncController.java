package com.example.chatbot.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import lombok.RequiredArgsConstructor;
import com.example.chatbot.service.FaqSyncService;

@RestController
@RequestMapping("/api/v1/admin") // 관리용 API는 경로를 분리하는 것이 좋습니다.
@RequiredArgsConstructor
public class FaqSyncController {

    private final FaqSyncService faqSyncService;

    /**
     * 구글 시트 -> DB 동기화 API (관리자용)
     */
    @PostMapping("/sync-faq")
public ResponseEntity<String> syncFaq() {
    try {
        System.out.println(">>>> [START] 동기화 API 호출됨");
        faqSyncService.syncGoogleSheetToDb();
        return ResponseEntity.ok("구글 시트 동기화가 성공적으로 완료되었습니다.");
    } catch (Exception e) {
        // 터미널에 에러의 전체 경로(Stack Trace)를 찍습니다.
        // 이걸 봐야 어디서(어떤 클래스, 몇 번째 줄) 에러가 났는지 정확히 압니다.
        e.printStackTrace(); 
        
        System.out.println(">>>> [ERROR TYPE]: " + e.getClass().getName());
        System.out.println(">>>> [ERROR MSG]: " + e.getMessage());
        
        return ResponseEntity.internalServerError()
                .body("동기화 중 오류 발생: " + e.getMessage());
    }
}
}