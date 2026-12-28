package com._GTSS.backend.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePortingRequest {

    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "01[012]\\d{8}",
            message = "Phone number must belong to Vodafone, Orange or Etisalat"
    )
    private String phoneNumber;
}
