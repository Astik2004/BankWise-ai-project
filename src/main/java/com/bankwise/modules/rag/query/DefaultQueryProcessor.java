package com.bankwise.modules.rag.query;

import com.bankwise.modules.rag.domain.RagQuery;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class DefaultQueryProcessor implements QueryProcessor {

    @Override
    public RagQuery process(RagQuery query) {
        if (query == null) {
            throw new IllegalArgumentException("Query must not be null");
        }

        log.debug("Processing RAG query for knowledge base {}", query.knowledgeBaseId());

        String normalizedQuestion = normalize(query.question());

        return new RagQuery(
                normalizedQuestion,
                query.ownerId(),
                query.knowledgeBaseId()
        );
    }

    private String normalize(String question) {
        if (question == null) {
            return "";
        }
        return question
                .replaceAll("\\s+", " ")
                .trim();
    }
}
