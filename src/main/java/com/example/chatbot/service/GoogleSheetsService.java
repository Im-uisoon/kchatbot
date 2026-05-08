package com.example.chatbot.service;

import org.springframework.stereotype.Service;

import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.BatchUpdateValuesRequest;
import com.google.api.services.sheets.v4.model.ValueRange;
import java.io.IOException;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
@Service
public class GoogleSheetsService {

    @Value("${google.sheet.id}")
    private String spreadsheetId;

    private final Sheets sheetsService;

    public GoogleSheetsService(@Qualifier("sheetsService") Sheets sheetsService) {
        this.sheetsService = sheetsService;
    }

    // 시트 데이터 읽기
    public List<List<Object>> readSheet(String range) throws IOException {
        ValueRange response = sheetsService.spreadsheets().values()
                .get(spreadsheetId, range)
                .execute();
        return response.getValues();
    }

    // 생성된 UUID 등을 시트에 일괄 업데이트 (Batch)
    public void batchUpdateValues(List<ValueRange> updateData) throws IOException {
        BatchUpdateValuesRequest body = new BatchUpdateValuesRequest()
                .setValueInputOption("RAW")
                .setData(updateData);

        sheetsService.spreadsheets().values()
                .batchUpdate(spreadsheetId, body)
                .execute();
    }
}