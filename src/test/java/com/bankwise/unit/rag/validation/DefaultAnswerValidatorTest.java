package com.bankwise.unit.rag.validation;

import com.bankwise.entity.RetrievedDocument;
import com.bankwise.exception.RagProcessingException;
import com.bankwise.rag.validation.DefaultAnswerValidator;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DefaultAnswerValidatorTest {

    private final DefaultAnswerValidator validator = new DefaultAnswerValidator();

    @Test
    void testValidatePassesWithAnswerAndDocuments() {
        RetrievedDocument doc = new RetrievedDocument("id-1", "content", Map.of(), 0.9);
        assertDoesNotThrow(() -> validator.validate("Repo rate is 6.5%", List.of(doc)));
    }

    @Test
    void testValidateRejectsNullOrBlankAnswer() {
        RetrievedDocument doc = new RetrievedDocument("id-1", "content", Map.of(), 0.9);
        assertThrows(RagProcessingException.class, () -> validator.validate(null, List.of(doc)));
        assertThrows(RagProcessingException.class, () -> validator.validate("   ", List.of(doc)));
    }

    @Test
    void testValidateRejectsEmptyDocuments() {
        assertThrows(RagProcessingException.class, () -> validator.validate("Valid answer", List.of()));
    }
}
