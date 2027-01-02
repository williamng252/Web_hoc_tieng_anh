package vn.edu.hcmute.englishweb.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.List;
import org.junit.jupiter.api.Test;

class VocabularyTextRulesTest {
    private final AnswerGradingService grading = new AnswerGradingService();

    @Test
    void trimsMeaningAndAllowsPlainTextContainingHtmlCharacters() {
        assertEquals("<b>bold</b> & plain", VocabularyTextRules.validateMeaning("  <b>bold</b> & plain  "));
    }

    @Test
    void rejectsBlankOverlongAndControlOnlyMeaning() {
        assertThrows(IllegalArgumentException.class, () -> VocabularyTextRules.validateMeaning("  "));
        assertThrows(IllegalArgumentException.class,
                () -> VocabularyTextRules.validateMeaning("x".repeat(1_001)));
        assertThrows(IllegalArgumentException.class, () -> VocabularyTextRules.validateMeaning("bad\u0000text"));
    }

    @Test
    void phraseMustBeContiguousAndUsesTheOriginalTranscriptCasingAndPunctuation() {
        List<String> source = grading.tokenize("She will take part in, a short class.");
        assertEquals("take part in,", VocabularyTextRules.resolvePhrase(" TAKE part IN ", source, grading));
        assertEquals("She", VocabularyTextRules.resolvePhrase("she", source, grading));
        assertThrows(IllegalArgumentException.class,
                () -> VocabularyTextRules.resolvePhrase("take short", source, grading));
    }

    @Test
    void rejectsPhraseNotPresentInSourceOrContainingOnlyPunctuation() {
        List<String> source = grading.tokenize("Learning English is useful.");
        assertThrows(IllegalArgumentException.class,
                () -> VocabularyTextRules.resolvePhrase("not present", source, grading));
        assertThrows(IllegalArgumentException.class,
                () -> VocabularyTextRules.resolvePhrase("!!!", source, grading));
    }

    @Test
    void phraseAndMeaningLimitsCountUnicodeCodePoints() {
        assertEquals("😀", VocabularyTextRules.validatePhraseInput(" 😀 "));
        assertThrows(IllegalArgumentException.class,
                () -> VocabularyTextRules.validatePhraseInput("😀".repeat(121)));
    }
}
