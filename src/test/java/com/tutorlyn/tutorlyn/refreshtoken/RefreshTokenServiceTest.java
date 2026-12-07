package com.tutorlyn.tutorlyn.refreshtoken;

import com.tutorlyn.tutorlyn.role.Role;
import com.tutorlyn.tutorlyn.shared.errors.BusinessException;
import com.tutorlyn.tutorlyn.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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

    private User testUser(){
        Set<Role> roles = new HashSet<>();
        return new User("Rajan","Dzaferadzovic","Rajan44","test@gmail.com","Rajan123","22", LocalDate.of(2005,2,5),"ME","PG","EU", roles);
    }

    @Test
    void rotation_unknownToken_throwsInvalid() {
          when(refreshTokenRepository.findByTokenHash(any())).thenReturn(Optional.empty());
        BusinessException ex = assertThrows(BusinessException.class,
                () -> refreshTokenService.rotation("nepostojeci-token"));
        assertEquals(RefreshTokenError.INVALID,ex.getError());
    }

    @Test
    void rotation_revokedToken_revokesAllUserTokens(){
        User user = testUser();
        RefreshToken token = new RefreshToken(user,"token_hash",Instant.now().plusSeconds(3600));
        token.revokeToken();
        when(refreshTokenRepository.findByTokenHash(any())).thenReturn(Optional.of(token));
        BusinessException ex = assertThrows(BusinessException.class,
                () -> refreshTokenService.rotation("raw"));
        assertEquals(RefreshTokenError.REVOKED,ex.getError());
        verify(refreshTokenRepository).revokeAllActiveByUser(eq(user),any());
        verify(refreshTokenRepository, never()).save(any());
    }
}