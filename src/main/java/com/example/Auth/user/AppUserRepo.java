package com.example.Auth.user;

import com.example.Auth.enumFolder.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppUserRepo extends JpaRepository<AppUser, Integer> {
    Optional<AppUser> findUsersByEmail(String email);
    List<AppUser> findUsersByRole(Role role);
}
