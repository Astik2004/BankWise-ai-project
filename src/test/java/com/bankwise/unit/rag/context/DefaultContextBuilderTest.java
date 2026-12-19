package com.bankwise.unit.rag.context;

import com.bankwise.config.RagRetrievalProperties;
import com.bankwise.entity.RetrievedDocument;
import com.bankwise.rag.context.DefaultContextBuilder;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DefaultContextBuilderTest {

    @Test
    void testBuildReturnsEmptyStringWhenNoDocuments() {
        DefaultContextBuilder builder = new DefaultContextBuilder(new RagRetrievalProperties(5, 0.5, 500));
        assertEquals("", builder.build(List.of()));
    }

    @Test
    void testBuildFormatsSourcesAndTruncatesToMaxCharacters() {
        DefaultContextBuilder builder = new DefaultContextBuilder(new RagRetrievalProperties(5, 0.5, 60));
        List<RetrievedDocument> docs = List.of(
                new RetrievedDocument("doc-1", "First banking policy document content here", Map.of(), 0.95),
                new RetrievedDocument("doc-2", "Second document content should be truncated", Map.of(), 0.85)
        );

        String result = builder.build(docs);

        assertTrue(result.contains("SOURCE 1"));
        assertTrue(result.contains("doc-1"));
        assertTrue(result.length() <= 60);
    }
}
