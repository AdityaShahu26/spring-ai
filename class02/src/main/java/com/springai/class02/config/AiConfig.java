package com.springai.class02.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;


@Configuration
public class AiConfig {

    @Primary
    @Bean("groqChatModel")
    public ChatModel groqchatModel(@Value("${PRIMARY_GROQ_API_KEY:${GROQ_API_KEY}}") String apikey){
         OpenAiChatOptions openAiChatOptions =  OpenAiChatOptions.builder()
                .baseUrl("https://api.groq.com/openai/v1")
                .model("openai/gpt-oss-120b")
                .apiKey(apikey)
                .temperature(0.5)
                .build();

        return OpenAiChatModel.builder()
                .options(openAiChatOptions)
                .build();

    }

    @Bean("groqChatClient")
    public ChatClient groqChatClient(@Qualifier("groqChatModel") ChatModel chatModel){

        return ChatClient.builder(chatModel)
                .build();
    }


    @Bean("groqchatModelSecondary")
    public ChatModel groqchatModelSecondary(@Value("${GROQ_API_KEY}") String apikey){
        OpenAiChatOptions openAiChatOptions =  OpenAiChatOptions.builder()
                .baseUrl("https://api.groq.com/openai/v1")
                .model("openai/gpt-oss-20b")
                .apiKey(apikey)
                .temperature(0.5)
                .build();

        return OpenAiChatModel.builder()
                .options(openAiChatOptions)
                .build();

    }

    @Bean("groqChatClientSecondary")
    public ChatClient groqChatClientSecondary(@Qualifier("groqchatModelSecondary") ChatModel chatModel){

        return ChatClient.builder(chatModel)
                .build();
    }
}
