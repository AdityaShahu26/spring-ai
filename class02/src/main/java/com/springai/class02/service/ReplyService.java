package com.springai.class02.service;


import com.springai.class02.controller.dto.ComplaintRequest;
import com.springai.class02.controller.dto.ComplaintResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.security.auth.callback.CallbackHandler;

@Service
public class ReplyService {

    private static final Logger log = LoggerFactory.getLogger(ReplyService.class);
    private final ChatClient chatClient;
    private final ChatClient chatClientSecondary;

    @Value("classpath:/prompts/system-prompt.st")
    private Resource resource;

    public ReplyService(@Qualifier("groqChatClient") ChatClient chatClient , @Qualifier("groqChatClientSecondary") ChatClient chatClientSecondary){
        this.chatClient = chatClient;
        this.chatClientSecondary = chatClientSecondary;
    }

    public ComplaintResponse reply(ComplaintRequest request , String provider){


        ChatClient first = clientFor(provider);
        ChatClient backup = (first == chatClient) ? chatClientSecondary : chatClient;

        try{
            return call(first,request);
        } catch (RuntimeException ex ){
            log.warn("{} model failed , trying the other one. Error : {}" , provider ,ex.toString());
        }

        try{
            return call(backup,request);
        }catch (RuntimeException ex){
            log.warn("Both Model Failed " , ex);
            throw  new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }

    }


    public ComplaintResponse call(ChatClient chatClient , ComplaintRequest request){

        ChatResponse content  = chatClient
                .prompt()
                .system(s -> s.text(resource)
                        .param("tone", request.tone())
                        .param("customerName",request.customerName()))
                .user(request.complaint())
                .call()
                .chatResponse();


        return new ComplaintResponse(
                content.getResult().getOutput().getText(),
                content.getMetadata().getModel(),
                content.getMetadata().getUsage().getPromptTokens() ,
                content.getMetadata().getUsage().getCompletionTokens() ,
                content.getResult().getMetadata().getFinishReason());

    }

    public Flux<String> stream(ComplaintRequest request){


         return  chatClient
                .prompt()
                .system(s -> s.text(resource)
                        .param("tone", request.tone())
                        .param("customerName",request.customerName()))
                .user(request.complaint())
                .stream()
                .content()
                 .onErrorResume(ex -> {
                     log.error("LLM stream failed", ex);
                     return Flux.just("Sorry, abhi answer nahi de paaye.");
                 })
                 ;

    }

    public ChatClient clientFor(String provider){

        return switch (provider){
            case "primary" -> chatClient;
            case "secondary" -> chatClientSecondary;
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "provider must be primary or secondary");
        };

    }



}
