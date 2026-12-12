package com.tutorlyn.tutorlyn.refreshtoken;

import com.tutorlyn.tutorlyn.role.Role;
import com.tutorlyn.tutorlyn.shared.errors.BusinessException;
import com.tutorlyn.tutorlyn.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @InjectMocks
    private RefreshTokenService refreshTokenService;

    private User testUser() {
        Set<Role> roles = new HashSet<>();
        return new User("John", "Doe", "JohnDoe44", "test@gmail.com", "John44", "22", LocalDate.of(2000, 1, 1), "DE", "Berlin", "EU", roles);
    }

    @Test
    void rotation_unknownToken_throwsInvalid() {
        when(refreshTokenRepository.findByTokenHash(any())).thenReturn(Optional.empty());
        BusinessException ex = assertThrows(BusinessException.class,
                () -> refreshTokenService.rotation("old_raw_token"));
        assertEquals(RefreshTokenError.INVALID, ex.getError());
    }

    @Test
    void rotation_revokedToken_revokesAllUserTokens() {
        User user = testUser();
        RefreshToken token = new RefreshToken(user, "token_hash", Instant.now().plusSeconds(3600));
        token.revokeToken();
        when(refreshTokenRepository.findByTokenHash(any())).thenReturn(Optional.of(token));
        BusinessException ex = assertThrows(BusinessException.class,
                () -> refreshTokenService.rotation("old_raw_token"));
        assertEquals(RefreshTokenError.REVOKED, ex.getError());
        verify(refreshTokenRepository).revokeAllActiveByUser(eq(user), any());
        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void rotation_expiredToken_throwsExpired() {
        User user = testUser();
        RefreshToken token = new RefreshToken(user, "token_hash", Instant.now().minusSeconds(60));
        when(refreshTokenRepository.findByTokenHash(any())).thenReturn(Optional.of(token));
        BusinessException ex = assertThrows(BusinessException.class,
                () -> refreshTokenService.rotation("old_raw_token"));
        assertEquals(RefreshTokenError.EXPIRED, ex.getError());
        verify(refreshTokenRepository, never()).save(any());
        verify(refreshTokenRepository, never()).revokeAllActiveByUser(any(), any());
    }

    @Test
    void rotation_validToken_returnsNewToken() {
        User user = testUser();
        RefreshToken token = new RefreshToken(user, "token_hash", Instant.now().plusSeconds(3600));
        when(refreshTokenRepository.findByTokenHash(any())).thenReturn(Optional.of(token));
        RotatedToken result = refreshTokenService.rotation("old_raw_token");
        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(captor.capture());
        RefreshToken saved = captor.getValue();
        assertEquals(user, saved.getUser());
        assertNotEquals(result.rawToken(), saved.getTokenHash());
        assertNotNull(token.getRevokedAt());
        assertEquals(user.getUsername(), result.username());
    }

    @Test
    void createRefreshToken_savesHashNotRawToken() {
        User user = testUser();
        String resultRawToken = refreshTokenService.createRefreshToken(user);
        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(captor.capture());
        RefreshToken token = captor.getValue();
        assertNotEquals(resultRawToken, token.getTokenHash());
        assertEquals(64, token.getTokenHash().length());
        assertEquals(user, token.getUser());
        assertNull(token.getRevokedAt());
    }

    @Test
    void revokeTokenOnLogout_activeToken_revokesToken() {
        User user = testUser();
        RefreshToken token = new RefreshToken(user, "token_hash", Instant.now().plusSeconds(120));
        when(refreshTokenRepository.findByTokenHash(any())).thenReturn(Optional.of(token));
        refreshTokenService.revokeTokenOnLogout("old_raw_token");
        assertNotNull(token.getRevokedAt());
    }

    @Test
    void revokeTokenOnLogout_unknownToken_doesNotThrow() {
        when(refreshTokenRepository.findByTokenHash(any())).thenReturn(Optional.empty());
        assertDoesNotThrow(() -> refreshTokenService.revokeTokenOnLogout("unknown_raw_token"));
    }

    @Test
    void revokeTokenOnLogout_alreadyRevokedToken_keepsOriginalRevokedAt() {
        User user = testUser();
        RefreshToken token = new RefreshToken(user, "token_hash", Instant.now().plusSeconds(120));
        token.revokeToken();
        Instant revokedAt = token.getRevokedAt();
        when(refreshTokenRepository.findByTokenHash(any())).thenReturn(Optional.of(token));
        refreshTokenService.revokeTokenOnLogout("old_raw_token");
        assertSame(revokedAt, token.getRevokedAt());
    }
}