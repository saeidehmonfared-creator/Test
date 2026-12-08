# QUIZPGM — Business Logic Extraction

## Program Overview

### Purpose and Business Context

QUIZPGM is an IBMi interactive quiz program used as an XMAI (X-Modernize AI) product demonstration. It presents the user with 5 randomly selected multiple-choice questions drawn from a fixed bank of 20 questions about the X-Modernize AI product, collects one-letter answers (A, B, C, or D), validates and scores them, and writes the result to a scores file. The program is designed to run repeatedly — the user may request a fresh set of questions as many times as desired within a single invocation.

The program is described as receiving parameters when called, but **no parameter list (`dcl-pi`) is present in the source code — what parameters are passed cannot be determined from the provided code**. The job's current user profile is obtained from the Program Status Data Structure (PSDS) at position 254 (10-character field `jobUser`) and is used only when writing a score record.

The program runs in a new activation group (`actgrp(*new)`).

---

### Major Processing Steps (in order)

1. **Startup — generate first round.** On first entry, `newRound()` is called unconditionally to populate the subfile with 5 randomly chosen questions.

2. **Main display loop.** The program loops (`dou *in03`) until the user clicks Exit:
   - Writes the footer overlay record (`QUIZFTR`) to refresh the function-key bar and message area.
   - Issues an `exfmt` on the subfile control record (`QUIZCTL`), which displays the 5-question subfile and waits for user input.
   - **New Questions clicked** (`*in05`): calls `newRound()` — discards current questions, selects and displays a new random set.
   - **Enter pressed** (not exiting, not yet marked as scored): calls `checkAnswers()` to validate and score the current answers.
   - **Enter pressed after scoring** (`marked = *on`): the loop body does nothing (the subfile remains in its scored, read-only state); the user must click New Questions or Exit.

3. **`newRound()` — select and display 5 random questions.**
   - Builds an integer pool `[1..20]` representing the 20 questions in the bank.
   - Clears the subfile (turns on `*in90`, writes `QUIZCTL`, turns off `*in90`).
   - Resets all relevant indicators (31–33, 40, 51–56, 71–76) to off.
   - Performs a partial Fisher-Yates shuffle: for `rrn` = 1 to 5, calls `CEERAN0` (see External Calls below) to obtain a random float `r` ∈ [0, 1), computes `j = rrn + int(r × (BANK_SIZE − rrn + 1))` to pick a random index from the remaining unselected positions, swaps `pool(rrn)` with `pool(j)`, then formats and writes the question at `pool(rrn)` into subfile record `rrn`.
   - For each selected question, calls `layoutQuestion()` to populate the display lines, then sets `ANSWER = ' '` and `MARK = ' '` before writing the subfile record.
   - After all 5 records are written: sets `marked = *off`, `*in91 = *on` (scrolling indicator), `*in35 = *off`, `RCDNBR = 1` (scroll to top), `SCORE = ' '`, `MSG = 'Type A, B, C or D for each question.'`.

4. **`checkAnswers()` — validate, score, and record the result.**
   - **Validation pass** (reads all 5 subfile records): for each record, sets `*in33 = *on` if `ANSWER` is not one of `A`, `B`, `C`, `D`. Tracks the first failing record number in `firstBad`. Updates each subfile record (to persist the `*in33` state). If any invalid answer exists, sets `*in35 = *on`, positions the subfile to `firstBad`, sets `MSG = 'Question N: type A, B, C or D.'`, and **returns early** without scoring.
   - **Scoring pass** (reads all 5 subfile records, only reached when all answers are valid): for each record, compares `ANSWER` to `QKEY` (the stored correct answer letter). Sets `*in31` (correct) or `*in32` (wrong), sets `*in40 = *on` (protects the answer field), sets per-line highlight indicators (51–56 for correct answer option lines, 71–76 for wrong-answer option lines), sets `MARK = 'OK'` or `MARK = 'X  Answer: ' + QKEY`, increments `right` counter, and updates the subfile record.
   - **Writes score record** to `QUIZSCORE`: `SCTIME = %timestamp()`, `SCUSER = jobUser`, `SCSCORE = right` (0–5).
   - Sets `marked = *on`, `*in35 = *off`, `RCDNBR = 1`, `SCORE = 'Score: ' + %char(right) + ' of 5'`, `MSG = 'Press the New Questions button for new questions.'`.

5. **Exit.** When the user clicks Exit, the loop ends, `*inlr` is set on, and the program returns.

---

### Files and Data Sources

#### QUIZDSPF — Workstation Display File (read/write)

| Record Format | Type | Access |
|---|---|---|
| `QUIZSFL` | Subfile (SFL) | Read and write (chain + update for existing records; write for new records in newRound) |
| `QUIZCTL` | Subfile control (SFLCTL) | Write (exfmt for display + input) |
| `QUIZFTR` | Non-subfile overlay | Write only |

- Display size: 24×80, DS3.
- The subfile has `SFLSIZ(5)` (total 5 records) and `SFLPAG(3)` (3 records visible per page).
- Key fields: `QUIZSFL` is accessed by relative record number (`rrn`), a `packed(4:0)` variable maintained by the program.

#### QUIZSCORE — Physical File (write-only)

| Field | Type | Description |
|---|---|---|
| `SCTIME` | Timestamp (Z) | Date/time the quiz round was completed |
| `SCUSER` | 10A | Job user profile name |
| `SCSCORE` | 1S 0 (1-digit packed) | Number of correct answers (0–5) |

- Record format: `SCORER`.
- Key: composite `SCTIME` + `SCUSER`.
- The program opens this file for output only (`usage(*output)`). It never reads from it. One record is appended per successfully scored round.

#### Question Bank — Compile-time Data (`ctdata`)

- Embedded directly in `QUIZPGM.RPGLE` as compile-time data (`**ctdata qBank`).
- Declared as `qBank char(92) dim(120) ctdata perrcd(1)` — an array of 120 entries, each 92 characters wide, one entry per source record.
- Organized as 20 question blocks of 6 entries each:
  - Entry 1: question text (up to 92 characters)
  - Entries 2–5: answer options A, B, C, D (up to 92 characters each)
  - Entry 6: correct answer letter (single character in a 92-character field; only the first character is significant)
- The 20 questions all relate to the X-Modernize AI product (its Customer Portal, Studio, App Areas, Modernization Slices, LLM configuration, and integration with X-Analysis).

---

### External Calls and Services

#### `CEERAN0` — ILE CEE Random Number API

- Prototype declared as `extproc('CEERAN0')`.
- Called once per question selection during `newRound()` (5 calls per round).
- Parameters passed:
  - `seed` — `int(10)`, initialized to `0` on program startup. The CEE API updates this value internally across calls to maintain state; the program's `seed` variable carries the state forward between calls within the same activation.
  - `ranNum` — `float(8)`, receives the random number result in [0, 1).
  - `feedback` — omitted (`*omit`); errors from the API are not handled.
- Purpose: produces a pseudo-random float used to drive the Fisher-Yates shuffle for question selection.

---

### Unused or Dead Elements

- The program description states "Parameters are passed to the program when it is called," but the source contains no `dcl-pi` or entry parameter list. Whether meaningful parameters are received and how they are used **cannot be determined from the provided code**.
- The `textLines` data structure overlays `LINE1`–`LINE6` with a `lines` array (`like(LINE1) dim(6) pos(1)`). The individual named subfields `LINE1`–`LINE6` are the fields written to the display file; the `lines` array is the programmatic access path used during word-wrap layout. Both refer to the same storage — there is no dead data here, but the dual-access pattern (named subfields for DDS binding, array for program logic) should be understood as a single 6×78-character block.


# QUIZPGM — Business Logic Extraction

## How It Works

### Overview

QUIZPGM is an interactive IBMi quiz program that presents the user with five randomly chosen multiple-choice questions from a built-in bank of 20, collects one-letter answers (A–D), validates and scores them, and writes the result to the QUIZSCORE physical file. It operates in a single activation group, using a workstation subfile display (QUIZDSPF) and a write-only output file (QUIZSCORE). The program description states that parameters are passed to the program when it is called, but no `dcl-pi` or entry parameter list is present in the source code; what parameters are passed cannot be determined from the provided code. The current job user profile is obtained from the Program Status Data Structure (PSDS field `jobUser`, positions 254–263, 10 chars).

---

### Constants and Fixed Parameters

| Name | Value | Meaning |
|---|---|---|
| `BANK_SIZE` | 20 | Total number of questions in the built-in bank |
| `PICK` | 5 | Number of questions selected per quiz round |
| `LINES_PER_Q` | 6 | Entries per question in `qBank` (question text + 4 options + answer key) |
| `LETTERS` | `'ABCD'` | The set of valid answer characters |
| `INDENT` | `'      '` (6 spaces) | Continuation-line indent used during word-wrap |

---

### Question Bank (`qBank`)

- `qBank` is a compile-time array of 120 entries (declared `dim(120)`, `ctdata`, `perrcd(1)`), each entry 92 characters wide.
- The 20 questions are embedded in the source as `**ctdata` compile-time data.
- For question number *n* (1-based), the six consecutive entries starting at index `(n − 1) × 6 + 1` are:
  - `qBank(base + 0)` — question text
  - `qBank(base + 1)` — answer option A text
  - `qBank(base + 2)` — answer option B text
  - `qBank(base + 3)` — answer option C text
  - `qBank(base + 4)` — answer option D text
  - `qBank(base + 5)` — correct answer letter (one of `A`, `B`, `C`, `D`)

---

### Display Layout

The display file QUIZDSPF is 24×80 (`*DS3`). Two actions are defined at the file level:
- **Exit** → sets `*in03`
- **New Questions** → sets `*in05`

Three record formats exist:

#### `QUIZSFL` (subfile)
One record per question. `SFLSIZ(5)` (total capacity 5 records), `SFLPAG(3)` (three records visible per page).

Hidden fields per record:
- **`QKEY`** (1A, hidden) — correct answer letter for this question
- **`LINEOPT`** (6A, hidden) — a 6-character tag string; each character corresponds to one display line. A space (`' '`) means the line is question/heading text; a letter (`A`–`D`) identifies which answer option that line belongs to.

Display fields per record (rows 2–7 of each subfile page, col 2, 78 chars each):
- **`LINE1`–`LINE6`** — the up to six wrapped display lines of the question. Display color and attributes are controlled by indicator pairs `(5n, 6n, 7n)` where *n* is the line number (1–6). Indicators `51`–`56` map to LINE1–LINE6; `61`–`66`; `71`–`76`. The color/attribute rules for each line *n* are (evaluated in order):
  - `*in5n` ON → **WHITE + REVERSE IMAGE** (line belongs to the correct answer option)
  - `*in5n` OFF, `*in7n` ON, `*in6n` ON → **WHITE** (cannot occur in practice — a line cannot simultaneously have a blank tag and match the chosen answer; this combination is structurally dead for valid data)
  - `*in5n` OFF, `*in7n` ON → **RED** (line belongs to the user's incorrectly chosen answer option)
  - `*in5n` OFF, `*in7n` OFF, `*in6n` OFF → **GREEN** (line belongs to an answer option that is neither correct nor the user's wrong pick — used during initial display and after scoring for unchosen options)
  - All other combinations → no explicit color (system default; occurs for question-text lines before scoring, since `*in6n` is ON but `*in5n` and `*in7n` are both OFF)

Row 8 of each subfile record:
- Static label `'Your answer:'` at col 5, white.
- **`ANSWER`** (1A, both-input-and-output, row 8 col 18) — the user's answer entry field.
  - `*in40` ON → `DSPATR(PR)` — field is protected (read-only) after scoring.
  - `*in33` ON → `DSPATR(RI PC)` — field shown in reverse image and cursor is positioned to it when the answer is invalid.
- **`MARK`** (12A, output, row 8 col 21) — displays `'OK'` (green, `*in31` ON) or `'X  Answer: x'` (red, `*in32` ON) after scoring.

#### `QUIZCTL` (subfile control, `OVERLAY`)
- **`RCDNBR`** (4S0, hidden, `SFLRCDNBR`) — controls which subfile record the display scrolls to.
- Static title `'X-MODERNIZE AI DEMO'` at row 1, col 2, blue.
- **`SCORE`** (13A, output, row 1 col 66, blue) — displays the score string after grading, blank otherwise.
- Subfile display/clear controlled by `*in90`:
  - `*in90` ON → `SFLCLR` (clears the subfile)
  - `*in90` OFF → `SFLDSP` + `SFLDSPCTL` (shows the subfile and its control record)
- `*in91` ON → `SFLEND(*MORE)` — the subfile's end-of-file indicator is shown as `*MORE`.

#### `QUIZFTR` (footer, `OVERLAY`)
Row 24 static labels in blue: `'Enter=Check'`, `'New Questions'`, `'Exit'`.
- **`MSG`** (38A, output, row 24 col 42) — instruction or error message.
  - `*in35` ON → `COLOR(RED)`; `*in35` OFF → no explicit color (system default).

---

### Program Startup

1. Call `newRound()` unconditionally to initialize the first quiz round.

---

### Main Loop

The program loops (`dou *in03`) until the user clicks Exit:

1. `write QUIZFTR` — writes the footer to the display buffer.
2. `exfmt QUIZCTL` — displays the subfile control record (and, because `OVERLAY` is set on both QUIZCTL and QUIZFTR, the footer remains visible) and waits for user input.
3. **New Questions clicked** (`*in05` ON): call `newRound()`.
4. **Enter pressed** (`*in03` OFF) **and not yet marked** (`marked = *off`): call `checkAnswers()`.
5. **Enter pressed and already marked** (`marked = *on`): nothing happens — the screen is simply redisplayed. The user must click New Questions or Exit. This is an intentional "lock" preventing re-submission of an already-scored round.
6. **Exit clicked** (`*in03` ON): exit the loop.

On exit: `*inlr = *on`, `return`.

---

### `newRound()` — Starting a Quiz Round

**Purpose:** Select 5 random questions from the 20-question bank, build their display lines, and write them to the subfile.

#### Indicator reset

- `%subarr(*in : 31 : 3)` (`*in31`, `*in32`, `*in33`) set to OFF — clears correct/wrong/invalid answer highlights.
- `*in40` set to OFF — unprotects the ANSWER fields.
- `%subarr(*in : 51 : 6)` (`*in51`–`*in56`) set to OFF — clears correct-answer line highlights.
- `%subarr(*in : 71 : 6)` (`*in71`–`*in76`) set to OFF — clears wrong-answer line highlights.

Note: `*in61`–`*in66` (question-text line flags) are NOT cleared here; they are set fresh by `markQuestionLines()` during each question's layout below.

#### Subfile clear

- `*in90` is set ON, `QUIZCTL` is written (triggers `SFLCLR` to empty the subfile), then `*in90` is set OFF.

#### Random question selection (Fisher-Yates partial shuffle)

- A local pool array of 20 integers is initialized: `pool(1..20) = 1..20`.
- For `rrn = 1` to `5`:
  - A random float `r` in `[0, 1)` is obtained from `CEERAN0` (IBM CEE random number API). The `seed` parameter is passed by reference (initialized to 0 at program start, updated in place by the API on each call); the feedback parameter is omitted.
  - `j = rrn + floor(r × (BANK_SIZE − rrn + 1))` — selects a random index in the range `[rrn, BANK_SIZE]` (i.e., `[rrn, 20]`).
  - `pool(rrn)` and `pool(j)` are swapped (standard Fisher-Yates step).
  - `layoutQuestion((pool(rrn) − 1) × 6 + 1)` — builds display content for the selected question.
  - `ANSWER = ' '` and `MARK = ' '` — blank out the answer and mark fields.
  - `write QUIZSFL` — writes the subfile record at the current `rrn`.

#### Post-population state

- `marked = *off` — round is not yet scored.
- `*in91 = *on` — enables `SFLEND(*MORE)` indicator.
- `*in35 = *off` — MSG displayed in default color.
- `RCDNBR = 1` — scroll the subfile to record 1.
- `SCORE = ' '` — blank score display.
- `MSG = 'Type A, B, C or D for each question.'`

---

### `layoutQuestion(q)` — Building a Question's Display Lines

**Input:** `q` — 1-based index into `qBank` pointing to the question text entry.

1. `textLines` (the data structure overlaying `LINE1`–`LINE6`) is set to spaces — clears all six display lines.
2. `LINEOPT` is set to `' '` (6 spaces) — clears all line tags.
3. `used = 0` — resets the line counter.
4. Call `addWrapped(%char(rrn) + '. ', qBank(q), ' ')` — adds the question text with prefix `"n. "` and blank tag (question text lines).
5. For `i = 1` to `4`: call `addWrapped('   ' + letter + '. ', qBank(q + i), letter)` — adds each answer option with its letter prefix (`"   A. "`, `"   B. "`, etc.) and the option letter as tag.
6. `QKEY = qBank(q + 5)` — stores the correct answer letter from the sixth bank entry.
7. Call `markQuestionLines()`.

---

### `addWrapped(lead, text, tag)` — Word-Wrap to Subfile Lines

**Inputs:**
- `lead` (varchar, up to 6 chars) — prefix for the first line of this text block.
- `text` (char 92) — raw text to wrap; right-trimmed before processing.
- `tag` (char 1) — tag character to stamp into `LINEOPT` for every line produced.

**State written to:** `lines(1..6)` (overlay of `LINE1`–`LINE6`, each 78 chars), `LINEOPT`, `used`.

**Logic:**
- `rest = %trimr(text)` (right-trimmed, stored as varchar up to 92 chars).
- `prefix = lead`.
- **Wrap loop** (while `len(rest) > 78 − len(prefix)`):
  - Find the rightmost space in `rest` within positions 1 to `78 − len(prefix) + 1` using `%scanr`.
  - `used += 1`; `lines(used) = prefix + substr(rest, 1, p − 1)` — write the portion up to but not including that space.
  - `LINEOPT[used] = tag`.
  - `rest = substr(rest, p + 1)` — remainder starts after the found space.
  - `prefix` is replaced by `substr(INDENT, 1, len(lead))` — a continuation indent of the same width as `lead`, taken from the 6-space constant `INDENT`.
- After loop: `used += 1`; `lines(used) = prefix + rest`; `LINEOPT[used] = tag` — writes the final (or only) line.

**Overflow risk:** If more than 6 lines are needed across all five text blocks of a question (question text + 4 options), `used` would exceed 6 and write beyond the bounds of the `lines` array. The question bank data in the source is sized such that this does not occur for any of the 20 questions.

---

### `markQuestionLines()` — Setting Line-Type Indicators

For `i = 1` to `6` (the length of `LINEOPT`):
- `*in(60 + i)` is set ON if `LINEOPT[i] = ' '` (the line is question/heading text), OFF otherwise.

This sets `*in61`–`*in66` and is called both during `layoutQuestion()` (for initial display) and at the start of each subfile record read inside `checkAnswers()` (to restore line-type indicators before setting the color indicators).

---

### `checkAnswers()` — Validation and Scoring

Called when the user presses Enter and the round has not yet been marked.

#### Pass 1: Answer Validation

For `rrn = 1` to `5`:
- `chain rrn QUIZSFL` — reads the subfile record directly by relative record number. The keyed record itself is the one being processed; no next-record looping occurs.
- `markQuestionLines()` — restores `*in61`–`*in66`.
- **Invalid answer check:** `*in33 = %check(LETTERS : ANSWER) > 0`. `%CHECK(LETTERS : ANSWER)` returns the position of the first character in `ANSWER` that is NOT in `'ABCD'`. If greater than zero, the answer contains an invalid character (including a space — a blank answer is invalid).
- If `*in33` is ON and this is the first invalid question found (`firstBad = 0`): `firstBad = rrn`.
- `update QUIZSFL` — writes the updated record (with `*in33` controlling the reverse-image/cursor attribute on `ANSWER`) back to the subfile.

**If any answer was invalid** (`firstBad > 0`):
- `*in35 = *on` — MSG turns red.
- `RCDNBR = firstBad` — scroll to the first question with a bad answer.
- `MSG = 'Question ' + firstBad + ': type A, B, C or D.'`
- `return` — exits `checkAnswers()` without scoring. The main loop redisplays the screen.

#### Pass 2: Scoring (reached only if all 5 answers are valid)

For `rrn = 1` to `5`:
- `chain rrn QUIZSFL`.
- `markQuestionLines()`.
- `*in31 = (ANSWER = QKEY)` — true if the user's answer matches the correct answer key.
- `*in32 = NOT *in31` — true if incorrect.
- `*in40 = *on` — protect the ANSWER field (applies to all records; once set, remains ON through all iterations).
- For `i = 1` to `6`:
  - `*in(50 + i) = (LINEOPT[i] = QKEY)` — ON if this line belongs to the correct answer option.
  - `*in(70 + i) = *in32 AND (LINEOPT[i] = ANSWER)` — ON if the answer was wrong AND this line belongs to the user's chosen (wrong) answer.
- **Mark field:**
  - Correct: `MARK = 'OK'`; `right += 1`.
  - Incorrect: `MARK = 'X  Answer: ' + QKEY` — reveals the correct letter.
- `update QUIZSFL`.

#### Score record write

After all 5 records are processed:
- `SCTIME = %timestamp()` — current system timestamp.
- `SCUSER = jobUser` — current job's user profile (from PSDS, char 10).
- `SCSCORE = right` — number of correct answers (integer 0–5), stored in `SCSCORE` which is declared `1S 0` (1-digit packed decimal, no decimal positions) in QUIZSCORE.PF. The value 0–5 fits within 1 packed digit.
- `write SCORER` — appends the score record to QUIZSCORE. QUIZSCORE is opened `usage(*output)` only; the program never reads from it.

#### Post-scoring state

- `marked = *on` — prevents re-submission on subsequent Enter presses.
- `*in35 = *off` — MSG in default color.
- `RCDNBR = 1` — scroll to first question.
- `SCORE = 'Score: ' + right + ' of 5'` — e.g., `'Score: 3 of 5'`, displayed at row 1 col 66 in blue.
- `MSG = 'Press the New Questions button for new questions.'`

---

### QUIZSCORE Physical File (QUIZSCORE.PF)

Record format `SCORER`, keyed on `SCTIME` + `SCUSER` (composite ascending key):

| Field | Type | Length | Description |
|---|---|---|---|
| `SCTIME` | Timestamp (Z) | — | Date and time the round was completed |
| `SCUSER` | Character | 10A | Job user profile |
| `SCSCORE` | Packed decimal | 1S 0 | Score: number correct out of 5 |

---

### Indicator Reference Summary

| Indicator(s) | Set by | Meaning |
|---|---|---|
| `*in03` | Exit action | User clicked Exit |
| `*in05` | New Questions action | User clicked New Questions |
| `*in31` | `checkAnswers()` per record | ANSWER = QKEY (correct) |
| `*in32` | `checkAnswers()` per record | ANSWER ≠ QKEY (incorrect) |
| `*in33` | `checkAnswers()` pass 1 per record | Answer is invalid (not A/B/C/D) |
| `*in35` | `checkAnswers()`, `newRound()` | ON = show MSG in red (validation error) |
| `*in40` | `checkAnswers()` pass 2 | ON = protect ANSWER field after scoring |
| `*in51`–`*in56` | `checkAnswers()` pass 2 per line | Line belongs to correct answer option |
| `*in61`–`*in66` | `markQuestionLines()` per line | Line is question text (LINEOPT tag = `' '`) |
| `*in71`–`*in76` | `checkAnswers()` pass 2 per line | Answer wrong AND line belongs to chosen wrong answer |
| `*in90` | `newRound()` | ON = clear subfile; OFF = display subfile |
| `*in91` | `newRound()` | ON = enable SFLEND(*MORE) indicator |

---

### Noteworthy Behaviors

- **No re-scoring:** After scoring (`marked = *on`), pressing Enter does nothing visible — the display is re-written and re-read but `checkAnswers()` is not called again. The user must click New Questions (new round) or Exit. This is a silent no-op that could surprise a developer expecting Enter to always trigger an action.

- **Score always appended:** Every completed valid submission writes a new QUIZSCORE record. There is no deduplication, update, or check for prior scores for the same user. Duplicate scores for the same user at the same timestamp are theoretically possible if the clock resolution allows.

- **QUIZSCORE is write-only:** The program never reads from QUIZSCORE; it is declared `usage(*output)`. No history is displayed to the user.

- **`seed` is program-persistent:** The `seed` variable is a module-level `int(10)` initialized to `0`. `CEERAN0` updates it in place on each call. Because the program runs in a `*new` activation group, `seed` resets to 0 on every program invocation, but it advances across all CEERAN0 calls within a single invocation (across multiple rounds). This means two consecutive rounds in the same program call will produce different random sequences even though the initial seed is always 0.

- **`*in61`–`*in66` are not reset in `newRound()`:** They are left as-is and re-set correctly by `markQuestionLines()` during each question's `layoutQuestion()` call. There is no gap because `layoutQuestion()` always calls `markQuestionLines()` after populating `LINEOPT`.

- **The `textLines` data structure overlap:** `LINE1`–`LINE6` are declared as individual subfields in the `textLines` data structure, and `lines` is a 6-element array declared `like(LINE1) dim(6) pos(1)` overlaying the same storage. Any write to `lines(n)` writes directly to `LINEn`. The declared length of each `LINEn` / `lines(n)` element is 78 characters (matching the display file field width).

- **`QUIZFTR` is written (not exfmt'd) before each `exfmt QUIZCTL`:** Because `QUIZFTR` has `OVERLAY`, it draws over the existing screen without clearing it; `QUIZCTL` (also `OVERLAY`) then does the interactive exfmt. The footer is static each loop iteration.

- **`SFLPAG(3)` with `SFLSIZ(5)`:** Only 3 questions appear on screen at once. Records 4 and 5 require scrolling. The `*in91 = *on` / `SFLEND(*MORE)` combination causes `+++ MORE +++` to appear at the bottom of the subfile when the last page (records 4–5) is not yet in view.


# QUIZPGM Business Logic Extraction — Part 3

## Data Value Mappings

### Field: `MARK`

The `MARK` field (12A, output only, subfile record `QUIZSFL`) communicates the outcome of each question after answers are checked.

- **`' '` (single space)** — *No answer marked yet.*
  Set at the start of every new round; the field is blank until the user submits answers for checking.

- **`'OK'`** — *User's answer is correct.*
  Set when `ANSWER = QKEY`; the field is displayed in green (indicator 31 ON).

- **`'X  Answer: ' + QKEY`** — *User's answer is wrong; shows the correct letter.*
  Set when `ANSWER ≠ QKEY`; the full value is 12 characters (e.g. `X  Answer: D`), displayed in red (indicator 32 ON).

---

### Field: `ANSWER`

The `ANSWER` field (1A, input/output, subfile record `QUIZSFL`) captures the user's choice for each question.

- **`' '` (single space)** — *Field cleared; no answer entered.*
  Explicitly set to a space for every subfile row when building a new round, so no stale answer carries forward.

- **`'A'`, `'B'`, `'C'`, or `'D'`** — *A valid answer selection.*
  These are the only characters accepted; any other character (including a blank or space) fails the `%check(LETTERS : ANSWER)` validation and triggers an error.

---

### Field: `MSG`

The `MSG` field (38A, output only, record `QUIZFTR`) shows the instruction or error message at the bottom of the screen.

- **`'Type A, B, C or D for each question.'`** — *Default prompt at the start of each round.*
  Set in `newRound()` so the user knows what input is expected before any submission.

- **`'Question N: type A, B, C or D.'`** — *Validation error prompt (N = question number).*
  Set in `checkAnswers()` when at least one question has a missing or invalid answer; indicator 35 is turned ON so the message appears in red.

- **`'Press the New Questions button for new questions.'`** — *Post-scoring prompt.*
  Set in `checkAnswers()` after all answers have been successfully validated and marked; indicator 35 is turned OFF so the message appears in its default colour.

---

### Field: `SCORE`

The `SCORE` field (13A, output only, record `QUIZCTL`) shows the user's result in the top-right corner of the screen.

- **`' '` (single space)** — *No score available.*
  Set at the start of every new round before any submission.

- **`'Score: N of 5'`** — *Final score after checking (N = 0–5).*
  Built as `'Score: ' + %char(right) + ' of 5'`; the denominator 5 is always literal and matches the `PICK` constant.

---

### Field: `LINE1`–`LINE6` (colour states, subfile record `QUIZSFL`)

Each display line (78A, output only) is coloured according to three indicators per line position *i* (indicators 5*i*, 6*i*, 7*i*):

- **Correct-answer line** (indicator 5*i* ON) — *Displayed in white with reverse image (DSPATR(RI)).*
  Applied after scoring when the line's tag (`LINEOPT` character *i*) matches the correct answer key `QKEY`.

- **User's wrong-answer line** (indicator 5*i* OFF, 7*i* ON) — *Displayed in red.*
  Applied after scoring when the answer is wrong (`*in32` ON) and the line tag matches the user's `ANSWER`.

- **Normal/question-text line** (indicators 5*i*, 6*i*, 7*i* all OFF) — *Displayed in green.*
  Any used line that is neither the correct-answer nor the wrong-answer line; this is the default state before and after scoring for question and non-highlighted answer lines.

- **Unused/blank line** (indicator 6*i* ON) — *No colour attribute applied.*
  Lines beyond the text of the current question are tagged with a blank in `LINEOPT`; no `COLOR` keyword is conditioned solely on 6*i*, so the line renders in the terminal's default colour.

---

## Business Constants

- **Question bank pool size** — `` `BANK_SIZE = 20` `` — *Defines how many distinct questions exist in the compiled-in question bank.*
  Changing this value requires a matching number of question entries in the `**ctdata qBank` section (each occupying exactly `LINES_PER_Q` = 6 lines).

- **Questions per round** — `` `PICK = 5` `` — *The number of questions randomly selected and displayed per quiz round.*
  This value also controls the subfile size (`SFLSIZ(0005)`), the score denominator in `SCORE`, and the maximum value storable in `SCSCORE` (1 digit, so PICK must not exceed 9).

- **Lines per question in the data bank** — `` `LINES_PER_Q = 6` `` — *Each question occupies exactly 6 consecutive entries in `qBank`: line 1 = question text, lines 2–5 = answer options A–D in order, line 6 = correct answer letter.*
  Changing this value breaks the index arithmetic `(pool(rrn) - 1) * LINES_PER_Q + 1` used to locate each question.

- **Valid answer characters** — `` `LETTERS = 'ABCD'` `` — *The four characters that are both printed as option labels and used as the only accepted answer values.*
  Changing this constant simultaneously changes displayed labels (via `%subst(LETTERS:i:1)`) and the set of values accepted by `%check(LETTERS:ANSWER)`, so both label display and validation stay in sync.

- **Wrap-continuation indent width** — `` `INDENT = '      '` `` (6 spaces) — *The prefix applied to continuation lines when question or answer text wraps beyond the display width.*
  Its declared length sets the maximum leading-space width; it must be at least as long as the longest `lead` argument passed to `addWrapped` (currently 6 characters: `'   X. '`).

- **Score denominator literal** — `` `'Score: ' + %char(right) + ' of 5'` `` — *The string `' of 5'` is hardcoded in `checkAnswers()`; it does not reference `PICK` at runtime.*
  If `PICK` is changed, this literal must be manually updated to match, or the displayed score denominator will be wrong.

---

## Field Constraints

### Field: `ANSWER`

- **length** — *Exactly 1 character.*
  The field is declared `1A` in the subfile; only a single letter can be entered per question.

- **pattern** — *Must be one of `A`, `B`, `C`, or `D` (the characters in `LETTERS`).*
  Validated in `checkAnswers()` via `%check(LETTERS : ANSWER) > 0`; any character outside this set (including a blank or space) sets indicator 33 ON and counts the question as unanswered.

- **initialization** — *Cleared to a single space at the start of every new round.*
  `ANSWER = ' '` is set explicitly in `newRound()` before each subfile row is written, ensuring no stale value from a previous round is carried into the new one.

- **other** — *Protected (read-only) when indicator 40 is ON (post-marking state).*
  `DSPATR(PR)` is conditioned on indicator 40; once answers have been marked, the user cannot alter them until a new round begins.

- **other** — *Reverse image with cursor positioned when indicator 33 is ON (invalid answer).*
  `DSPATR(RI PC)` highlights the offending field and moves the cursor to it, directing the user to correct the invalid entry.

---

### Field: `SCSCORE`

- **length** — *1 packed decimal digit, 0 decimal places (`1S 0` in `QUIZSCORE.PF`).*
  Stores whole-number scores only; fractional scores are not applicable in this quiz.

- **range** — *Business-valid range is 0–5, constrained by `PICK = 5`.*
  The field can physically hold 0–9, but the program never writes a value greater than the number of questions per round (5).

---

### Field: `SCTIME`

- **format** — *IBM i timestamp (`Z` data type, 26-character ISO timestamp format).*
  Set via `%timestamp()` at the moment answers are checked, capturing the exact date and time the round was completed.

---

### Field: `SCUSER`

- **length** — *10 characters.*
  Matches the IBMi job user profile name length; populated from the Program Status Data Structure field `jobUser` (positions 254–263 of `psds`).

---

### Field: `MSG`

- **length** — *38 characters.*
  The longest message written by the program is `'Question N: type A, B, C or D.'` (up to 31 characters for single-digit question numbers), well within this limit.

- **other** — *Displayed in red when indicator 35 is ON; in default colour when indicator 35 is OFF.*
  Indicator 35 is ON only when a validation error exists (one or more invalid answers), turning the message visually distinct from the normal instructional prompt.

---

### Field: `RCDNBR`

- **initialization** — *Set to `1` at the start of every new round and after successful scoring.*
  Scrolls the subfile back to the first question so the user always sees question 1 at the top after a round resets or after marks are applied.

- **other** — *Set to `firstBad` (the subfile RRN of the first invalid answer) when a validation error is found.*
  Scrolls the subfile so the first unanswered or invalid question is visible, allowing the user to correct it without manually scrolling.

---

### Field: `LINE1`–`LINE6`

- **length** — *Each line is 78 characters, output only.*
  Lines are sized to fill columns 2–79 of the 80-column display (`DSPSIZ(24 80 *DS3)`), leaving a 1-column margin on each side.

- **initialization** — *All six line fields in `textLines` are cleared to spaces at the start of `layoutQuestion()`.*
  Prevents text from a longer previous question bleeding into a shorter new one when the subfile row is reused.


# QUIZPGM Business Logic Summary

## User Interface

### Quiz Screen

**Type:** subfile — **Category:** standalone

The quiz screen is the program's only user interface. It is built from three record formats rendered together: `QUIZFTR` (a footer overlay, written with a plain WRITE immediately before each EXFMT), `QUIZCTL` (the subfile control record, which drives the EXFMT interaction), and `QUIZSFL` (the subfile records themselves). The screen is displayed on a 24×80 terminal (DSPSIZ 24 80 \*DS3).

**Layout overview:**
- Row 1, col 2: static literal "X-MODERNIZE AI DEMO" in blue.
- Row 1, col 66: `SCORE` (13A output) — blank during a round; shows "Score: N of 5" in blue after marking.
- Rows 2–8 (per subfile page slot): question and answer content from `QUIZSFL` (see below).
- Row 24: static action labels ("Enter=Check", "New Questions", "Exit") in blue, followed by `MSG` (38A output) at col 42.

**Subfile behaviour:**
The subfile `QUIZSFL` holds exactly 5 records (`SFLSIZ(0005)`, one per question selected for the round). The `SFLEND(*MORE)` indicator (*in91) is always set ON after a new round, so the scroll indicator is shown while fewer than all 5 records are visible. `RCDNBR` (hidden 4S 0, keyed as `SFLRCDNBR`) controls which record the subfile is positioned to on display. At the start of each round and after successful marking, `RCDNBR` is set to 1. On a validation error, it is set to the first offending question number so the subfile scrolls to that record.

**Each subfile record (`QUIZSFL`) contains:**
- `QKEY` (1A, hidden): the correct answer letter for this question.
- `LINEOPT` (6A, hidden): a 6-character tag string, one character per display line; the character is the answer option letter (A/B/C/D) for lines that belong to an answer choice, or a space for question-text lines and unused slots.
- `LINE1`–`LINE6` (each 78A, output): word-wrapped display lines at rows 2–7 within the subfile slot, starting at col 2. Up to 6 lines display the question number/text and four answer options; unused lines are blank.
- `ANSWER` (1A, both input and output): the user's answer input, at row 8, col 18 within the slot, preceded by the static label "Your answer:" in white.
- `MARK` (12A, output): the result indicator at row 8, col 21.

**Field states and display attributes (QUIZSFL):**

| Field | Editable | Condition | Attribute applied |
|---|---|---|---|
| `ANSWER` | Yes (editable) | *in40=OFF (default, during answer entry) | Normal input |
| `ANSWER` | No (protected) | *in40=ON (answers have been marked) | DSPATR(PR) — input blocked |
| `ANSWER` | — | *in33=ON (invalid answer for this row) | DSPATR(RI PC) — reverse image, cursor positioned |
| `MARK` | No | *in31=ON (this answer is correct) | COLOR(GRN) |
| `MARK` | No | *in32=ON (this answer is wrong) | COLOR(RED) |

**LINE1–LINE6 color rules** (same logic for all six lines; for line *n*, the relevant indicators are IN5*n*, IN6*n*, IN7*n*):

| Condition | Visual result | Business meaning |
|---|---|---|
| IN5*n*=ON | COLOR(WHT) + DSPATR(RI) | This line belongs to the correct answer option |
| IN5*n*=ON OR (IN7*n*=ON AND IN6*n*=ON) | COLOR(WHT) | (The OR branch is logically unreachable: IN7*n* marks a wrong-answer line and IN6*n* marks a blank/unused line; these cannot both be true simultaneously. COLOR(WHT) therefore applies only via IN5*n*.) |
| IN5*n*=OFF AND IN7*n*=ON | COLOR(RED) | This line belongs to the answer option the user chose, and it is wrong |
| IN5*n*=OFF AND IN7*n*=OFF AND IN6*n*=OFF | COLOR(GRN) | Active answer option line (neither correct nor the user's wrong choice) |
| IN6*n*=ON (and IN5*n*=OFF, IN7*n*=OFF) | No color attribute | Question-text line or unused display slot |

Before any marking takes place (fresh round or after a validation error), indicators IN51–56 and IN71–76 are all OFF. In that state, active answer option lines (IN6*n*=OFF) display in COLOR(GRN) and question-text / unused lines (IN6*n*=ON) display with no special color.

The indicator assignments that drive these attributes are:
- IN5*n* (51–56): set ON in `checkAnswers` pass 2 when `LINEOPT[n] = QKEY` — i.e., this display line belongs to the correct answer option.
- IN6*n* (61–66): set ON in `markQuestionLines` when `LINEOPT[n] = ' '` — i.e., this display slot is a question-text line or unused.
- IN7*n* (71–76): set ON in `checkAnswers` pass 2 when the overall answer is wrong (*in32=ON) AND `LINEOPT[n] = ANSWER` — i.e., this line belongs to the option the user wrongly chose.

**MSG field color:**
- `MSG` displays in COLOR(RED) when *in35=ON (a validation error is active); it displays in the terminal default color otherwise.

**Actions and navigation:**

| Action | Indicator | Behavior |
|---|---|---|
| Check (Enter) | (none / default) | If answers have already been marked (`marked=*on`), does nothing (loop simply redisplays). Otherwise calls `checkAnswers()`. |
| New Questions button | *in05 | Starts a new round: clears the subfile, selects 5 new random questions, resets all state. |
| Exit button | *in03 | Exits the program (`*inlr=*on`). |

The screen is reached directly when the program is called; it is not invoked from any other screen or menu within this program.

---

## Error Handling

- **Invalid answer character (*in33 / *in35)** — *User entered a character other than A, B, C, or D in an ANSWER field*
  Triggered during `checkAnswers()` validation pass when `%check(LETTERS : ANSWER) > 0` is true for any subfile row (LETTERS = 'ABCD'). A blank or space in ANSWER also fails this check (space is not in 'ABCD'). The first offending question number is stored in `firstBad`.
  Resolution: The program sets *in35=ON (MSG turns red), positions the subfile to the first invalid row (`RCDNBR = firstBad`), highlights that row's ANSWER field in reverse image with cursor positioned (*in33=ON via DSPATR(RI PC)), and sets `MSG` to `'Question N: type A, B, C or D.'`. The second marking pass is skipped entirely and no score is written. The user must correct the ANSWER field and press Enter again. *in35 is cleared and *in33 reset on the next successful validation pass.

No other explicit error handling is coded in the program. The following failure scenarios produce unhandled escape messages that propagate to the calling environment:

- **CEERAN0 API failure** — The random-number API is called with `*omit` for its feedback parameter, so any hard failure raises an unhandled escape message that propagates to the interactive job or calling program.
- **Display file I/O failure** — No file-error indicators or `%error` checks surround WRITE, EXFMT, CHAIN, or UPDATE operations against QUIZDSPF. Any I/O failure results in an unhandled CPF or MCH escape message.
- **QUIZSCORE output failure** — The WRITE to QUIZSCORE (record format SCORER) is not guarded. A failure (e.g., authority problem, file not found) produces an unhandled escape message; no score is recorded and the program abnormally terminates.