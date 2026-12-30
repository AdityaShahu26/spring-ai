package com.springai.class02.controller.dto;


public record ComplaintResponse(String reply , String model , int inputTokens,int outputTokens , String finishReason) {

}
