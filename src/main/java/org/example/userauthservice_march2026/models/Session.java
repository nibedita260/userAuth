package org.example.userauthservice_march2026.models;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
public class Session extends BaseModel {
    private String token;

    @ManyToOne
    private User user;
}

//1           1
//Session     User
//M            1
//
//
//M : 1  -> M sessions for 1 User