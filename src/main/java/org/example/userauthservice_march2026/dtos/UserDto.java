package org.example.userauthservice_march2026.dtos;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class UserDto {
    private Long id;
    private String name;
    private String emailId;
    private List<String> roles;
}
