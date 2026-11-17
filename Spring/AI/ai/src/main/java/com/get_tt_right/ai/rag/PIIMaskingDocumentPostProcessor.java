package com.get_tt_right.ai.rag;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.postretrieval.document.DocumentPostProcessor;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Masks sensitive information (e.g., emails, phone numbers) in document content
 * to ensure privacy and compliance. Uses regex patterns to identify and redact PII.
 *
 * As you can see this class it is implementing the DocumentPostProcessor interface. I have defined some regex patterns around email and phone so that by using these patterns, I can check the document content if there is any matching content is present. If yes, I'm going to replace them with these value like REDACTED_EMAIL or REDACTED_PHONE.
 * So these are the constants that I have defined. If you scroll down, There is a method#process which we are trying to implement with our own logic. You can check it out.
 */
public class PIIMaskingDocumentPostProcessor implements DocumentPostProcessor {

    private static final Logger logger = LoggerFactory.getLogger(PIIMaskingDocumentPostProcessor.class);

    // Regex patterns for common PII
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\\b",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "\\b(\\+?\\d{1,3}[-.\\s]?)?\\(?\\d{3}\\)?[-.\\s]?\\d{3}[-.\\s]?\\d{4}\\b",
            Pattern.CASE_INSENSITIVE);

    private static final String EMAIL_REPLACEMENT = "[REDACTED_EMAIL]";
    private static final String PHONE_REPLACEMENT = "[REDACTED_PHONE]";

    private PIIMaskingDocumentPostProcessor() {
    }

    /** All the documents we are trying to stream one by one. So these are the documents that are retrieved as part of the retrieval process. Inside each document we are trying to fetch the text. If there is no text, we are passing the empty text.
     * Whatever text value that we fetched from the document, we are passing that as an input to the maskSensitiveInformation() method present inside this class. So once the masking of the text is completed, what our new mask text that we have the same we are trying to set back into that document.
     * So this way we are trying to iterate all the documents and update the content with the masked content. At last, the updated documents will be sent back as an output from this method and the framework is going to take this and provide as an input to the augmentation component or to the LLM model.
     * */
    @Override
    public List<Document> process(Query query, List<Document> documents) {
        Assert.notNull(query, "query cannot be null");
        Assert.notNull(documents, "documents cannot be null");
        Assert.noNullElements(documents, "documents cannot contain null elements");

        if (CollectionUtils.isEmpty(documents)) {
            return documents;
        }

        logger.debug("Masking sensitive information in documents for query: {}", query.text());

        return documents.stream()
                .map(document -> {
                    String text = document.getText() != null ? document.getText() : "";
                    // Apply PII masking
                    String maskedText = maskSensitiveInformation(text);
                    return document.mutate()
                            .text(maskedText)
                            .metadata("pii_masked", true)
                            .build();
                })
                .toList();
    }

    /**So this is a private method. So this method simply replace an email pattern or phone pattern with the replacement text like REDACTED_EMAIL or REDACTED_PHONE.
     * */
    private String maskSensitiveInformation(String text) {
        String masked = text;
        // Mask emails
        masked = EMAIL_PATTERN.matcher(masked).replaceAll(EMAIL_REPLACEMENT);
        // Mask phone numbers
        masked = PHONE_PATTERN.matcher(masked).replaceAll(PHONE_REPLACEMENT);
        return masked;
    }

    public static PIIMaskingDocumentPostProcessor builder() {
        return new PIIMaskingDocumentPostProcessor();
    }
}