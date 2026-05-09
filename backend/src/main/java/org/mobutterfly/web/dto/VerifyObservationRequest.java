package org.mobutterfly.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerifyObservationRequest {

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "^(VERIFIED|REJECTED|NEEDS_INFO)$", 
             message = "Status must be VERIFIED, REJECTED, or NEEDS_INFO")
    private String status;

    @Size(max = 2000, message = "Notes must be at most 2000 characters")
    private String notes;
}
