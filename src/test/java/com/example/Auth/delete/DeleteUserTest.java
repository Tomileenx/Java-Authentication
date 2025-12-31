package com.example.Auth.delete;


import com.example.Auth.enumFolder.Role;
import com.example.Auth.user.AppUser;
import com.example.Auth.user.AppUserDto;
import com.example.Auth.user.AppUserRepo;
import com.example.Auth.user.AppUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.*;

public class DeleteUserTest {
    @InjectMocks
    private AppUserService appUserService;

    @Mock
    private AppUserRepo appUserRepo;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void shouldDeleteUser() {
        // Given
        AppUserDto appUserDto = new AppUserDto(
                "tomi@gmail.com",
                "delete"
        );

        AppUser appUser = new AppUser(
                1,
                "tomi@gmail.com",
                "login",
                Role.ROLE_USER
        );

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                "tomi@gmail.com",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Mock the call
        when(appUserRepo.findUsersByEmail(appUser.getEmail()))
                .thenReturn(Optional.of(appUser));

        // When
        appUserService.deleteCurrentUser();

        // Then
        verify(appUserRepo, times(1))
                .deleteById(1);

    }
}