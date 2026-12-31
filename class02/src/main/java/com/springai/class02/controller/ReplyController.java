package com.springai.class02.controller;


import com.springai.class02.controller.dto.ComplaintRequest;
import com.springai.class02.controller.dto.ComplaintResponse;
import com.springai.class02.service.ReplyService;
import jakarta.validation.Valid;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.awt.*;

@RestController
@RequestMapping("/api/v1/support/reply")
public class ReplyController {

    private final ReplyService replyService;

    public ReplyController(ReplyService replyService) {
        this.replyService = replyService;
    }


    @PostMapping
    public ComplaintResponse reply(@RequestParam(defaultValue = "primary") String provider,
                                   @Valid @RequestBody ComplaintRequest request){

        return replyService.reply(request , provider);

    }

    @GetMapping(value = "/stream" , produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@Valid @RequestBody ComplaintRequest complaintRequest){

        return replyService.stream(complaintRequest);

    }

}
