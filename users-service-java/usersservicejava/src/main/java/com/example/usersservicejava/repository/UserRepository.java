package com.example.usersservicejava.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.usersservicejava.entity.User;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
