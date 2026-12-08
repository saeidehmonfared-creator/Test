/**
 * Legacy program: QUIZPGM
 * Display File: QUIZDSPF
 */
import React, { useState, useEffect, useRef, useCallback } from 'react';
import { quizScoreApiService } from '../../api/quizscore/quiz-score-api';
import type {
  QuizScoreRoundDto,
  QuizScoreCheckAnswersResultDto,
  QuizScoreQuestionDto,
  QuizScoreQuestionResultDto,
} from '../../types/quizscore';
import { QuizScoreAnswerOption } from '../../types/quizscore';
import { PageLayout } from '../common/PageLayout/PageLayout';
import { useNavigation } from '../../hooks/useNavigation';
import { ROUTES } from '../../routes';

// Dual-mode: onCancel provided → dialog mode; absent → page mode (navigate to ROUTES.MENU)
interface QuizScreenProps {
  onCancel?: () => void;
}

// Derives the Tailwind CSS class for a single display line after scoring.
// Maps RPG indicators IN5n / IN6n / IN7n to CSS classes.
// lineTag: character from lineOptionTags ('A'–'D' or ' ')
// correctKey: correct answer letter for this question
// userAnswer: user's submitted answer letter
// isCorrect: whether user's answer was correct
// scored: whether the round has been fully scored
const getLineClassName = (
  lineTag: string,
  correctKey: string,
  userAnswer: string,
  isCorrect: boolean,
  scored: boolean
): string => {
  if (!scored) {
    // Before scoring: option lines green, question-text lines default
    if (lineTag !== ' ' && lineTag !== '') {
      return 'text-green-600'; // RPG: COLOR_GRN — unchosen option
    }
    return ''; // question-text / unused
  }
  // Post-scoring
  if (lineTag === correctKey) {
    // RPG: IN5n ON → COLOR_WHT + DSPATR(RI)
    // Per HOW TO INTERPRET COLORS: WHITE = use default text (not white text); REVERSE_IMAGE = highlighted bg
    return 'bg-gray-100 font-semibold text-gray-700';
  }
  if (!isCorrect && lineTag === userAnswer) {
    // RPG: IN7n ON (IN5n OFF) → COLOR_RED
    return 'text-red-600';
  }
  if (lineTag !== ' ' && lineTag !== '') {
    // RPG: IN5n OFF, IN7n OFF, IN6n OFF → COLOR_GRN
    return 'text-green-600';
  }
  // RPG: IN6n ON → question-text / unused slot — no color attribute
  return '';
};

export const QuizScreen: React.FC<QuizScreenProps> = ({ onCancel }) => {
  // RPG: 5-record subfile QUIZSFL populated by newRound()
  const [round, setRound] = useState<QuizScoreRoundDto | null>(null);

  // RPG field: ANSWER (1A, BOTH) — user's answer per question number (1–5)
  const [answers, setAnswers] = useState<Record<number, string>>({});

  // RPG: result state from checkAnswers()
  const [checkResult, setCheckResult] = useState<QuizScoreCheckAnswersResultDto | null>(null);

  // RPG: 'marked' boolean — prevents re-submission after scoring
  const [isScored, setIsScored] = useState<boolean>(false);

  // Loading guard — prevents duplicate API calls
  const [isLoading, setIsLoading] = useState<boolean>(false);

  // RPG field: MSG (38A, QUIZFTR) — instruction or error message
  const [instructionMessage, setInstructionMessage] = useState<string>(
    'Type A, B, C or D for each question.'
  );

  // RPG: *in35 — ON when MSG should be red (validation error state)
  const [isMsgError, setIsMsgError] = useState<boolean>(false);

  // RPG field: SCORE (13A, QUIZCTL) — score display, blank until scored
  const [scoreDisplay, setScoreDisplay] = useState<string>('');

  // Refs for scroll-to-invalid behavior (RPG: RCDNBR = firstBad)
  const questionRefs = useRef<Record<number, HTMLDivElement | null>>({});

  const { navigateWithHistory } = useNavigation();

  // RPG: newRound() — called on startup and on New Questions click
  const loadNewRound = useCallback(async () => {
    setIsLoading(true);
    try {
      const newRound = await quizScoreApiService.startQuizRound();
      setRound(newRound);
      setAnswers({});                                      // RPG: ANSWER = ' ' each row
      setCheckResult(null);
      setIsScored(false);                                  // RPG: marked = *off
      setScoreDisplay('');                                 // RPG: SCORE = ' '
      setInstructionMessage(newRound.instructionMessage);  // RPG: MSG = 'Type A, B, C or D...'
      setIsMsgError(false);                                // RPG: *in35 = *off
    } finally {
      setIsLoading(false);
    }
  }, []);

  // RPG: program startup — newRound() called unconditionally on first entry
  useEffect(() => {
    loadNewRound();
  }, [loadNewRound]);

  // RPG field: ANSWER (1A, BOTH, subfile QUIZSFL)
  // No save happens here — save only occurs via handleCheckAnswers (Check button)
  const handleAnswerChange = (questionNumber: number, value: string) => {
    const upper = value.toUpperCase().slice(0, 1);
    setAnswers(prev => ({ ...prev, [questionNumber]: upper }));
  };

  // RPG: triggered when Enter is pressed while marked = *off
  // No-op when isScored (*in03 flow: "loop simply redisplays")
  const handleCheckAnswers = async () => {
    if (isScored || isLoading || !round) return;

    const answerEntries = round.questions.map(q => ({
      questionNumber: q.questionNumber,
      userAnswer: (answers[q.questionNumber] ?? '') as QuizScoreAnswerOption,
    }));

    setIsLoading(true);
    try {
      const result = await quizScoreApiService.checkAnswers({ answers: answerEntries });
      setCheckResult(result);

      if (result.validationErrors && result.validationErrors.length > 0) {
        // RPG: Pass 1 — validation failure
        setIsMsgError(true);                              // RPG: *in35 = *on
        setInstructionMessage(result.validationErrors[0].errorMessage);
        setIsScored(false);
        if (result.firstInvalidQuestionNumber != null) {
          // RPG: RCDNBR = firstBad
          const ref = questionRefs.current[result.firstInvalidQuestionNumber];
          if (ref) {
            ref.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
          }
        }
      } else {
        // RPG: Pass 2 — all valid, scoring complete, score record written
        setIsMsgError(false);                            // RPG: *in35 = *off
        setIsScored(true);                               // RPG: marked = *on
        setScoreDisplay(result.scoreDisplay ?? '');      // RPG: SCORE = 'Score: N of 5'
        setInstructionMessage(
          result.instructionMessage ??
          'Press the New Questions button for new questions.'
        );
        // RPG: RCDNBR = 1
        const firstRef = questionRefs.current[1];
        if (firstRef) {
          firstRef.scrollIntoView({ behavior: 'smooth', block: 'start' });
        }
      }
    } finally {
      setIsLoading(false);
    }
  };

  // RPG: *in05 — New Questions button
  const handleNewQuestions = () => {
    if (isLoading) return;
    loadNewRound();
  };

  // RPG: *in03 — Back button (exits program; no save)
  const handleBack = () => {
    if (onCancel) {
      onCancel();  // dialog mode
    } else {
      navigateWithHistory(ROUTES.MENU);  // page mode — navigate to calling environment
    }
  };

  // Returns true if question answer was flagged invalid by last checkAnswers (RPG: *in33)
  const isAnswerInvalid = (questionNumber: number): boolean => {
    if (!checkResult?.validationErrors) return false;
    return checkResult.validationErrors.some(e => e.questionNumber === questionNumber);
  };

  // Returns scoring result for a question after a successful scoring pass
  const getQuestionResult = (questionNumber: number): QuizScoreQuestionResultDto | null => {
    if (!checkResult?.questionResults) return null;
    return checkResult.questionResults.find(r => r.questionNumber === questionNumber) ?? null;
  };

  // Header buttons: Check, New Questions, Back
  // RPG function key mapping: Enter=Check, F5=New Questions, F3=Back
  // Order: [Check] [New Questions] [Back] — Back must be last (rightmost)
  const headerButtons = [
    {
      key: 'check',
      label: 'Check',                                   // RPG Enter — "Check answers"
      onClick: handleCheckAnswers,
      disabled: isLoading || isScored,
      variant: 'primary' as const,
      actionType: 'regular' as const,
    },
    {
      key: 'new-questions',
      label: 'New Questions',                           // RPG F5 — "New questions"
      onClick: handleNewQuestions,
      disabled: isLoading,
      variant: 'secondary' as const,
      actionType: 'regular' as const,
    },
    {
      key: 'back',
      label: 'Back',                                    // RPG F3 — "Back" (exits)
      onClick: handleBack,
      disabled: isLoading,
      variant: 'secondary' as const,
      actionType: 'regular' as const,
    },
  ];

  return (
    <PageLayout
      pageTitle="X-MODERNIZE AI DEMO"
      headerButtons={headerButtons}
      isLoading={isLoading}
    >
      {/* RPG field: SCORE (13A, OUTPUT, row 1 col 66, blue, QUIZCTL)
          Shown in blue; blank until a successful scoring pass.
          Per HOW TO INTERPRET COLORS: BLUE → text-blue-600 */}
      {scoreDisplay.trim() !== '' && (
        <div className="flex justify-end mb-2">
          <span className="text-blue-600 font-semibold text-sm">
            {scoreDisplay}
          </span>
        </div>
      )}

      {/* Questions — RPG: QUIZSFL subfile, 5 records (SFLSIZ=5, SFLPAG=3) */}
      <div className="space-y-6">
        {round?.questions.map((question: QuizScoreQuestionDto) => {
          const qResult = getQuestionResult(question.questionNumber);
          // After scoring, use result display lines (which carry final lineOptionTags)
          const displayLines = qResult ? qResult.displayLines : question.displayLines;
          const lineOptionTags = qResult ? qResult.lineOptionTags : question.lineOptionTags;
          const correctKey = qResult
            ? qResult.correctAnswerKey
            : '';
          const userAns = qResult
            ? qResult.userAnswer
            : (answers[question.questionNumber] ?? '');
          const isQCorrect = qResult ? qResult.correct : false;
          // RPG field: MARK (12A, OUTPUT) — 'OK' or 'X  Answer: x', blank before scoring
          const mark = qResult ? qResult.answerResultMark : '';
          const invalid = isAnswerInvalid(question.questionNumber);

          return (
            <div
              key={question.questionNumber}
              className="card"
              ref={(el) => { questionRefs.current[question.questionNumber] = el; }}
            >
              {/* RPG: LINE1–LINE6 (each 78A, OUTPUT, rows 2–7 of subfile slot)
                  Word-wrapped display lines. Each line colored per indicator logic. */}
              <div className="font-mono text-sm">
                {displayLines.map((line) => {
                  // lineIndex is 1-based; lineOptionTags is 0-indexed by (lineIndex - 1)
                  const lineTag = lineOptionTags[line.lineIndex - 1] ?? ' ';
                  const lineClass = getLineClassName(
                    lineTag,
                    correctKey,
                    userAns,
                    isQCorrect,
                    isScored
                  );
                  return (
                    <div
                      key={line.lineIndex}
                      className={`py-0.5 px-1 ${lineClass}`}
                    >
                      {line.text.trim() === '' ? '\u00A0' : line.text}
                    </div>
                  );
                })}
              </div>

              {/* Row 8 of subfile slot: "Your answer:" label + ANSWER input + MARK */}
              <div className="flex flex-wrap items-center gap-3 mt-3">
                {/* Static label — RPG: "Your answer:" at row 8 col 5, white
                    Per HOW TO INTERPRET COLORS: WHITE = default text; use dark for legibility */}
                <span className="text-sm font-medium text-gray-700">
                  Your answer:
                </span>

                {/* RPG field: ANSWER (1A, BOTH, row 8 col 18)
                    PROTECTED (*in40 ON) → disabled
                    REVERSE_IMAGE + POSITION_CURSOR (*in33 ON) → red error ring + autoFocus */}
                <input
                  type="text"
                  maxLength={1}
                  value={answers[question.questionNumber] ?? ''}
                  onChange={(e) =>
                    handleAnswerChange(question.questionNumber, e.target.value)
                  }
                  disabled={isScored}
                  autoFocus={
                    !isScored &&
                    checkResult?.firstInvalidQuestionNumber === question.questionNumber
                  }
                  className={[
                    'w-10 h-8 text-center uppercase border rounded px-1 text-sm font-mono',
                    isScored
                      ? 'bg-gray-100 text-gray-500 cursor-not-allowed'
                      : 'bg-white text-gray-900',
                    invalid
                      ? 'border-red-500 ring-2 ring-red-500 bg-red-50'
                      : 'border-gray-300 focus:border-blue-500 focus:ring-1 focus:ring-blue-500',
                  ].join(' ')}
                  aria-invalid={invalid}
                />

                {/* RPG field: MARK (12A, OUTPUT, row 8 col 21)
                    'OK' → green (*in31 ON, COLOR_GRN)
                    'X  Answer: x' → red (*in32 ON, COLOR_RED) */}
                {mark.trim() !== '' && (
                  <span
                    className={`text-sm font-semibold ${
                      isQCorrect ? 'text-green-600' : 'text-red-600'
                    }`}
                  >
                    {mark.trim()}
                  </span>
                )}

                {/* Per-question inline error (RPG: MSG when *in33 ON for this row) */}
                {invalid && checkResult?.validationErrors && (
                  <span className="text-xs text-red-600">
                    {checkResult.validationErrors.find(
                      (e) => e.questionNumber === question.questionNumber
                    )?.errorMessage}
                  </span>
                )}
              </div>
            </div>
          );
        })}
      </div>

      {/* RPG field: MSG (38A, OUTPUT, row 24 col 42, QUIZFTR)
          COLOR(RED) when *in35 ON (validation error); default color otherwise.
          Per HOW TO INTERPRET COLORS: RED → text-red-600 */}
      <div className="mt-6 pt-3 border-t border-gray-200">
        <span
          className={`text-sm ${isMsgError ? 'text-red-600' : 'text-gray-700'}`}
        >
          {instructionMessage}
        </span>
      </div>
    </PageLayout>
  );
};

export default QuizScreen;
