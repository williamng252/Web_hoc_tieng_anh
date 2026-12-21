# QA-01-QA - Test Cases

- Nguoi phu trach: Thành Huy
- Branch: test/qa-01-fixtures
- Status: Planned

## 1. Scope

Prepare reusable test fixtures and test scenarios for:
- SRT Parser
- Word-by-word Listening Answer Grading
- Word and Segment Reveal Assistance
- DAO and Listening Attempts
- Session and Access Control

The grading scenarios have been updated according to the
team leader's feedback and the updated ListeningAttempt diagram.

The new listening mechanism requires users to enter words
sequentially. A correct word advances the current word index,
while an incorrect word keeps the current position.

The player also provides two assistance features:
- Reveal Word (Hien tu).
- Reveal Entire Segment (Hien toan bo doan).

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

The existing SRT fixtures remain unchanged.

## 3. Grading Test Cases

Fixture: src/test/resources/grading/grading_cases.json

### 3.1. Word-by-word Grading Rules

- Validate the input against the current expected word.
- Advance to the next word when the answer is correct.
- Keep the current word position when the answer is incorrect.
- Validate words in transcript order.
- Allow users to retry an incorrect word.
- Support revealing the current word.
- Support revealing the entire segment.
- Track listening progress using currentSegmentIndex and currentWordIndex.
- Track revealed words using revealedWordCount.
- Ensure correctWordCount does not exceed totalWordCount.

Case, punctuation and whitespace normalization are inherited
from the previous CORE-01 contract and must be reconfirmed
for the new word-by-word mechanism.

### 3.2. Test Case Details

| ID | Scenario | Expected Result | Status |
|---|---|---|---|
| GR-01 | Correct current word | Accept the word and advance to the next word index | Planned |
| GR-02 | Incorrect current word | Mark the word incorrect and keep the current index | Planned |
| GR-03 | Retry after incorrect word | Keep the index after failure and advance after correction; scoring pending | Planned |
| GR-04 | Case insensitive word | Accept equivalent capitalization under the inherited normalization rule | Planned |
| GR-05 | Punctuation normalization | Accept equivalent words under the inherited punctuation rule | Planned |
| GR-06 | Extra whitespace | Accept the word after whitespace normalization | Planned |
| GR-07 | Empty word input | Do not advance the current word index | Planned |
| GR-08 | Word submitted out of order | Reject the incorrect current word and keep the index | Planned |
| GR-09 | Multiple words in a single input | Do not bypass sequential validation; input handling pending | Planned |
| GR-10 | Repeated words in transcript | Validate each repeated word at its corresponding position | Planned |
| GR-11 | Reveal current word | Display the current expected word; advancement and scoring pending | Planned |
| GR-12 | Repeated reveal request for the same word | Prevent unintended duplicate records or counters; exact handling pending | Planned |
| GR-13 | Reveal entire segment | Display the full transcript; advancement and scoring pending | Planned |
| GR-14 | Reveal segment after partial progress | Display the full transcript; previous credit and reveal count pending | Planned |
| GR-15 | Complete final word of a non-final segment | Recognize segment completion; next segment transition pending | Planned |
| GR-16 | Complete final word of the final segment | Recognize final segment completion; attempt completion mechanism pending | Planned |
| GR-17 | Complete segment without assistance | Record 3 correct words out of 3 and 0 revealed words; percentage formula pending | Planned |
| GR-18 | Complete segment with assistance | Maintain valid word counters; assisted scoring and sequence handling pending | Planned |

### 3.3. Grading Checklist

- [ ] Validate the current expected word.
- [ ] Advance the index after a correct word.
- [ ] Keep the index unchanged after an incorrect word.
- [ ] Allow retries after incorrect input.
- [ ] Handle capitalization differences.
- [ ] Handle punctuation differences.
- [ ] Handle extra whitespace.
- [ ] Handle empty input.
- [ ] Prevent skipping words out of order.
- [ ] Handle multiple-word input according to the confirmed rule.
- [ ] Validate repeated words at separate positions.
- [ ] Reveal the current expected word.
- [ ] Reveal the entire segment.
- [ ] Handle repeated reveal requests.
- [ ] Handle reveal assistance after partial progress.
- [ ] Track revealedWordCount according to the confirmed rule.
- [ ] Handle the final word of a segment.
- [ ] Handle the final segment of an attempt.
- [ ] Verify scoring without assistance.
- [ ] Verify scoring with assistance.
- [ ] Ensure correctWordCount does not exceed totalWordCount.
- [ ] Ensure word counters do not become negative.
- [ ] Ensure identical initial states and actions produce consistent results.

### 3.4. Fixture Conventions

The JSON fixtures describe initial states, test actions
and expected results.

- currentSegmentIndex: current listening segment.
- currentWordIndex: current word position within a segment.
- correctWordCount: number of correct words.
- revealedWordCount: counter for revealed words.
- totalWordCount: total number of words in the test scope.
- action: logical test operation.
- expected: expected behavior or validation invariant.
- pendingConfirmation: behavior awaiting team confirmation.

Word positions in the fixtures use zero-based indexing
as a proposed test convention.

Supported logical test actions:
- SUBMIT_WORD
- SUBMIT_SEQUENCE
- REVEAL_WORD
- REPEAT_REVEAL_WORD
- REVEAL_SEGMENT
- MIXED_SEQUENCE

These action names and fixture fields are test conventions,
not finalized backend API contracts.

## 4. DAO, Session and Access Control

| ID | Scenario | Test Steps | Expected Result | Status |
|---|---|---|---|---|
| DAO-01 | Two users study the same lesson | User A and User B start the same lesson and submit different words | Attempts, word positions and progress remain separate | Planned |
| DAO-02 | Refresh page | Submit correct words, use reveal assistance and refresh | Saved segment index, word index and counters are restored according to the confirmed persistence rules | Planned |
| DAO-03 | Repeat lesson | Complete a lesson and start it again | Create a new attempt without overwriting previous progress or scores | Planned |
| DAO-04 | Unauthorized attempt access | User B requests an attempt owned by User A | Access is denied | Planned |
| DAO-05 | Duplicate submission | Replay the same word submission or reveal request | No unintended duplicate progress, records or scores | Planned |
| AUTH-01 | Unauthenticated access | Open a protected practice page without login | Access is denied or redirected to login | Planned |
| AUTH-02 | USER access to admin page | Login as USER and open an admin page | Access is denied | Planned |
| AUTH-03 | ADMIN access to admin page | Login as ADMIN and open an admin page | Access is allowed | Planned |

### Integration Checklist

- [ ] Verify attempt ownership.
- [ ] Verify separate progress for different users.
- [ ] Verify currentSegmentIndex after refresh.
- [ ] Verify currentWordIndex after refresh.
- [ ] Verify saved correctWordCount.
- [ ] Verify saved revealedWordCount.
- [ ] Verify repeated lessons create separate attempts.
- [ ] Verify duplicate word submissions.
- [ ] Verify duplicate reveal requests.
- [ ] Verify attempt completion is not duplicated.
- [ ] Verify authentication.
- [ ] Verify USER and ADMIN permissions.
- [ ] Verify unrevealed answers are not exposed to unauthorized users or through unintended responses.

## 5. Pending Decisions

The following items must be confirmed with CORE-01-DESIGN:

### Grading and Input

- Final word tokenization and normalization rules.
- Initial word index and word index reset rules.
- Handling of multiple-word input.
- Scoring after an incorrect word is retried correctly.
- Exact percentage scoring formula.

### Reveal Assistance

- Whether revealing a word automatically advances the word index.
- Whether a revealed word contributes to correctWordCount.
- Exact revealedWordCount increment rules.
- Handling of repeated reveal requests.
- Whether revealing an entire segment advances to the next segment.
- Whether previously correct words retain their credit after revealing a segment.
- Scoring when reveal assistance is used.

### Progress and Backend Integration

- Automatic or explicit segment completion.
- Automatic or explicit attempt completion.
- Persistence of word-level progress and reveal counters.
- Duplicate submission and concurrency handling.
- Updated API routes, request fields and response formats.
- Error codes and validation messages.
- Updated database schema for word-level progress.

### Parser and Security

- Exact multiline transcript joining rules.
- Confirmation that existing SRT limits remain unchanged.
- Confirmation of protected routes and session keys.

Expected results must be finalized after the team confirms
the updated domain contract.

## 6. Test Execution Summary

| Category | Total | Passed | Failed | Not Run |
|---|---:|---:|---:|---:|
| SRT Parser | 6 | 0 | 0 | 6 |
| Grading | 18 | 0 | 0 | 18 |
| DAO and Access Control | 8 | 0 | 0 | 8 |
| Total | 32 | 0 | 0 | 32 |

## 7. Notes

- All fixture transcripts are original sample content.
- Use fictional test accounts only.
- Do not include real passwords or personal information.
- Do not mark tests as passed before execution.
- Existing SRT fixtures remain unchanged.
- Grading fixtures now target word-by-word listening.
- Unconfirmed behavior is marked as pending confirmation.
- Fixture validation does not represent functional test execution.
- Update expected results when the revised CORE-01-DESIGN is finalized.
