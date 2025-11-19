package com.jcaa.hexagonal.core.service;

import com.jcaa.hexagonal.core.domin.exception.NotFoundException;
import com.jcaa.hexagonal.core.domin.exception.ValidationException;
import com.jcaa.hexagonal.core.domin.users.Email;
import com.jcaa.hexagonal.core.domin.users.PasswordHash;
import com.jcaa.hexagonal.core.domin.users.Role;
import com.jcaa.hexagonal.core.domin.users.UserId;
import com.jcaa.hexagonal.core.domin.users.UserName;
import com.jcaa.hexagonal.core.domin.users.Usuario;
import com.jcaa.hexagonal.core.port.EmailSenderPort;
import com.jcaa.hexagonal.core.port.PasswordHasherPort;
import com.jcaa.hexagonal.core.port.PasswordResetTokenStore;
import com.jcaa.hexagonal.core.port.TokenBlacklistStore;
import com.jcaa.hexagonal.core.port.TokenIssuerPort;
import com.jcaa.hexagonal.core.port.UsuarioRepository;
import com.jcaa.hexagonal.core.service.dto.ForgotPasswordRequest;
import com.jcaa.hexagonal.core.service.dto.LoginRequest;
import com.jcaa.hexagonal.core.service.dto.LoginResponse;
import com.jcaa.hexagonal.core.service.dto.RegisterRequest;
import com.jcaa.hexagonal.core.service.dto.ResetPasswordRequest;
import com.jcaa.hexagonal.core.service.dto.UsuarioDto;
import com.jcaa.hexagonal.core.service.mappers.UsuarioServiceMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private UsuarioRepository usuarioRepository;
    private PasswordHasherPort passwordHasher;
    private TokenIssuerPort tokenIssuer;
    private TokenBlacklistStore tokenBlacklistStore;
    private PasswordResetTokenStore passwordResetTokenStore;
    private EmailSenderPort emailSender;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        usuarioRepository = mock(UsuarioRepository.class);
        passwordHasher = mock(PasswordHasherPort.class);
        tokenIssuer = mock(TokenIssuerPort.class);
        tokenBlacklistStore = mock(TokenBlacklistStore.class);
        passwordResetTokenStore = mock(PasswordResetTokenStore.class);
        emailSender = mock(EmailSenderPort.class);

        authService = new AuthService(
                usuarioRepository,
                passwordHasher,
                tokenIssuer,
                tokenBlacklistStore,
                passwordResetTokenStore,
                emailSender
        );
    }

    private Usuario createActiveUsuario() {
        return Usuario.create(
                new UserName("john.doe"),
                new Email("john.doe@example.com"),
                new PasswordHash("hashed-password"),
                Role.USER
        );
    }

    @Test
    void loginShouldReturnTokenWhenCredentialsAreValid() {
        LoginRequest request = new LoginRequest();
        request.setEmail("john.doe@example.com");
        request.setPassword("secret");

        Usuario usuario = createActiveUsuario();

        when(usuarioRepository.findByEmail(new Email("john.doe@example.com")))
                .thenReturn(Optional.of(usuario));
        when(passwordHasher.verify("secret", "hashed-password")).thenReturn(true);
        when(tokenIssuer.generateToken(
                usuario.getId().getValue(),
                usuario.getUserName().getValue(),
                usuario.getRole().getValue())
        ).thenReturn("jwt-token");

        LoginResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("jwt-token", response.getAccessToken());
        assertEquals(usuario.getId().getValue(), response.getUserId());
        assertEquals(usuario.getUserName().getValue(), response.getUserName());
        assertEquals(usuario.getEmail().getValue(), response.getEmail());
        assertEquals(usuario.getRole().getValue(), response.getRole());
    }

    @Test
    void loginShouldFailWhenUserNotFound() {
        LoginRequest request = new LoginRequest();
        request.setEmail("unknown@example.com");
        request.setPassword("secret");

        when(usuarioRepository.findByEmail(new Email("unknown@example.com")))
                .thenReturn(Optional.empty());

        assertThrows(ValidationException.class, () -> authService.login(request));
    }

    @Test
    void loginShouldFailWhenPasswordIsInvalid() {
        LoginRequest request = new LoginRequest();
        request.setEmail("john.doe@example.com");
        request.setPassword("wrong");

        Usuario usuario = createActiveUsuario();

        when(usuarioRepository.findByEmail(new Email("john.doe@example.com")))
                .thenReturn(Optional.of(usuario));
        when(passwordHasher.verify("wrong", "hashed-password")).thenReturn(false);

        assertThrows(ValidationException.class, () -> authService.login(request));
    }

    @Test
    void registerShouldCreateNewUserWhenEmailAndUserNameAreUnique() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("john.doe@example.com");
        request.setUserName("john.doe");
        request.setPassword("secret");
        request.setRole("User");

        Email email = new Email("john.doe@example.com");
        UserName userName = new UserName("john.doe");

        when(usuarioRepository.existsByEmail(email)).thenReturn(false);
        when(usuarioRepository.existsByUserName(userName)).thenReturn(false);
        when(passwordHasher.hash("secret")).thenReturn("hashed-secret");

        Usuario savedUsuario = Usuario.create(
                userName,
                email,
                new PasswordHash("hashed-secret"),
                Role.USER
        );

        when(usuarioRepository.save(any(Usuario.class))).thenReturn(savedUsuario);

        UsuarioDto result = authService.register(request);

        assertNotNull(result);
        assertEquals("john.doe", result.getUserName());
        assertEquals("john.doe@example.com", result.getEmail());
        assertEquals("User", result.getRole());
    }

    @Test
    void registerShouldFailWhenEmailAlreadyExists() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("john.doe@example.com");
        request.setUserName("john.doe");
        request.setPassword("secret");
        request.setRole("User");

        Email email = new Email("john.doe@example.com");

        when(usuarioRepository.existsByEmail(email)).thenReturn(true);

        assertThrows(ValidationException.class, () -> authService.register(request));
    }

    @Test
    void registerShouldFailWhenUserNameAlreadyExists() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("john.doe@example.com");
        request.setUserName("john.doe");
        request.setPassword("secret");
        request.setRole("User");

        Email email = new Email("john.doe@example.com");
        UserName userName = new UserName("john.doe");

        when(usuarioRepository.existsByEmail(email)).thenReturn(false);
        when(usuarioRepository.existsByUserName(userName)).thenReturn(true);

        assertThrows(ValidationException.class, () -> authService.register(request));
    }

    @Test
    void logoutShouldIgnoreNullToken() {
        authService.logout(null);

        verifyNoInteractions(tokenIssuer, tokenBlacklistStore);
    }

    @Test
    void logoutShouldIgnoreInvalidToken() {
        when(tokenIssuer.validateToken("invalid")).thenReturn(false);

        authService.logout("invalid");

        verify(tokenIssuer).validateToken("invalid");
        verifyNoMoreInteractions(tokenIssuer);
        verifyNoInteractions(tokenBlacklistStore);
    }

    @Test
    void logoutShouldBlacklistValidToken() {
        when(tokenIssuer.validateToken("valid-token")).thenReturn(true);
        when(tokenIssuer.getExpirationTimeFromToken("valid-token")).thenReturn(123L);

        authService.logout("valid-token");

        verify(tokenIssuer).validateToken("valid-token");
        verify(tokenIssuer).getExpirationTimeFromToken("valid-token");
        verify(tokenBlacklistStore).addToken("valid-token", 123L);
    }

    @Test
    void forgotPasswordShouldGenerateTokenAndSendEmailForActiveUser() {
        Usuario usuario = createActiveUsuario();
        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setEmail(usuario.getEmail().getValue());

        when(usuarioRepository.findByEmail(usuario.getEmail()))
                .thenReturn(Optional.of(usuario));

        authService.forgotPassword(request);

        ArgumentCaptor<UUID> userIdCaptor = ArgumentCaptor.forClass(UUID.class);
        ArgumentCaptor<String> tokenCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Long> expirationCaptor = ArgumentCaptor.forClass(Long.class);

        verify(passwordResetTokenStore).saveResetToken(
                userIdCaptor.capture(),
                tokenCaptor.capture(),
                expirationCaptor.capture()
        );

        assertEquals(usuario.getId().getValue(), userIdCaptor.getValue());
        assertNotNull(tokenCaptor.getValue());
        assertFalse(tokenCaptor.getValue().isBlank());
        assertTrue(expirationCaptor.getValue() > System.currentTimeMillis());

        verify(emailSender).sendEmail(
                eq(usuario.getEmail().getValue()),
                anyString(),
                anyString()
        );
    }

    @Test
    void forgotPasswordShouldFailForInactiveUser() {
        Usuario usuario = createActiveUsuario();
        usuario.deactivate();

        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setEmail(usuario.getEmail().getValue());

        when(usuarioRepository.findByEmail(usuario.getEmail()))
                .thenReturn(Optional.of(usuario));

        assertThrows(ValidationException.class, () -> authService.forgotPassword(request));
    }

    @Test
    void forgotPasswordShouldFailWhenUserNotFound() {
        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setEmail("unknown@example.com");

        when(usuarioRepository.findByEmail(new Email("unknown@example.com")))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> authService.forgotPassword(request));
    }

    @Test
    void resetPasswordShouldUpdatePasswordAndDeleteToken() {
        String token = "reset-token";
        UUID userId = UUID.randomUUID();
        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken(token);
        request.setNewPassword("new-password");

        Usuario usuario = Usuario.create(
                new UserName("john.doe"),
                new Email("john.doe@example.com"),
                new PasswordHash("old-hash"),
                Role.USER
        );

        when(passwordResetTokenStore.isValidToken(token)).thenReturn(true);
        when(passwordResetTokenStore.getUserIdByToken(token)).thenReturn(userId);
        when(usuarioRepository.findById(new UserId(userId)))
                .thenReturn(Optional.of(usuario));
        when(passwordHasher.hash("new-password")).thenReturn("new-hash");

        authService.resetPassword(request);

        assertEquals("new-hash", usuario.getPasswordHash().getValue());
        verify(usuarioRepository).save(usuario);
        verify(passwordResetTokenStore).deleteToken(token);
    }

    @Test
    void resetPasswordShouldFailWhenTokenIsInvalid() {
        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken("invalid-token");
        request.setNewPassword("new-password");

        when(passwordResetTokenStore.isValidToken("invalid-token")).thenReturn(false);

        assertThrows(ValidationException.class, () -> authService.resetPassword(request));
    }

    @Test
    void resetPasswordShouldFailWhenUserIdIsNull() {
        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken("reset-token");
        request.setNewPassword("new-password");

        when(passwordResetTokenStore.isValidToken("reset-token")).thenReturn(true);
        when(passwordResetTokenStore.getUserIdByToken("reset-token")).thenReturn(null);

        assertThrows(ValidationException.class, () -> authService.resetPassword(request));
    }

    @Test
    void resetPasswordShouldFailWhenUserNotFound() {
        String token = "reset-token";
        UUID userId = UUID.randomUUID();
        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken(token);
        request.setNewPassword("new-password");

        when(passwordResetTokenStore.isValidToken(token)).thenReturn(true);
        when(passwordResetTokenStore.getUserIdByToken(token)).thenReturn(userId);
        when(usuarioRepository.findById(new UserId(userId)))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> authService.resetPassword(request));
    }
}
