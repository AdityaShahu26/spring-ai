package com.springai.class02.service;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ChatClient chatClient;

    @Value("classpath:/prompts/system-prompt.st")
    private Resource resource;


    public ChatService(ChatClient.Builder builder){
        this.chatClient = builder.build();
    }



    public  String chat(String query){
//        UserMessage userMessage = new UserMessage("Help me understand the working of JAVA");
//        SystemMessage systemMessage = new SystemMessage("You are a senior Java Dev help me with my questions");


       return chatClient
                .prompt()
                .system(s -> s.text(resource)
                .param("user","Aditya"))
                .user(query)
                .call()
                .content()
               ;
    }


}
