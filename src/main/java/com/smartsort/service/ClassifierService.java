package com.smartsort.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ClassifierService {

    private static final Logger logger = LoggerFactory.getLogger(ClassifierService.class);
    private final ChatClient chatClient;

    public ClassifierService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public String classifyContent(String filename, String content) {
        String prompt = String.format(
                """
                        You are an intelligent file organizer. Analyze the following file content and filename to determine the best category for it.

                        Filename: %s
                        Content Snippet (first 2000 chars): %s

                        Choose EXACTLY ONE category from the following list:
                        - Financial (Invoices, Receipts, Bank Statements)
                        - Personal (Photos, Letters, Journals)
                        - Work (Reports, Resumes, Contracts)
                        - Education (Assignments, Books, Notes)
                        - Technical (Logs, Code, Configs)
                        - Other (if it doesn't fit)

                        Return ONLY the category name. Do not explain.
                        """,
                filename, truncate(content, 2000));

        try {
            logger.info("Sending request to AI with prompt:\n{}", prompt);
            String response = chatClient.prompt().user(prompt).call().content();
            logger.info("Received response from AI: {}", response);
            logger.info("Classified '{}' as '{}'", filename, response);
            return response.trim();
        } catch (Exception e) {
            logger.error("Error calling AI service", e);
            return "Other";
        }
    }

    private String truncate(String str, int maxWidth) {
        if (str == null)
            return "";
        return str.length() > maxWidth ? str.substring(0, maxWidth) : str;
    }
}
