# ERD PostgreSQL — DB-01
Bản nháp Epic 1, các tên và kiểu cột minh họa sẽ được đối chiếu với CORE-01
erDiagram
direction LR

    users ||..o{ lessons : "đăng"
    users ||..o{ listening_attempts : "thực hiện"
    lessons ||..o{ listening_segments : "gồm các đoạn"
    lessons ||..o{ listening_attempts : "được luyện qua"
    listening_attempts ||--o{ attempt_answers : "lưu câu trả lời"
    listening_segments ||--o{ attempt_answers : "được trả lời trong"
    users ||..o{ vocabulary_cards : "lưu thẻ"
    users ||--o| pets : "có pet"
    users ||--o| study_streaks : "có streak"

    users {
        uuid id PK
        text email
        text role
        text password_hash
    }

    lessons {
        uuid id PK
        uuid created_by FK
        text title
        text youtube_video_id
    }

    listening_segments {
        uuid id PK
        uuid lesson_id FK
        int position
        text transcript
    }

    listening_attempts {
        uuid id PK
        uuid user_id FK
        uuid lesson_id FK
    }

    attempt_answers {
        uuid attempt_id PK, FK
        uuid segment_id PK, FK
        uuid lesson_id FK
        text answer_text
    }

    vocabulary_cards {
        uuid id PK
        uuid user_id FK
        text term
        text meaning
    }

    pets {
        uuid user_id PK, FK
    }

    study_streaks {
        uuid user_id PK, FK
        int shield_count
    }