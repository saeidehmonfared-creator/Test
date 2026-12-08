package com.freschesolutions.w1_quiz.service.quizscore;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

import jakarta.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreAnswerEntryDto;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreAnswerOption;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreCheckAnswersRequestDto;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreCheckAnswersResultDto;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreDisplayLineDto;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScorePagedListDto;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreQuestionDto;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreQuestionResultDto;
import com.freschesolutions.w1_quiz.dto.quizscore.QuizScoreRoundDto;
import com.freschesolutions.w1_quiz.entity.QuizscoreEntity;
import com.freschesolutions.w1_quiz.exception.business.BusinessRuleException;
import com.freschesolutions.w1_quiz.mapper.quizscore.QuizScoreMapper;
import com.freschesolutions.w1_quiz.repository.QuizscoreRepository;
import com.freschesolutions.w1_quiz.tool.UserRequestContext;

@Service
@Transactional
public class QuizScoreServiceImpl implements QuizScoreService {

    private static final String PROGRAM_NAME = "QUIZPGM";
    private static final Logger log = LoggerFactory.getLogger(QuizScoreServiceImpl.class);

    private static final int BANK_SIZE = 20;
    private static final int PICK = 5;
    private static final int LINES_PER_Q = 6;
    private static final String LETTERS = "ABCD";
    private static final String INDENT = "      "; // exactly 6 spaces
    private static final int DISPLAY_WIDTH = 78;

    private static final String[] QBANK = {
        // Question 1 (indices 0-5)
        "What is the main role of X-Analysis in the modernization journey?",
        "It assigns X-Modernize AI user roles",
        "It downloads the converted application",
        "It processes customer payments",
        "It analyzes the application and creates App Areas",
        "D",
        // Question 2 (indices 6-11)
        "Why should an App Area be created instead of immediately modernizing the entire application?",
        "To remove the application's dependencies",
        "To modernize manageable, meaningful parts of the application",
        "To avoid analyzing the application",
        "To combine unrelated applications",
        "B",
        // Question 3 (indices 12-17)
        "Where do you obtain the information needed to connect X-Analysis with X-Modernize AI?",
        "Studio Project Details under App Areas",
        "Modernization Slice Conversion Summary",
        "Customer Portal Configuration under XA Integration",
        "Downloaded converted-code folder",
        "C",
        // Question 4 (indices 18-23)
        "How is the connection between X-Analysis and X-Modernize AI completed?",
        "By giving both products the same project name",
        "By downloading the config file from X-Modernize AI Studio and uploading it to X-Analysis",
        "By creating matching user passwords",
        "By downloading a completed Slice",
        "B",
        // Question 5 (indices 24-29)
        "What is the main purpose of the X-Modernize AI Customer Portal?",
        "To manage account information, configuration, and access to Studio",
        "To create and submit Modernization Slices",
        "To run the downloaded converted application",
        "To define application programs in X-Analysis",
        "A",
        // Question 6 (indices 30-35)
        "What is the main purpose of X-Modernize AI Studio?",
        "To manage invoices and payment methods",
        "To install X-Analysis on IBM i",
        "To manage Projects, App Areas, and Modernization Slices",
        "To create customer login credentials",
        "C",
        // Question 7 (indices 36-41)
        "Where do you configure your own LLM API for use with X-Modernize AI?",
        "Inside the downloaded converted code",
        "In Customer Portal Configuration under LLM API Keys",
        "Inside the Studio Project description",
        "Inside an X-Analysis App Area",
        "B",
        // Question 8 (indices 42-47)
        "What information is generally required when adding your own LLM API?",
        "Project name, App Area, and output folder",
        "Username, project status, and credit balance",
        "Repository name, Slice name, and description",
        "LLM provider, reference name, and API key",
        "D",
        // Question 9 (indices 48-53)
        "What LLM option is already available if a customer does not add their own API?",
        "The preconfigured Fresche LLM",
        "The Modernization Slice",
        "The X-Analysis repository",
        "The customer's Git provider",
        "A",
        // Question 10 (indices 54-59)
        "Which methods can be used to move an App Area from X-Analysis to X-Modernize AI?",
        "Customer Portal message or support ticket",
        "LLM API or converted-code download",
        "Direct upload to X-Modernize AI or download and upload a ZIP",
        "Email attachment or printed report",
        "C",
        // Question 11 (indices 60-65)
        "Where can you manually upload an exported App Area ZIP in X-Modernize AI Studio?",
        "On the Studio sign-in page",
        "On Project Details using Upload App Areas",
        "On the Conversion Summary page",
        "On the Customer Portal Account page",
        "B",
        // Question 12 (indices 66-71)
        "Where do uploaded App Areas appear within a Project?",
        "In the Application Areas (App Areas) section",
        "In the Account Balance section",
        "In the Customer Support section",
        "In the Transaction History section",
        "A",
        // Question 13 (indices 72-77)
        "What information does an App Area represent inside a Project?",
        "As a metadata entry showing selected programs, files, and modules",
        "As a payment record with a credit value",
        "As an automatically completed modernization",
        "As a separate X-Modernize AI user account",
        "A",
        // Question 14 (indices 78-83)
        "How many App Areas can be associated with a Project?",
        "One App Area for each X-Modernize AI user",
        "Exactly two App Areas per Project",
        "Only one App Area for the entire Project",
        "Multiple App Areas, based on what the application requires",
        "D",
        // Question 15 (indices 84-89)
        "Where are App Areas used during the X-Modernize AI modernization workflow?",
        "When creating an account password",
        "When purchasing modernization credits",
        "When configuring Customer Portal preferences",
        "When creating a Modernization Slice",
        "D",
        // Question 16 (indices 90-95)
        "How do you begin adding a Modernization Slice?",
        "Select Add LLM in the Customer Portal",
        "Select Download Converted Code",
        "Select Add Modernization under Project Details",
        "Select Initialize Repository in X-Analysis",
        "C",
        // Question 17 (indices 96-101)
        "What information is used to configure a new Modernization Slice?",
        "Account balance and transaction history",
        "Organization name and payment method",
        "Customer password and support-ticket number",
        "An App Area, unique name, description, and required settings",
        "D",
        // Question 18 (indices 102-107)
        "Where do you select the LLM to use for a particular modernization?",
        "While creating the App Area in X-Analysis",
        "While reviewing Customer Portal transactions",
        "During the Modernization Slice submission flow",
        "After downloading the converted code",
        "C",
        // Question 19 (indices 108-113)
        "How do you submit a Modernization Slice for conversion?",
        "Move it to the Customer Portal",
        "In the ready Slice, select Submit, and complete the choices",
        "Upload it as a new App Area",
        "Download it from Project Details",
        "B",
        // Question 20 (indices 114-119)
        "Where do you find the output after a Modernization Slice completes?",
        "From the completed Slice using its configured output option",
        "In the LLM API configuration page",
        "In the Customer Portal login history",
        "In the original X-Analysis App Area",
        "A"
    };

    private final QuizscoreRepository quizscoreRepository;
    private final QuizScoreMapper quizScoreMapper;

    public QuizScoreServiceImpl(QuizscoreRepository quizscoreRepository, QuizScoreMapper quizScoreMapper) {
        this.quizscoreRepository = quizscoreRepository;
        this.quizScoreMapper = quizScoreMapper;
    }

    // -------------------------------------------------------------------------
    // Private inner helper class for layout results
    // -------------------------------------------------------------------------

    private static class LayoutResult {
        final List<QuizScoreDisplayLineDto> displayLines;
        final String lineOptionTags;

        LayoutResult(List<QuizScoreDisplayLineDto> displayLines, String lineOptionTags) {
            this.displayLines = displayLines;
            this.lineOptionTags = lineOptionTags;
        }
    }

    // -------------------------------------------------------------------------
    // Public service methods (implements QuizScoreService interface)
    // -------------------------------------------------------------------------

    @Override
    public QuizScoreRoundDto startQuizRound() {
        int[] pool = new int[BANK_SIZE];
        for (int i = 0; i < BANK_SIZE; i++) {
            pool[i] = i + 1; // 1-based question numbers
        }

        Random random = new Random();
        List<QuizScoreQuestionDto> questions = new ArrayList<>(PICK);

        for (int rrn = 1; rrn <= PICK; rrn++) {
            double r = random.nextDouble();
            int j = rrn + (int) (r * (BANK_SIZE - rrn + 1));
            // Swap pool[rrn-1] with pool[j-1]
            int tmp = pool[rrn - 1];
            pool[rrn - 1] = pool[j - 1];
            pool[j - 1] = tmp;

            QuizScoreQuestionDto questionDto = buildQuestionDto(pool[rrn - 1], rrn);
            questions.add(questionDto);
        }

        QuizScoreRoundDto roundDto = new QuizScoreRoundDto();
        roundDto.setQuestions(questions);
        roundDto.setInstructionMessage("Type A, B, C or D for each question.");
        roundDto.setScoreDisplay(null);

        return roundDto;
    }

    @Override
    public QuizScoreCheckAnswersResultDto checkAnswers(
            QuizScoreCheckAnswersRequestDto quizScoreCheckAnswersRequestDto) {
        // Step 1 — Structural validation
        List<QuizScoreAnswerEntryDto> answers = quizScoreCheckAnswersRequestDto.getAnswers();
        if (answers == null || answers.size() != PICK) {
            throw new BusinessRuleException("Exactly " + PICK + " answers must be submitted.");
        }

        // Build map keyed by questionNumber and validate ranges
        Map<Integer, QuizScoreAnswerEntryDto> answerMap = new java.util.LinkedHashMap<>();
        for (QuizScoreAnswerEntryDto entry : answers) {
            int n = entry.getQuestionNumber();
            if (n < 1 || n > BANK_SIZE) {
                throw new BusinessRuleException("Invalid question number: " + n);
            }
            answerMap.put(n, entry);
        }
        if (answerMap.size() != PICK) {
            throw new BusinessRuleException("Exactly " + PICK + " answers must be submitted.");
        }

        // Step 2 — Scoring pass
        int right = 0;
        List<QuizScoreQuestionResultDto> questionResults = new ArrayList<>();

        for (QuizScoreAnswerEntryDto entry : answers) {
            int qNum = entry.getQuestionNumber();
            int base = (qNum - 1) * LINES_PER_Q;

            LayoutResult layout = buildDisplayLines(qNum, base);

            String correctKey = QBANK[base + 5].substring(0, 1).trim();
            QuizScoreAnswerOption correctAnswerKey = QuizScoreAnswerOption.fromValue(correctKey);

            String userAnswerStr = entry.getUserAnswer().getValue();
            boolean correct = userAnswerStr.equals(correctKey);
            if (correct) {
                right++;
            }

            String answerResultMark = correct ? "OK" : "X  Answer: " + correctKey;

            QuizScoreQuestionResultDto result = new QuizScoreQuestionResultDto();
            result.setQuestionNumber(qNum);
            result.setUserAnswer(entry.getUserAnswer());
            result.setCorrectAnswerKey(correctAnswerKey);
            result.setCorrect(correct);
            result.setAnswerResultMark(answerResultMark);
            result.setDisplayLines(layout.displayLines);
            result.setLineOptionTags(layout.lineOptionTags);

            questionResults.add(result);
        }

        // Step 3 — Persist score record
        String userId = UserRequestContext.getUsername();
        QuizscoreEntity entity = new QuizscoreEntity();
        entity.setScoreTime(LocalDateTime.now());
        entity.setScoreUser(userId);
        entity.setScore(right);
        quizscoreRepository.save(entity);

        // Step 4 — Build and return result DTO
        String scoreDisplay = "Score: " + right + " of 5";
        String instructionMessage = "Press the New Questions button for new questions.";

        QuizScoreCheckAnswersResultDto result = new QuizScoreCheckAnswersResultDto();
        result.setValidationErrors(Collections.emptyList());
        result.setFirstInvalidQuestionNumber(null);
        result.setQuestionResults(questionResults);
        result.setTotalCorrect(right);
        result.setScoreDisplay(scoreDisplay);
        result.setInstructionMessage(instructionMessage);

        return result;
    }

    @Override
    public QuizScorePagedListDto listScores(Integer page, Integer size, String sort, String scoreUser) {
        int pageNum = (page != null) ? page : 0;
        int pageSize = (size != null) ? size : 20;

        Sort sortObject;
        if (sort == null || sort.isBlank()) {
            sortObject = Sort.by(Sort.Direction.DESC, "scoreTime");
        } else {
            String[] parts = sort.split(",");
            String property = parts[0].trim();
            Sort.Direction direction = (parts.length > 1 && parts[1].trim().equalsIgnoreCase("asc"))
                    ? Sort.Direction.ASC
                    : Sort.Direction.DESC;
            sortObject = Sort.by(direction, property);
        }

        Pageable pageable = PageRequest.of(pageNum, pageSize, sortObject);

        String userFilter = (scoreUser != null && !scoreUser.isBlank()) ? scoreUser : null;
        Page<QuizscoreEntity> resultPage = quizscoreRepository.findByScoreUser(userFilter, pageable);

        return quizScoreMapper.toPagedListDto(resultPage);
    }

    // -------------------------------------------------------------------------
    // Private helper methods
    // -------------------------------------------------------------------------

    private QuizScoreQuestionDto buildQuestionDto(int bankQuestionNumber, int roundPosition) {
        int base = (bankQuestionNumber - 1) * LINES_PER_Q;
        LayoutResult layout = buildDisplayLines(bankQuestionNumber, base);

        QuizScoreQuestionDto dto = new QuizScoreQuestionDto();
        dto.setQuestionNumber(bankQuestionNumber);
        dto.setDisplayLines(layout.displayLines);
        dto.setLineOptionTags(layout.lineOptionTags);

        return dto;
    }

    private LayoutResult buildDisplayLines(int bankQuestionNumber, int base) {
        String[] lines = new String[6];
        for (int i = 0; i < 6; i++) {
            lines[i] = "";
        }
        char[] lineoptChars = new char[6];
        for (int i = 0; i < 6; i++) {
            lineoptChars[i] = ' ';
        }
        int used = 0;

        // Add question text
        String lead = bankQuestionNumber + ". ";
        String text = QBANK[base].stripTrailing();
        char tag = ' ';
        used = addWrapped(lines, lineoptChars, used, lead, text, tag);

        // Add options A, B, C, D
        for (int i = 1; i <= 4; i++) {
            String optionLetter = LETTERS.substring(i - 1, i);
            String optLead = "   " + optionLetter + ". ";
            String optText = QBANK[base + i].stripTrailing();
            char optTag = optionLetter.charAt(0);
            used = addWrapped(lines, lineoptChars, used, optLead, optText, optTag);
        }

        List<QuizScoreDisplayLineDto> displayLines = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            QuizScoreDisplayLineDto lineDto = new QuizScoreDisplayLineDto();
            lineDto.setLineIndex(i + 1);
            lineDto.setText(lines[i] != null ? lines[i] : "");
            lineDto.setLineTag(String.valueOf(lineoptChars[i]));
            displayLines.add(lineDto);
        }

        String lineOptionTags = new String(lineoptChars);
        return new LayoutResult(displayLines, lineOptionTags);
    }

    private int addWrapped(String[] lines, char[] lineoptChars, int used, String lead, String text, char tag) {
        String rest = text.stripTrailing();
        String prefix = lead;

        while (rest.length() > DISPLAY_WIDTH - prefix.length()) {
            int p = lastSpaceAt(rest, DISPLAY_WIDTH - prefix.length());
            if (p == -1) {
                p = DISPLAY_WIDTH - prefix.length();
            }
            String line = prefix + rest.substring(0, p);
            if (line.length() > DISPLAY_WIDTH) {
                line = line.substring(0, DISPLAY_WIDTH);
            }
            lines[used] = line.stripTrailing();
            lineoptChars[used] = tag;
            used++;
            rest = rest.substring(p + 1);
            prefix = INDENT.substring(0, lead.length());
        }

        lines[used] = prefix + rest;
        lineoptChars[used] = tag;
        used++;
        return used;
    }

    private int lastSpaceAt(String text, int maxPos) {
        int limit = Math.min(maxPos, text.length() - 1);
        for (int i = limit; i >= 0; i--) {
            if (text.charAt(i) == ' ') {
                return i;
            }
        }
        return -1;
    }
}
