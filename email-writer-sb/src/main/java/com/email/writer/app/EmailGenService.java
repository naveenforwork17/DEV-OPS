package com.email.writer.app;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class EmailGenService {

    private final ChatModel chatModel;

    public EmailGenService(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    public String generateEmailReply(EmailRequest emailRequest) {
        String tone = emailRequest.getTone();
        String toneInstruction = tone == null || tone.isBlank()
                ? "Use a clear, helpful tone."
                : "Use a " + tone + " tone.";

        var template = """
                Generate a professional email reply for the following email content.
                Do not generate a subject line.
                {tone_instruction}

                Original Email:
                {original_email}
                """;

        PromptTemplate promptTemplate = new PromptTemplate(template);
        Map<String, Object> params = Map.of(
                "tone_instruction", toneInstruction,
                "original_email", emailRequest.getEmailContent()
        );

        Prompt prompt = promptTemplate.create(params);

        return chatModel.call(prompt).getResult().getOutput().getText();
    }
}
