package edu.sst.homerepairservicehub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

// Every field is optional. A null field means "do not change it".
// The pattern rejects text that is empty or only spaces, but allows null.
public record RepairRequestPatchRequest(
        @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 255) String title,
        @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 1000) String description,
        Set<@NotBlank @Size(max = 255) String> tags,
        Long customerId
) {
}
