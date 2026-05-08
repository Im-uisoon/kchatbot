# 국가기초학력지원포털 FAQ 챗봇 Backend

공공 교육 포털 환경에 맞춘 **FAQ + RAG + LLM 기반 챗봇 백엔드 서버**입니다.

반복 문의 자동화, 상담 품질 표준화, 운영 데이터 축적을 목표로 설계되었습니다.

---

## Overview

이 프로젝트는 단순한 생성형 AI 챗봇이 아닙니다.

다음 4가지 방식을 결합하여 **정확성, 비용 효율성, 운영 안정성**을 확보했습니다.

- **FAQ 기반 정형 응답**
- **RAG 기반 유사도 검색**
- **LLM 기반 자연어 응답 생성**
- **Top-N 추천 질문 제공**

### 핵심 목표

- 빠르고 정확한 FAQ 응답
- 상담 업무 자동화
- 운영 로그 기반 지속적 개선
- 공공 서비스 환경에 적합한 보안 구조

---

## Architecture

```text
User Request
    │
    ▼
Input Validation
(민감정보 / 부적합 질문 필터링)
    │
    ▼
FAQ Cache Lookup
    │
 ┌──┴──────────────┐
 │ hit             │ miss
 ▼                 ▼
FAQ Response    Vector Search (pgvector)
                    │
                    ▼
              Context Retrieval
                    │
                    ▼
               LLM Response
                    │
                    ▼
          Top-N Similar Questions
                    │
                    ▼
                Response