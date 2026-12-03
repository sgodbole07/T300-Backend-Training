package com.example.pubsub.controller;

import com.example.pubsub.dto.RegisterRequest;
import com.example.pubsub.dto.RegisterResponse;
import com.example.pubsub.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class RegistrationController {

    private final UserService userService;

    public RegistrationController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        var event = userService.register(request.name(), request.email());
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(new RegisterResponse("Registration successful", event.eventId()));
    }
}
