# QA-01-QA - Test Cases

- Owner: Thành Huy
- Branch: test/qa-01-fixtures
- Status: Planned
- Reference: docs/domain-contract.md

## 1. Scope

Prepare reusable test fixtures and test scenarios for:

- SRT Parser and validation limits.
- Word-by-word Listening Answer Grading.
- Word and Segment Reveal Assistance.
- Listening Attempt persistence using JPA/Hibernate.
- Session, Access Control and API validation.
- Transaction and concurrency handling.

All expected business rules follow the updated CORE-01
domain contract.

All test cases are planned and have not been executed.

## 2. SRT Parser Test Cases

Fixture directory: `src/test/resources/srt/`

### 2.1. Validation Rules

- SRT files must use UTF-8.
- UTF-8 BOM is supported.
- Maximum file size: 2 MiB (2,097,152 bytes).
- Maximum segment count: 2,000.
- A lesson must contain at least one segment.
- Segment positions start from 0 and remain continuous.
- Timestamps must be finite.
- Start time must be non-negative.
- End time must be greater than start time.
- End time must not exceed the lesson duration.
- Subtitle content and format must be validated before saving.

### 2.2. Test Case Details

| ID | Fixture | Purpose | Expected Result | Status |
|---|---|---|---|---|
| SRT-01 | valid.srt | Valid SRT with 3 segments | Parse 3 segments with positions 0, 1, 2 | Planned |
| SRT-02 | empty.srt | Empty file | Reject with validation error | Planned |
| SRT-03 | invalid_timestamp.srt | Invalid timestamp format | Reject with validation error | Planned |
| SRT-04 | reversed_timestamp.srt | End time before start time | Reject with validation error | Planned |
| SRT-05 | multiline.srt | Multiline transcript | Parse 2 segments without losing transcript content | Planned |
| SRT-06 | with_bom.srt | UTF-8 BOM | Parse 2 segments successfully | Planned |
| SRT-07 | max_size.srt | Exactly 2,097,152 bytes and 1,000 segments | Accept valid SRT at the maximum file size | Planned |
| SRT-08 | over_max_size.srt | 2,097,153 bytes and 1,000 segments | Reject because file size exceeds 2 MiB | Planned |
| SRT-09 | max_segments.srt | Exactly 2,000 segments and below 2 MiB | Accept valid SRT at the maximum segment count | Planned |
| SRT-10 | over_max_segments.srt | 2,001 segments and below 2 MiB | Reject because segment count exceeds 2,000 | Planned |

### 2.3. Boundary Fixture Information

| Fixture | File Size | Segments | Minimum Lesson Duration |
|---|---:|---:|---:|
| max_size.srt | 2097152 bytes | 1000 | 1999 seconds |
| over_max_size.srt | 2097153 bytes | 1000 | 1999 seconds |
| max_segments.srt | Below 2 MiB | 2000 | 3999 seconds |
| over_max_segments.srt | Below 2 MiB | 2001 | 4001 seconds |

The size boundary fixtures contain fewer than 2,000 segments
to isolate the file size validation rule.

The segment boundary fixtures remain below 2 MiB
to isolate the segment count validation rule.

Use a sufficient lesson duration during testing so that
timestamp validation does not interfere with boundary tests.

The `.gitattributes` file disables text conversion for
the two exact-size fixtures to preserve their byte lengths.

The six original SRT fixtures remain unchanged.

### 2.4. Parser Checklist

- [ ] Parse valid timestamps.
- [ ] Preserve subtitle content.
- [ ] Assign continuous zero-based segment positions.
- [ ] Reject empty files.
- [ ] Reject invalid timestamp formats.
- [ ] Reject negative or non-finite timestamps.
- [ ] Reject end times not greater than start times.
- [ ] Reject timestamps exceeding lesson duration.
- [ ] Support multiline subtitles.
- [ ] Support UTF-8 with and without BOM.
- [ ] Accept a valid file of exactly 2 MiB.
- [ ] Reject a file exceeding 2 MiB.
- [ ] Accept exactly 2,000 valid segments.
- [ ] Reject more than 2,000 segments.
- [ ] Verify invalid SRT data is not persisted.

## 3. Grading Test Cases

Fixture: `src/test/resources/grading/grading_cases.json`

### 3.1. Confirmed Grading Rules

#### Tokenization and normalization

- Split transcript tokens by whitespace.
- Ignore capitalization when comparing words.
- Remove punctuation at both ends of tokens.
- Remove empty normalized tokens.
- Preserve internal apostrophes and hyphens.
- Accept only one normalized input token per answer.
- Reject empty input and multiple-token input.
- Preserve original capitalization and punctuation
  when displaying opened words.
- Generate masks using normalized token lengths.

#### Sequential answer validation

- Initial segment index and word index are 0.
- Validate answers against the current expected word.
- Correct answers open the word and advance the position.
- Increment correctWordCount once for each correct word.
- Incorrect answers keep the current position and score.
- Users may retry incorrect answers without losing points.
- A corrected answer still receives full credit.
- Repeated words are validated at separate positions.

#### Reveal assistance

- WORD mode opens the current word.
- WORD mode advances the current word position.
- WORD mode increments revealedWordCount once.
- Revealed words do not increase correctWordCount.
- SEGMENT mode opens all remaining words in the current segment.
- SEGMENT mode increments revealedWordCount by the
  number of newly revealed words.
- Previously correct words retain their credit.
- SEGMENT mode must not reveal later segments.

#### Progress and completion

- Completing a non-final segment advances to the next segment.
- The next segment starts at word index 0.
- Processing all words in the final segment makes the
  attempt eligible for completion.
- The complete endpoint must not finalize an attempt
  before all words have been processed.
- Repeated completion requests must not change the score.
- Stale segment or word requests return HTTP 409
  with the current state.
- Duplicate requests must not increase counters twice.

#### Scoring

Score percentage:

    (correctWordCount / totalWordCount) * 100

- correctWordCount counts independently correct words.
- revealedWordCount counts words opened using assistance.
- totalWordCount counts normalized words in the entire lesson.
- Incorrect attempts do not reduce the score.
- Hint-assisted words do not contribute to the score.

Required invariants:

    correctWordCount >= 0
    revealedWordCount >= 0
    correctWordCount + revealedWordCount <= totalWordCount

When every word has been processed:

    correctWordCount + revealedWordCount = totalWordCount

### 3.2. Test Case Details

| ID | Scenario | Expected Result | Status |
|---|---|---|---|
| GR-01 | Correct current word | Advance from index 1 to 2; correct count becomes 2; reveal count remains 0 | Planned |
| GR-02 | Incorrect current word | Keep index 1, correct count 1 and reveal count 0 | Planned |
| GR-03 | Retry after incorrect word | Correctness false then true; indices 1 then 2; correct counts 1 then 2 | Planned |
| GR-04 | Case insensitive word | Accept lowercase input matching an uppercase transcript word | Planned |
| GR-05 | Punctuation normalization | Accept Hello for Hello, and increment the correct count | Planned |
| GR-06 | Extra whitespace | Accept a single correct token surrounded by whitespace | Planned |
| GR-07 | Empty word input | Reject with HTTP 400; keep position and counters | Planned |
| GR-08 | Word submitted out of order | Reject as incorrect; keep current position and score | Planned |
| GR-09 | Multiple words in a single input | Reject with HTTP 400; keep position and counters | Planned |
| GR-10 | Repeated words in transcript | Validate both repeated words separately; correct count becomes 3 | Planned |
| GR-11 | Reveal current word without credit | Advance to index 2; correct count stays 1; reveal count becomes 1 | Planned |
| GR-12 | Repeated reveal request for the same word | First request reveals one word; stale request returns HTTP 409 without increasing counters | Planned |
| GR-13 | Reveal entire segment | Open all 3 words; correct count 0; reveal count 3; score 0% | Planned |
| GR-14 | Reveal segment after partial progress | Keep 1 correct word; reveal remaining 2 words; score approximately 33.33% | Planned |
| GR-15 | Complete final word of a non-final segment | Advance to segment 1, word index 0; correct count becomes 3 | Planned |
| GR-16 | Complete final word of the final segment | All 5 words are correct; score 100%; attempt eligible for completion | Planned |
| GR-17 | Complete lesson without assistance | Correct count 3; reveal count 0; score 100% | Planned |
| GR-18 | Complete lesson with assistance | Correct count 2; reveal count 1; score approximately 66.67% | Planned |
| GR-19 | Preserve internal apostrophes | Reject dont for Don't; accept don't | Planned |
| GR-20 | Preserve internal hyphens | Reject wellknown for Well-known; accept well-known | Planned |
| GR-21 | Reject punctuation-only input | Reject empty normalized token with HTTP 400; keep counters | Planned |
| GR-22 | Preserve original display text | Accept hello! and display original Hello, | Planned |
| GR-23 | Reveal only the current segment | Reveal 2 remaining words; keep 1 correct word; advance to the next masked segment | Planned |
| GR-24 | Reject duplicate answer at stale word index | Return HTTP 409 on replay; correct count remains 2 | Planned |
| GR-25 | Generate masks from normalized tokens | Remove punctuation-only tokens; generate two masks of length 5 | Planned |
| GR-26 | Calculate score across the entire lesson | Correct count 2 of 5; reveal count 3; score 40% | Planned |

### 3.3. Grading Checklist

- [ ] Accept the correct current word.
- [ ] Advance after a correct answer.
- [ ] Keep the position after an incorrect answer.
- [ ] Award credit after an incorrect answer is corrected.
- [ ] Ignore capitalization differences.
- [ ] Ignore punctuation at token boundaries.
- [ ] Normalize surrounding whitespace.
- [ ] Preserve internal apostrophes.
- [ ] Preserve internal hyphens.
- [ ] Reject empty input.
- [ ] Reject punctuation-only input.
- [ ] Reject multiple-token input.
- [ ] Prevent out-of-order answers.
- [ ] Validate repeated words separately.
- [ ] Preserve original display text.
- [ ] Generate masks from normalized tokens.
- [ ] Advance after WORD assistance.
- [ ] Do not award points for hinted words.
- [ ] Reveal only remaining words in SEGMENT mode.
- [ ] Preserve previously earned credit.
- [ ] Do not reveal later segments.
- [ ] Return HTTP 409 for stale requests.
- [ ] Prevent duplicate score and hint increments.
- [ ] Advance automatically to the next segment.
- [ ] Reset the word index when entering a new segment.
- [ ] Verify eligibility after the final word.
- [ ] Calculate scores using the entire lesson word count.
- [ ] Verify non-negative counters and scoring invariants.

### 3.4. Fixture Conventions

The JSON fixtures describe test inputs, initial states,
logical actions and expected results.

- transcript: original transcript of the active segment.
- segments: ordered transcripts for a multi-segment lesson.
- currentSegmentIndex: active segment position.
- currentWordIndex: next word position to process.
- correctWordCount: number of independently correct words.
- revealedWordCount: number of hint-assisted words.
- totalWordCount: normalized word count of the entire lesson.
- action: logical test operation.
- expected: expected result or validation invariant.
- maskedWords: expected display state.
- wordSources: expected CORRECT or HINT origins.
- eligibleForCompletion: all words have been processed.
- scorePercentage: expected calculated percentage.

When segments is absent, the fixture represents a
single-segment lesson using transcript.

When currentSegmentIndex is absent, its initial value is 0.

For fixtures starting at a non-zero word index,
previously opened words are represented by the initial
counters and are assumed to be correct unless specified
otherwise.

Sequence actions use the latest server position after each
step unless an explicit stale wordIndex is provided.

Supported logical test actions:

- SUBMIT_WORD
- SUBMIT_SEQUENCE
- REVEAL_WORD
- REPEAT_REVEAL_WORD
- REVEAL_SEGMENT
- MIXED_SEQUENCE
- INITIALIZE_PLAYER

These names are fixture conventions, not backend
request or response field definitions.

For multi-segment transitions, maskedWords describes
the newly active segment display state.

Percentage values are expressed to two decimal places
where necessary for readability. Compare the underlying
formula with a suitable numeric tolerance.

## 4. DAO, Session and Access Control

### 4.1. Persistence and API Contract

The data layer uses JPA/Hibernate with PostgreSQL.

- DAO classes use EntityManager.
- Service methods manage RESOURCE_LOCAL transactions.
- DAOs participating in one transaction share the same
  EntityManager.
- EntityManager instances are not shared across requests.
- Word-level progress and CORRECT/HINT sources must persist.
- Attempt ownership is determined from the authenticated session.
- Concurrent progress updates must lock the attempt record.
- Failed transactions must roll back without partial changes.

Session keys:

- currentUserId
- currentUserRole
- csrfToken

Relevant endpoints:

| Method | Route | Main Request Data |
|---|---|---|
| POST | /attempts/start | lessonId |
| GET | /attempts/resume | attemptId |
| POST | /attempts/answer | attemptId, segmentId, wordIndex, answerText |
| POST | /attempts/hint | attemptId, segmentId, wordIndex, mode |
| POST | /attempts/complete | attemptId |
| GET | /attempts/result | attemptId |
| GET | /attempts/history | Authenticated session |

Hint mode must be WORD or SEGMENT.

State-changing requests require CSRF protection.

### 4.2. Test Case Details

| ID | Scenario | Test Steps | Expected Result | Status |
|---|---|---|---|---|
| DAO-01 | Two users study the same lesson | User A and User B start the same lesson and submit different words | Attempts, positions, scores and hint counters remain separate | Planned |
| DAO-02 | Refresh page | Enter one correct word, reveal another word, then refresh or resume | Restore indices, masks, opened words, correct count and reveal count | Planned |
| DAO-03 | Repeat lesson | Complete a lesson and start it again | Create a new attempt without overwriting previous results | Planned |
| DAO-04 | Unauthorized attempt access | User B tries to resume or modify an attempt owned by User A | Deny access; do not expose or modify User A's data | Planned |
| DAO-05 | Duplicate submission | Replay a successful answer or hint using the old word index | Return HTTP 409 with current state; counters remain unchanged | Planned |
| DAO-06 | Concurrent requests from two tabs | Send two correct answers concurrently for the same attempt and word position | Only one request advances progress; stale request returns HTTP 409 | Planned |
| DAO-07 | Segment does not belong to lesson | Submit a request containing a segment from another lesson | Reject request; attempt progress remains unchanged | Planned |
| DAO-08 | Complete attempt too early | Call complete while unprocessed words remain | Reject completion; attempt is not finalized | Planned |
| DAO-09 | Repeated completion | Process all words and call complete twice | Completion is idempotent; score and progress remain unchanged | Planned |
| DAO-10 | Transaction rollback | Simulate persistence failure during progress update | Roll back all related changes; no partial counters or opened words remain | Planned |
| DAO-11 | Persist word source | Enter a correct word, reveal another, then reload the attempt from persistence | Restore CORRECT/HINT sources and corresponding counters | Planned |
| AUTH-01 | Unauthenticated access | Open a protected practice page or endpoint without login | Deny access or redirect page requests to login | Planned |
| AUTH-02 | USER access to admin page | Login as USER and request an admin page | Deny access | Planned |
| AUTH-03 | ADMIN access to admin page | Login as ADMIN and request an admin page | Allow authorized access | Planned |
| AUTH-04 | Missing or invalid CSRF token | Send a state-changing attempt request with a missing or invalid token | Reject request; no progress changes | Planned |
| AUTH-05 | Unrevealed transcript exposure | Inspect player initialization, resume and answer responses | Return only authorized data and opened words; do not expose unopened transcript or passwordHash | Planned |

### 4.3. Integration Checklist

- [ ] Verify attempt ownership.
- [ ] Verify separate attempts for different users.
- [ ] Verify separate attempts when repeating a lesson.
- [ ] Verify persisted segment and word indices.
- [ ] Verify persisted correct and reveal counters.
- [ ] Verify opened words and masks after refresh.
- [ ] Verify persisted CORRECT/HINT sources.
- [ ] Verify segment membership in the lesson.
- [ ] Verify duplicate answer requests.
- [ ] Verify duplicate hint requests.
- [ ] Verify stale requests return HTTP 409.
- [ ] Verify concurrent requests cannot double-count words.
- [ ] Verify transaction rollback.
- [ ] Verify completion requires all words to be processed.
- [ ] Verify repeated completion is idempotent.
- [ ] Verify authenticated session handling.
- [ ] Verify USER and ADMIN permissions.
- [ ] Verify CSRF protection.
- [ ] Verify unopened transcripts are not exposed.
- [ ] Verify private data and passwordHash are not exposed.

## 5. Implementation and Execution Notes

The grading, hint, scoring, SRT limit, session and
concurrency rules are confirmed in the updated CORE-01
domain contract.

No confirmed business rule is left awaiting confirmation
in the grading fixtures.

The following implementation details must be checked
when the relevant components are available:

- DB-01 entity mappings and attempt_answers schema.
- DB-02 persistence configuration and DBUtil.
- Actual servlet DTO field mappings.
- Exact error messages and error response mapping.
- Multiline transcript storage representation.

These implementation details do not change the confirmed
business rules or the expected test behavior.

Fixture field names are not a replacement for the
official API contract.

## 6. Test Execution Summary

| Category | Total | Passed | Failed | Not Run |
|---|---:|---:|---:|---:|
| SRT Parser | 10 | 0 | 0 | 10 |
| Grading | 26 | 0 | 0 | 26 |
| DAO and Access Control | 16 | 0 | 0 | 16 |
| Total | 52 | 0 | 0 | 52 |

Fixture validation is not functional test execution.

Update the execution summary only after running tests
against the implemented components.

## 7. Notes

- All fixture transcripts are original sample content.
- Use fictional test accounts only.
- Do not include real passwords or personal information.
- Do not commit database credentials.
- Keep the six original SRT fixtures unchanged.
- Preserve the exact byte sizes of the size boundary fixtures.
- Keep grading fixture IDs synchronized with this document.
- Do not mark any test as passed before execution.
- Follow the latest CORE-01 domain contract.
