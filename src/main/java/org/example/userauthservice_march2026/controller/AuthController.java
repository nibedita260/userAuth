package org.example.userauthservice_march2026.controller;

import org.apache.coyote.Response;
import org.example.userauthservice_march2026.dtos.LoginRequestDto;
import org.example.userauthservice_march2026.dtos.SignupRequestDto;
import org.example.userauthservice_march2026.dtos.UserDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    //login
    //signup

    @PostMapping("/signup")
    public UserDto signup(@RequestBody SignupRequestDto signupRequestDto) {
       return null;
    }


    @PostMapping("/login")
    public ResponseEntity<UserDto> login(@RequestBody LoginRequestDto loginRequestDto) {
     return null;
    }
}
