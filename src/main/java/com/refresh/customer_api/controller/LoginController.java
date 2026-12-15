package com.refresh.customer_api.controller;


import com.refresh.customer_api.dto.LoginRequest;
import com.refresh.customer_api.service.LoginService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class LoginController {
    private final LoginService loginService;

    @PostMapping("/login")

    public String login(@RequestBody LoginRequest loginRequest) {
        return loginService.login(loginRequest);
    }

    @GetMapping("/test")
    @SecurityRequirement(name = "bearerAuth")
    public String test() {
        return "Controller berhasil diakses";
    }
}
