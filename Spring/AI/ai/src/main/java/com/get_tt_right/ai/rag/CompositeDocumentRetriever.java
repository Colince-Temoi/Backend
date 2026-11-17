package com.get_tt_right.ai.rag;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Composite Document Retriever that combines VectorStore (local HR policies)
 * and WebSearchDocumentRetriever (dynamic web search) for hybrid RAG.
 * 
 * Strategy:
 * 1. First query VectorStore for relevant HR policy documents
 * 2. Evaluate results based on similarity threshold and minimum result count
 * 3. If local results are insufficient, fallback to web search
 * 4. Merge and deduplicate results from both sources
 * 5. Return combined document list with metadata indicating source
 */
public class CompositeDocumentRetriever implements DocumentRetriever {

    private static final Logger logger = LoggerFactory.getLogger(CompositeDocumentRetriever.class);

    private final VectorStoreDocumentRetriever vectorStoreRetriever;
    private final WebSearchDocumentRetriever webSearchRetriever;
    private final double similarityThreshold;
    private final int minResultsBeforeFallback;
    private final int topK;

    /**
     * Constructor for CompositeDocumentRetriever
     *
     * @param vectorStoreRetriever The VectorStore retriever for local HR policies
     * @param webSearchRetriever The web search retriever for dynamic content
     * @param similarityThreshold Minimum similarity score for VectorStore results (0.0 to 1.0)
     * @param minResultsBeforeFallback Minimum number of results needed before skipping web search
     * @param topK Maximum total results to return
     */
    public CompositeDocumentRetriever(
            VectorStoreDocumentRetriever vectorStoreRetriever,
            WebSearchDocumentRetriever webSearchRetriever,
            double similarityThreshold,
            int minResultsBeforeFallback,
            int topK) {
        Assert.notNull(vectorStoreRetriever, "vectorStoreRetriever cannot be null");
        Assert.notNull(webSearchRetriever, "webSearchRetriever cannot be null");
        Assert.isTrue(similarityThreshold >= 0.0 && similarityThreshold <= 1.0,
                "similarityThreshold must be between 0.0 and 1.0");
        Assert.isTrue(minResultsBeforeFallback >= 0,
                "minResultsBeforeFallback must be non-negative");
        Assert.isTrue(topK > 0, "topK must be greater than 0");

        this.vectorStoreRetriever = vectorStoreRetriever;
        this.webSearchRetriever = webSearchRetriever;
        this.similarityThreshold = similarityThreshold;
        this.minResultsBeforeFallback = minResultsBeforeFallback;
        this.topK = topK;
    }

    @Override
    public List<Document> retrieve(Query query) {
        logger.info("Processing hybrid retrieval query: {}", query.text());
        Assert.notNull(query, "query cannot be null");

        List<Document> allDocuments = new ArrayList<>();

        // Step 1: Retrieve from VectorStore (local HR policies)
        List<Document> vectorStoreDocs = vectorStoreRetriever.retrieve(query);
        logger.info("Retrieved {} documents from VectorStore", vectorStoreDocs.size());

        // Filter VectorStore results by similarity threshold
        List<Document> filteredVectorDocs = vectorStoreDocs.stream()
                .filter(doc -> doc.getScore() == null || doc.getScore() >= similarityThreshold)
                .peek(doc -> doc.getMetadata().put("source", "vectorstore"))
                .collect(Collectors.toList());

        logger.info("After similarity filtering (threshold={}): {} documents from VectorStore",
                similarityThreshold, filteredVectorDocs.size());

        allDocuments.addAll(filteredVectorDocs);

        // Step 2: Evaluate if we need web search fallback
        boolean needWebSearch = filteredVectorDocs.size() < minResultsBeforeFallback;
        
        if (needWebSearch) {
            logger.info("Insufficient local results ({} < {}), triggering web search fallback",
                    filteredVectorDocs.size(), minResultsBeforeFallback);
            
            // Step 3: Retrieve from web search
            List<Document> webDocs = webSearchRetriever.retrieve(query);
            logger.info("Retrieved {} documents from web search", webDocs.size());

            // Add source metadata to web documents
            webDocs.forEach(doc -> doc.getMetadata().put("source", "websearch"));
            
            // Step 4: Merge results
            allDocuments.addAll(webDocs);
        } else {
            logger.info("Sufficient local results found, skipping web search");
        }

        // Step 5: Limit to topK results
        List<Document> finalResults = allDocuments.stream()
                .limit(topK)
                .collect(Collectors.toList());

        logger.info("Final hybrid retrieval returned {} documents", finalResults.size());
        
        return finalResults;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private VectorStoreDocumentRetriever vectorStoreRetriever;
        private WebSearchDocumentRetriever webSearchRetriever;
        private double similarityThreshold = 0.5;
        private int minResultsBeforeFallback = 2;
        private int topK = 5;

        private Builder() {}

        public Builder vectorStoreRetriever(VectorStoreDocumentRetriever vectorStoreRetriever) {
            this.vectorStoreRetriever = vectorStoreRetriever;
            return this;
        }

        public Builder webSearchRetriever(WebSearchDocumentRetriever webSearchRetriever) {
            this.webSearchRetriever = webSearchRetriever;
            return this;
        }

        public Builder similarityThreshold(double similarityThreshold) {
            if (similarityThreshold < 0.0 || similarityThreshold > 1.0) {
                throw new IllegalArgumentException("similarityThreshold must be between 0.0 and 1.0");
            }
            this.similarityThreshold = similarityThreshold;
            return this;
        }

        public Builder minResultsBeforeFallback(int minResultsBeforeFallback) {
            if (minResultsBeforeFallback < 0) {
                throw new IllegalArgumentException("minResultsBeforeFallback must be non-negative");
            }
            this.minResultsBeforeFallback = minResultsBeforeFallback;
            return this;
        }

        public Builder topK(int topK) {
            if (topK <= 0) {
                throw new IllegalArgumentException("topK must be greater than 0");
            }
            this.topK = topK;
            return this;
        }

        public CompositeDocumentRetriever build() {
            return new CompositeDocumentRetriever(
                    vectorStoreRetriever,
                    webSearchRetriever,
                    similarityThreshold,
                    minResultsBeforeFallback,
                    topK);
        }
    }
}
