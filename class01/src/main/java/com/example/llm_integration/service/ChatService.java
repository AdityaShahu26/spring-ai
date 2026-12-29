package com.example.llm_integration.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import org.springframework.http.HttpHeaders;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChatService {


    private final RestClient restClient;

    @Value("${llm.api.key}")
    private String apikey;

    @Value("${llm.api.model}")
    private String model;

    public ChatService(RestClient restClient){
        this.restClient = restClient;
    }

    public String chat(String query){
        HashMap<String,Object> request = new HashMap<>();
        request.put("model", model);
        request.put("messages", List.of(
                Map.of(
                        "role","system",
                        "content","You are a senior Ai Engineer keep your answer short and precise"
                ),
                Map.of(
                        "role","user",
                        "content",query
                )

        ));
          return   restClient
                    .post()
                    .uri("/v1/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer "+ apikey )
                    .body(request)
                    .retrieve()
                    .body(String.class);

    }
}
