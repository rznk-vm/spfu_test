package com.example.usersservicejava.repository;

import com.example.usersservicejava.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RoleRepository extends JpaRepository<Role, Long> {
    // Знайти всі ролі за id користувача
    List<Role> findByUserId(Long userId);
}
