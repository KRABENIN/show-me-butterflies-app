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
public class CreateFlagRequest {

    @NotBlank(message = "Reason is required")
    @Pattern(regexp = "^(WRONG_SPECIES|WRONG_COUNT|DUPLICATE|LOCATION_ERROR|DATE_ERROR|PHOTO_REQUIRED|NEEDS_REVIEW|OTHER)$",
             message = "Invalid flag reason")
    private String reason;

    @Size(max = 2000, message = "Note must be at most 2000 characters")
    private String note;
}
