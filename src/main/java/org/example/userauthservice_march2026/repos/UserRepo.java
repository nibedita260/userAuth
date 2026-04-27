package org.example.userauthservice_march2026.repos;

import org.example.userauthservice_march2026.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepo extends JpaRepository<User,Long> {
    Optional<User> findByEmailId(String emailId);

    User save(User user);
}
