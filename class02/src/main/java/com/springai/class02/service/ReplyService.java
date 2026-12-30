package com.springai.class02.service;


import com.springai.class02.controller.dto.ComplaintRequest;
import com.springai.class02.controller.dto.ComplaintResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class ReplyService {

    private static final Logger log = LoggerFactory.getLogger(ReplyService.class);
    private final ChatClient chatClient;

    @Value("classpath:/prompts/system-prompt.st")
    private Resource resource;

    public ReplyService(ChatClient.Builder builder){
        this.chatClient = builder.build();
    }

    public ComplaintResponse reply(ComplaintRequest request){


          ChatResponse content  = chatClient
                .prompt()
                .system(s -> s.text(resource)
                        .param("tone", request.tone())
                        .param("customerName",request.customerName()))
                .user(request.complaint())
                .call()
                .chatResponse();

          return new ComplaintResponse(content.getResult().getOutput().getText() , content.getMetadata().getModel(), content.getMetadata().getUsage().getPromptTokens() ,content.getMetadata().getUsage().getCompletionTokens() ,content.getResult().getMetadata().getFinishReason());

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
}
