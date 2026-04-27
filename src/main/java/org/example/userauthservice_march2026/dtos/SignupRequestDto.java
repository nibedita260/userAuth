package org.example.userauthservice_march2026.dtos;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class SignupRequestDto {
    private String name;
    private String emailId;
    private String password;
    private String phoneNumber;
}
