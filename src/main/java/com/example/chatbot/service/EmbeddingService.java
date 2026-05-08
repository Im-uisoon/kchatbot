package com.example.chatbot.service;

import com.google.genai.Client;
import com.google.genai.types.EmbedContentResponse;
import com.google.genai.types.Model;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmbeddingService {

    private final Client client;
    private final String model;

    public EmbeddingService(
            @Value("${spring.ai.google.genai.api-key}") String apiKey,
            @Value("${spring.ai.google.genai.embedding.options.model}") String model) {
        
        this.client = Client.builder()
                .apiKey(apiKey)
                .build();
        this.model = model;

        System.out.println("====================================================");
        System.out.println(">>>> [CHECK] 현재 설정된 모델명: " + this.model);
        System.out.println("====================================================");
    }

    public float[] getEmbedding(String text) {
        // [중요] 호출 직전 로그
        System.out.println(">>>> [CALL] 임베딩 요청 모델: " + model);

        EmbedContentResponse response = client.models.embedContent(
                model, 
                List.of(text), 
                null
        );

        List<Float> values = response.embeddings().get().get(0).values().get();
        
        // [범인 검거] 실제로 구글이 몇 차원을 줬는지 로그를 찍어봅니다.
        System.out.println(">>>> [DEBUG] 구글이 반환한 벡터 차원 수: " + values.size());

        // 만약 DB는 768인데 구글이 3072를 준다면, 여기서 에러가 나기 전에 알 수 있습니다.
        float[] floatArray = new float[values.size()];
        for (int i = 0; i < values.size(); i++) {
            floatArray[i] = values.get(i);
        }

        return floatArray;
    }
}