package com.example.Auth.user;

import com.example.Auth.enumFolder.Role;
import com.example.Auth.exception.UserAlreadyExists;
import com.example.Auth.jwt.JwtService;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class AppUserService {

    private final AppUserRepo appUserRepo;
    private final AppUserMapper appUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AppUserResponseDto register(AppUserDto dto) {
        appUserRepo.findUsersByEmail(dto.email())
                .ifPresent(appUser -> {
                    throw new UserAlreadyExists(
                            "user with " + dto.email() + " already exists."
                    );
                });


        AppUser appUser = appUserMapper.toAppUser(dto);

        appUser.setPassword(passwordEncoder.encode(dto.password()));
        appUser.setRole(Role.ROLE_USER);

        appUserRepo.save(appUser);

        String jwtToken = jwtService.generateToken(appUser);

        return new AppUserResponseDto(
                jwtToken,
                "User registered successfully"
        );
    }

    public AppUserResponseDto login(AppUserDto dto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        dto.email(),
                        dto.password()
                )
        );

        var user = appUserRepo.findUsersByEmail(dto.email())
                .orElseThrow(() -> new UsernameNotFoundException(dto.email()));

        var jwtToken = jwtService.generateToken(user);

        return new AppUserResponseDto(
                jwtToken,
                "Login successful"
        );
    }

    public void changeEmail(String newEmail) {

        String currentEmail = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        AppUser appUser = appUserRepo.findUsersByEmail(currentEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (appUserRepo.findUsersByEmail(newEmail).isPresent()) {
            throw new EntityExistsException("Email already in use");
        }
        appUser.setEmail(newEmail);
        appUserRepo.save(appUser);
    }

    public void changePassword(String oldPassword, String newPassword) {

        String currentEmail = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        AppUser appUser = appUserRepo.findUsersByEmail(currentEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (!passwordEncoder.matches(oldPassword, appUser.getPassword())) {
            throw new IllegalArgumentException("Old password is incorrect");
        }

        appUser.setPassword(passwordEncoder.encode(newPassword));

        appUserRepo.save(appUser);
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public AppUserResponseDto registerAdmin(AppUserDto dto) {
       appUserRepo.findUsersByEmail(dto.email())
               .ifPresent(appUser -> {
                   throw new UserAlreadyExists("Admin with email " + dto.email() + " already exists");
               });

       AppUser appUser = appUserMapper.toAppUser(dto);

       appUser.setPassword(passwordEncoder.encode(dto.password()));
       appUser.setRole(Role.ROLE_ADMIN);

       appUserRepo.save(appUser);

       String jwtToken = jwtService.generateToken(appUser);

       return new AppUserResponseDto(
               jwtToken,
               "Admin registered successfully"
       );
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public List<AdminResponseDto> getAllUsers() {
        return appUserRepo.findAll()
                .stream()
                .map(appUser -> new AdminResponseDto(
                        appUser.getId(),
                        appUser.getEmail(),
                        appUser.getRole().name()
                        ))
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public List<AdminResponseDto> getAllUsersByRole() {
        return appUserRepo.findUsersByRole(Role.ROLE_USER)
                .stream()
                .map(appUser -> new AdminResponseDto(
                        appUser.getId(),
                        appUser.getEmail(),
                        appUser.getRole().name()
                ))
                .collect(Collectors.toList());
    }

    public void deleteCurrentUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        AppUser appUser = appUserRepo.findUsersByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        appUserRepo.deleteById(appUser.getId());
    }
}
