package com.springai.class02.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ComplaintRequest (

    @NotBlank(message = "CustomerName is required")
    @Size(max = 200)
    String customerName,

    @NotBlank(message = "Complaint is required")
    @Size(min = 30 , max = 100 , message = "Need to enter at least 30 characters")
    String complaint ,

    @NotBlank(message = "Tone is required")
    String tone
){


    public String getCustomerName(){
        return this.customerName;
    }

    public String getComplaint(){
         return this.complaint ;
    }

    public String getTone(){
        return this.tone ;
    }
}
