package com.magicinventory.server.utils.ai;

import com.azure.ai.openai.OpenAIClient;
import com.azure.ai.openai.OpenAIClientBuilder;
import com.azure.ai.openai.models.ChatChoice;
import com.azure.ai.openai.models.ChatCompletions;
import com.azure.ai.openai.models.ChatCompletionsOptions;
import com.azure.ai.openai.models.ChatMessageImageContentItem;
import com.azure.ai.openai.models.ChatMessageImageUrl;
import com.azure.ai.openai.models.ChatMessageTextContentItem;
import com.azure.ai.openai.models.ChatRequestMessage;
import com.azure.ai.openai.models.ChatRequestSystemMessage;
import com.azure.ai.openai.models.ChatRequestUserMessage;
import com.azure.ai.openai.models.ChatResponseMessage;
import com.azure.core.credential.AzureKeyCredential;
import com.azure.core.util.BinaryData;
import com.magicinventory.server.dto.ItemDTO;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

public class AzureAIFoundryConnector implements AIConnector {
    private OpenAIClient client;
    private String deploymentName = "gpt-4.1";

    public AzureAIFoundryConnector() {
        // variables for authenticating requests to the agent service
        // String projectEndpoint = System.getenv("PROJECT_ENDPOINT");
        String modelName = System.getenv("OPENAI_API_KEY");
        String endpoint = System.getenv("AZURE_ENDPOINT");

        this.client = new OpenAIClientBuilder()
                .credential(new AzureKeyCredential(modelName))
                .endpoint(endpoint)
                .buildClient();
    }

    @Override
    public String autocompleteMetadata(MultipartFile image, ItemDTO metadata) {
        BinaryData imageData;
        try {
            imageData = BinaryData.fromStream(image.getInputStream(), image.getSize());
        } catch (IOException e) {
            throw new RuntimeException("Error reading image content", e);
        }

        List<ChatRequestMessage> chatMessages = new ArrayList<>();
        chatMessages.add(new ChatRequestSystemMessage(Prompts.IMAGE_METADATA_PROMPT));

        String userPrompt = "Please describe this image";
        String metadataAIContext = metadata.getMainInformation();
        if (metadata != null && !metadataAIContext.isEmpty()) {
            userPrompt += " and use this additional context of the object:\n" + metadataAIContext;
        }

        chatMessages.add(new ChatRequestUserMessage(Arrays.asList(
                new ChatMessageTextContentItem(userPrompt),
                new ChatMessageImageContentItem(new ChatMessageImageUrl("data:" + image.getContentType() + ";base64,"
                        + Base64.getEncoder().encodeToString(imageData.toBytes()))))));

        ChatCompletionsOptions chatCompletionsOptions = new ChatCompletionsOptions(chatMessages);
        chatCompletionsOptions.setMaxCompletionTokens(500);
        chatCompletionsOptions.setTemperature(1d);
        chatCompletionsOptions.setTopP(1d);
        chatCompletionsOptions.setFrequencyPenalty(0d);
        chatCompletionsOptions.setPresencePenalty(0d);

        ChatCompletions chatCompletions = client.getChatCompletions(deploymentName, chatCompletionsOptions);

        System.out.printf("Model ID=%s is created at %s.%n", chatCompletions.getId(), chatCompletions.getCreatedAt());
        for (ChatChoice choice : chatCompletions.getChoices()) {
            ChatResponseMessage message = choice.getMessage();
            String content = message.getContent();

            // Clean up markdown formatting if present
            if (content != null && content.contains("```")) {
                content = content.replaceAll("```json", "").replaceAll("```", "").trim();
            }

            System.out.println("Message:");
            System.out.println(content);
            return content;
        }
        throw new RuntimeException("No response from AI");
    }

    @Override
    public java.util.List<Double> generateEmbedding(String text) {
        if (text == null || text.isEmpty()) {
            return new ArrayList<>();
        }

        // This is a placeholder. In a real scenario, you'd use the embeddings
        // deployment name
        // Make sure "text-embedding-ada-002" or similar is deployed in your Azure AI
        // resource
        String embeddingDeploymentName = System.getenv("AZURE_OPENAI_EMBEDDING_DEPLOYMENT_NAME");
        if (embeddingDeploymentName == null) {
            embeddingDeploymentName = "text-embedding-ada-002";
        }

        com.azure.ai.openai.models.EmbeddingsOptions embeddingsOptions = new com.azure.ai.openai.models.EmbeddingsOptions(
                Arrays.asList(text));
        com.azure.ai.openai.models.Embeddings embeddings = client.getEmbeddings(embeddingDeploymentName,
                embeddingsOptions);

        if (embeddings.getData().isEmpty()) {
            throw new RuntimeException("Failed to generate embeddings");
        }

        java.util.List<Float> floatEmbeddings = embeddings.getData().get(0).getEmbedding();
        return floatEmbeddings.stream().map(Float::doubleValue).collect(java.util.stream.Collectors.toList());
    }
}
