package com.example.Auth.user;

import com.example.Auth.enumFolder.Role;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
public class AppUserController {

    private final AppUserService appUserService;

    @PostMapping("/api/auth/register")
    public AppUserResponseDto register(
            @Valid @RequestBody AppUserDto dto
    ) {
        return appUserService.register(dto);
    }

    @PostMapping("/api/auth/login")
    public AppUserResponseDto login(
            @Valid @RequestBody AppUserDto dto
    ) {
        return appUserService.login(dto);
    }

    @PostMapping("/admin/register")
    public AppUserResponseDto registerAdmin(
            @Valid @RequestBody AppUserDto dto
    ) {
        return appUserService.registerAdmin(dto);
    }

    @PostMapping("/user/change-password")
    public ResponseEntity<String> changePassword(
            @RequestBody ChangePasswordDto dto
    ) {
        appUserService.changePassword(
                dto.oldPassword(),
                dto.newPassword()
        );

        return ResponseEntity.ok("Password successfully changed");
    }

    @PostMapping("/user/change-email")
    public ResponseEntity<String> changeEmail(
            @RequestBody ChangeEmailDto dto
    ) {
        appUserService.changeEmail(dto.email());
        return ResponseEntity.ok("Email changed successfully");
    }

    @GetMapping("/admin/users")
    public List<AdminResponseDto> getAllUsers() {
        return appUserService.getAllUsers();
    }

    @GetMapping("/admin/role/users ")
    public List<AdminResponseDto> getAllUsersByRole() {
        return appUserService.getAllUsersByRole();
    }

    @DeleteMapping("/user/delete")
    public ResponseEntity<String> deleteMyAccount() {
        appUserService.deleteCurrentUser();
        return ResponseEntity.ok("Account deleted successfully");
    }
}
