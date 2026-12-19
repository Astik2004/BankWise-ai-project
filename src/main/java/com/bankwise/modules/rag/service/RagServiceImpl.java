package com.bankwise.modules.rag.service;

import com.bankwise.modules.knowledgebase.service.KnowledgeBaseService;
import com.bankwise.modules.rag.citation.Citation;
import com.bankwise.modules.rag.citation.CitationBuilder;
import com.bankwise.modules.rag.context.ContextBuilder;
import com.bankwise.modules.rag.domain.RagPrompt;
import com.bankwise.modules.rag.domain.RagQuery;
import com.bankwise.modules.rag.domain.RagResult;
import com.bankwise.modules.rag.domain.RagSource;
import com.bankwise.modules.rag.domain.RetrievedDocument;
import com.bankwise.modules.rag.llm.LlmService;
import com.bankwise.modules.rag.prompt.PromptBuilder;
import com.bankwise.modules.rag.query.QueryProcessor;
import com.bankwise.modules.rag.retrieval.DocumentRetriever;
import com.bankwise.modules.rag.validation.AnswerValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RagServiceImpl implements RagService {

    private final KnowledgeBaseService knowledgeBaseService;
    private final QueryProcessor queryProcessor;
    private final DocumentRetriever documentRetriever;
    private final ContextBuilder contextBuilder;
    private final PromptBuilder promptBuilder;
    private final LlmService llmService;
    private final AnswerValidator answerValidator;
    private final CitationBuilder citationBuilder;

    @Override
    public RagResult answer(RagQuery query) {
        log.info("Starting RAG request for knowledge base {}", query.knowledgeBaseId());

        validateKnowledgeBaseAccess(query);

        RagQuery processedQuery = queryProcessor.process(query);

        List<RetrievedDocument> documents = documentRetriever.retrieve(processedQuery);

        if (documents.isEmpty()) {
            String questionLower = query.question().toLowerCase().trim();
            if (isGreeting(questionLower)) {
                return new RagResult(
                        "Hello! I am BankWise, your AI banking knowledge assistant. How can I help you today with loan eligibility, banking policies, fixed deposit rates, or account services?",
                        List.of(),
                        RagSource.INTERNAL_KNOWLEDGE_BASE);
            }
            log.info("No relevant documents found for knowledge base {}", query.knowledgeBaseId());
            return RagResult.noAnswer();
        }

        String context = contextBuilder.build(documents);

        RagPrompt prompt = promptBuilder.build(processedQuery, context);

        String answer = llmService.generate(prompt);

        answerValidator.validate(answer, documents);

        List<Citation> citations = citationBuilder.build(documents);

        log.info(
                "RAG request completed for knowledge base {} with {} citations",
                query.knowledgeBaseId(),
                citations.size());

        return new RagResult(answer, citations, RagSource.INTERNAL_KNOWLEDGE_BASE);
    }

    private void validateKnowledgeBaseAccess(RagQuery query) {
        knowledgeBaseService.getById(query.knowledgeBaseId());
    }

    private boolean isGreeting(String text) {
        return text.matches(
                "^(hi|hello|hey|good morning|good afternoon|good evening|namaste|greetings|who are you|help)(\\s.*)?$");
    }
                
}
