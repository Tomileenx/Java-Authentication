package com.example.Auth.auth;

import com.example.Auth.enumFolder.Role;
import com.example.Auth.exception.UserAlreadyExists;
import com.example.Auth.jwt.JwtService;
import com.example.Auth.user.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class AuthenticationTest {

    @InjectMocks
    private AppUserService appUserService;

    @Mock
    private AppUserRepo appUserRepo;

    @Mock
    private AppUserMapper appUserMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void shouldRegisterUser() {
        // Given
        AppUserDto appUserDto = new AppUserDto(
                "Tomi@gmail.com",
                "tomiola"
        );

        AppUser appUser = new AppUser(
                1,
                "Tomi@gmail.com",
                "tomiola",
                Role.ROLE_USER
        );

        AppUserResponseDto expected = new AppUserResponseDto(
                "gbnfghjklfghjtyuiop",
                "User registered successfully"
        );

        // Mock the calls
        when(appUserRepo.findUsersByEmail("Tomi@gmail.com"))
                .thenReturn(Optional.empty());
        when(appUserMapper.toAppUser(appUserDto))
                .thenReturn(appUser);
        when(passwordEncoder.encode("tomiola"))
                .thenReturn("encoded-password");
        when(jwtService.generateToken(appUser))
                .thenReturn(expected.token());
        when(appUserRepo.save(appUser))
                .thenReturn(appUser);

        // When
        AppUserResponseDto response = appUserService.register(appUserDto);

        // Then
        assertEquals(expected.token(), response.token());
        assertEquals(expected.message(), response.message());

        verify(appUserRepo, times(1))
                .save(appUser);
    }

    @Test
    public void shouldThrowExceptionWhenUserAlreadyExists() {
        // Given
        AppUserDto appUserDto = new AppUserDto(
                "Admin@example.com",
                "admin123"
        );

        // Mock the calls
        when(appUserRepo.findUsersByEmail(appUserDto.email()))
                .thenReturn(Optional.of(new AppUser()));

        assertThrows(
                UserAlreadyExists.class,
                () -> appUserService.register(appUserDto)
        );

        verify(appUserRepo, never()).save(any());
    }

    @Test
    public void shouldLoginUser() {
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

        AppUserResponseDto expected = new AppUserResponseDto(
                "bnklsdgfhghjkklldfgjh",
                "Login successful"
        );

        // Mock the calls
        when(appUserRepo.findUsersByEmail(appUser.getEmail()))
                .thenReturn(Optional.of(appUser));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(jwtService.generateToken(appUser))
                .thenReturn(expected.token());


        // When
        AppUserResponseDto response = appUserService.login(appUserDto);

        // Then
        assertEquals(expected.token(), response.token());
        assertEquals(expected.message(), response.message());

        verify(authenticationManager, times(1))
                .authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(appUserRepo, times(1))
                .findUsersByEmail(appUser.getEmail());
    }

    @Test
    public void shouldFailLoginWhenPasswordisWrong() {
        // Given
        AppUserDto appUserDto = new AppUserDto(
                "tomi@gmail.com",
                "login"
        );

        // Mock the calls
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(
                BadCredentialsException.class,
                () -> appUserService.login(appUserDto)
        );
    }

    @Test
    public void shouldRegisterAdmin() {
        // Given
        AppUserDto appUserDto = new AppUserDto(
                "Admin@example.com",
                "admin123"
        );

        AppUser appUser = new AppUser(
                1,
                "Admin@example.com",
                "admin123",
                Role.ROLE_USER
        );

        AppUserResponseDto expected = new AppUserResponseDto(
                "jdjbvjdvdvniigoojo",
                "Admin registered successfully"
        );

        // Mock the calls
        when(appUserRepo.findUsersByEmail(appUser.getEmail()))
                .thenReturn(Optional.empty());
        when(appUserMapper.toAppUser(appUserDto))
                .thenReturn(appUser);
        when(passwordEncoder.encode(appUserDto.password()))
                .thenReturn("encoded-password");
        when(jwtService.generateToken(appUser))
                .thenReturn(expected.token());
        when(appUserRepo.save(appUser))
                .thenReturn(appUser);

        // When
        AppUserResponseDto response = appUserService.registerAdmin(appUserDto);

        //Then
        assertEquals(expected.token(), response.token());
        assertEquals(expected.message(), response.message());

        verify(appUserRepo, times(1))
                .save(appUser);
    }

    @Test
    public void shouldThrowExceptionWhenAdminAlreadyExists() {
        // Given
        AppUserDto appUserDto = new AppUserDto(
                "admin@example.com",
                "Admin123"
        );

        when(appUserRepo.findUsersByEmail(appUserDto.email()))
                .thenReturn(Optional.of(new AppUser()));

        assertThrows(
                UserAlreadyExists.class,
                () -> appUserService.registerAdmin(appUserDto)
        );

        verify(appUserRepo, never()).save(any());
    }
}


