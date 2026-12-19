# QA-01-QA - Test Cases

- Nguoi phu trach: Thanh Huy
- Branch: test/qa-01-fixtures
- Status: Planned

## 1. Scope

Prepare reusable test fixtures and test scenarios for:
- SRT Parser
- Listening Answer Grading
- DAO and Listening Attempts
- Session and Access Control

All test cases are planned and have not been executed.

## 2. SRT Parser Test Cases

Fixture directory: src/test/resources/srt/

| ID | Fixture | Purpose | Expected Result | Status |
|---|---|---|---|---|
| SRT-01 | valid.srt | Valid SRT with 3 segments | Parse 3 segments with positions 0, 1, 2 | Planned |
| SRT-02 | empty.srt | Empty file | Reject with validation error | Planned |
| SRT-03 | invalid_timestamp.srt | Invalid timestamp format | Reject with validation error | Planned |
| SRT-04 | reversed_timestamp.srt | End time before start time | Reject with validation error | Planned |
| SRT-05 | multiline.srt | Multiline transcript | Parse 2 segments without losing text | Planned |
| SRT-06 | with_bom.srt | UTF-8 BOM | Parse 2 segments successfully | Planned |

### Parser Checklist

- [ ] Parse valid timestamps correctly.
- [ ] Preserve transcript content.
- [ ] Assign segment positions starting from 0.
- [ ] Reject empty files.
- [ ] Reject invalid timestamps.
- [ ] Reject reversed timestamps.
- [ ] Support multiline subtitles.
- [ ] Support UTF-8 BOM.

## 3. Grading Test Cases

Fixture: src/test/resources/grading/grading_cases.json

| ID | Scenario | Expected Result | Status |
|---|---|---|---|
| GR-01 | Exact match | All words correct | Planned |
| GR-02 | Case differences | Follow case normalization rule | Planned |
| GR-03 | Punctuation differences | Follow punctuation normalization rule | Planned |
| GR-04 | Missing word | Detect missing word | Planned |
| GR-05 | Extra word | Handle extra word correctly | Planned |
| GR-06 | Repeated word | Do not count duplicate matches incorrectly | Planned |
| GR-07 | Incorrect word | Detect incorrect word | Planned |
| GR-08 | Empty answer | Zero correct words | Planned |
| GR-09 | Completely incorrect answer | Zero correct words | Planned |
| GR-10 | Extra whitespace | Follow whitespace normalization rule | Planned |

### Grading Checklist

- [ ] Handle exact answers.
- [ ] Handle capitalization.
- [ ] Handle punctuation.
- [ ] Handle missing words.
- [ ] Handle extra words.
- [ ] Handle repeated words.
- [ ] Handle incorrect words.
- [ ] Handle empty answers.
- [ ] Correct word count does not exceed total words.
- [ ] Same input produces the same result.

## 4. DAO, Session and Access Control

| ID | Scenario | Test Steps | Expected Result | Status |
|---|---|---|---|---|
| DAO-01 | Two users study the same lesson | User A and User B start the same lesson | Attempts and progress remain separate | Planned |
| DAO-02 | Refresh page | Start a lesson, submit an answer, refresh | Saved progress is preserved | Planned |
| DAO-03 | Repeat lesson | Complete a lesson and start it again | New attempt does not overwrite old attempt | Planned |
| DAO-04 | Unauthorized attempt access | User B requests an attempt owned by User A | Access is denied | Planned |
| DAO-05 | Duplicate submission | Submit the same segment answer twice | No unintended duplicate records or scores | Planned |
| AUTH-01 | Unauthenticated access | Open a protected practice page without login | Access is denied or redirected to login | Planned |
| AUTH-02 | USER access to admin page | Login as USER and open an admin page | Access is denied | Planned |
| AUTH-03 | ADMIN access to admin page | Login as ADMIN and open an admin page | Access is allowed | Planned |

### Integration Checklist

- [ ] Verify attempt ownership.
- [ ] Verify separate progress for different users.
- [ ] Verify progress after refresh.
- [ ] Verify repeated lessons.
- [ ] Verify duplicate submissions.
- [ ] Verify authentication.
- [ ] Verify USER and ADMIN permissions.

## 5. Pending Decisions

The following items must be confirmed with CORE-01-DESIGN:

- Exact grading formula and scoring rules.
- Case, punctuation and whitespace normalization.
- Multiline transcript joining rules.
- SRT file size and segment limits.
- Error messages and response formats.
- Attempt lifecycle and duplicate submission rules.
- Protected routes and session keys.

Expected results must be updated after the team confirms
the official contracts.

## 6. Test Execution Summary

| Category | Total | Passed | Failed | Not Run |
|---|---:|---:|---:|---:|
| SRT Parser | 6 | 0 | 0 | 6 |
| Grading | 10 | 0 | 0 | 10 |
| DAO and Access Control | 8 | 0 | 0 | 8 |
| Total | 24 | 0 | 0 | 24 |

## 7. Notes

- All fixture transcripts are original sample content.
- Use fictional test accounts only.
- Do not include real passwords or personal information.
- Do not mark tests as passed before execution.
- Update expected results when CORE-01-DESIGN is finalized.
