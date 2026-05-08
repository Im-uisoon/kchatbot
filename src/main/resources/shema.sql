// 1. 사용자 식별 관리
Table users {
  id integer [primary key, increment]
  location varchar [note: '지역명 (예: 서울, 부산)']
  school_id varchar [note: '소속 학교']
  username varchar [note: '사용자명']
  created_at timestamp [default: `now()`]
}

// 2. 카테고리 마스터 (계층 구조 관리용)
Table categories {
  id varchar [primary key, note: '카테고리 코드']
  name varchar [not null, note: '카테고리명']
  level integer [note: '1: 대분류, 2: 중분류, 3: 소분류']
  parent_id varchar [ref: > categories.id, note: '상위 카테고리']
  is_deleted boolean [default: false]
}

// 3. 지식 베이스 (핵심 벡터 저장소 - 수정본)
Table knowledge_base {
  id integer [primary key, increment]
  
  // [필터링용] 시트의 분류 데이터 직접 저장 (역할 + 대/중/소)
  role varchar [note: '사용자 역할 (담임, 학부모 등)']
  large_category varchar [note: '대분류 명칭']
  middle_category varchar [note: '중분류 명칭']
  small_category varchar [note: '소분류 명칭']
  
  // [검색 및 출력용] 질문과 답변
  content text [not null, note: '질문 내용 (임베딩 대상)']
  answer_text text [not null, note: '실제 답변 내용']
  
  // [시스템용] 벡터 및 시트 연결
  embedding vector(768) [note: '질문의 벡터값']
  source_row varchar [note: '구글 시트 행 고유 ID 또는 번호']
  category_id varchar [ref: > categories.id, note: '소분류 카테고리 마스터 연결']
  
  hit_count integer [default: 0]
  is_deleted boolean [default: false]
  updated_at timestamp [default: `now()`]
}

// 4. 전체 채팅 로그
Table chat_logs {
  id integer [primary key, increment]
  user_id integer [ref: > users.id]
  category_id varchar [ref: > categories.id]
  category_name_snapshot varchar
  query_text text [not null]
  bot_response text
  similarity_score float
  is_success boolean [default: false]
  is_ai_generated boolean
  is_resolved boolean [default: true]
  knowledge_base_id integer [ref: > knowledge_base.id]
  created_at timestamp [default: `now()`]
}

// 5. 미해결 질문 통계
Table unresolved_queries {
  id integer [primary key, increment]
  category_id varchar [ref: > categories.id]
  raw_query text [unique]
  hit_count integer [default: 1]
  last_occurred_at timestamp [default: `now()`]
}

// 6. 사용자 건의사항
Table suggestions {
  id integer [primary key, increment]
  user_id integer [ref: > users.id]
  category varchar
  content text [not null]
  created_at timestamp [default: `now()`]
}