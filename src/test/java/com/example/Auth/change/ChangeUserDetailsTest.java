package com.example.Auth.change;

import com.example.Auth.auth.AuthenticationTest;
import com.example.Auth.enumFolder.Role;
import com.example.Auth.user.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ChangeUserDetailsTest {
    @InjectMocks
    private AppUserService appUserService;

    @Mock
    private AppUserRepo appUserRepo;

    @Mock
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void shouldChangeUserEmail() {
        // Given
        AppUserDto appUserDto = new AppUserDto(
                "tomi@gmail.com",
                "login"
        );

        AppUser appUser = new AppUser(
                1,
                "tomi@gmail.com",
                "login",
                Role.ROLE_USER
        );

        ChangeEmailDto changeEmailDto = new ChangeEmailDto(
                "tomii@gmail.com"
        );

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                "tomi@gmail.com",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Mock the calls
        when(appUserRepo.findUsersByEmail(appUser.getEmail()))
                .thenReturn(Optional.of(appUser));
        when(appUserRepo.findUsersByEmail(changeEmailDto.email()))
                .thenReturn(Optional.empty());
        when(appUserRepo.save(any(AppUser.class)))
                .thenReturn(appUser);

        // When
        appUserService.changeEmail(changeEmailDto.email());

        // Then
        assertEquals(changeEmailDto.email(), appUser.getEmail());
        verify(appUserRepo, times(1))
                .save(appUser);
    }

    @Test
    public void shouldChangeUserPassword() {
        AppUserDto appUserDto = new AppUserDto(
                "tomi@gmail.com",
                "login"
        );

        AppUser appUser = new AppUser(
                1,
                "tomi@gmail.com",
                "login",
                Role.ROLE_USER
        );

        ChangePasswordDto changePasswordDto = new ChangePasswordDto(
                "login",
                "register"
        );

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                "tomi@gmail.com",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Mock the calls
        when(appUserRepo.findUsersByEmail(appUser.getEmail()))
                .thenReturn(Optional.of(appUser));
        when(passwordEncoder.matches(changePasswordDto.oldPassword(), appUser.getPassword()))
                .thenReturn(true);
        when(passwordEncoder.encode(changePasswordDto.newPassword()))
                .thenReturn(changePasswordDto.newPassword());

        appUserService.changePassword(changePasswordDto.oldPassword(), changePasswordDto.newPassword());

        assertEquals(changePasswordDto.newPassword(), appUser.getPassword());

        verify(appUserRepo, times(1))
                .save(appUser);
    }
}
