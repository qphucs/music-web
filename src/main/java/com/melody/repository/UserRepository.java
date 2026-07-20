package com.melody.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.melody.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

    User findByEmailIgnoreCase(String email);
}
