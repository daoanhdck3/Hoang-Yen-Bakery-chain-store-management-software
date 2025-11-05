package com.example.hoangyenbakery.entity.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class LoginRequest {
    @Schema(example = "ngtmanh")
    private String username;
    @Schema(example = "123")
    private String password;
}
