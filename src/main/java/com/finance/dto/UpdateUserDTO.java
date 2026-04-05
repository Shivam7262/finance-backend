package com.finance.dto;

import com.finance.enums.Role;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserDTO {
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    private Role role;

    private Boolean active;

    @AssertTrue(message = "At least one field (name, role, active) must be provided")
    public boolean isAtLeastOneFieldProvided() {
        return name != null || role != null || active != null;
    }
}
