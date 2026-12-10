package si.um.feri.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import si.um.feri.backend.model.AppUser;
import si.um.feri.backend.repository.AppUserRepository;
import si.um.feri.backend.repository.AuthTokenRepository;

/**
 * Unit testi za AuthService (registracija uporabnikov, US-01).
 * Repozitorija sta nadomeščena z Mockito mockoma, zato testi
 * ne potrebujejo podatkovne baze.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private AuthTokenRepository authTokenRepository;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("Registracija: nov uporabnik dobi vlogo USER, geslo pa je shranjeno kot BCrypt zgoščena vrednost")
    void register_newUser_savesUserWithHashedPassword() {
        when(appUserRepository.existsByUsername("ana")).thenReturn(false);
        // save() vrne isti objekt, ki ga je dobil
        when(appUserRepository.save(any(AppUser.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AppUser saved = authService.register("ana", "Skrivno123");

        assertEquals("ana", saved.getUsername());
        assertEquals(AppUser.Role.USER, saved.getRole());
        // Geslo se nikoli ne shrani kot navadno besedilo
        assertNotEquals("Skrivno123", saved.getPasswordHash());
        assertTrue(new BCryptPasswordEncoder().matches("Skrivno123", saved.getPasswordHash()));
    }

    @Test
    @DisplayName("Registracija: zasedeno uporabniško ime sproži napako in uporabnik se ne shrani")
    void register_existingUsername_throwsAndDoesNotSave() {
        when(appUserRepository.existsByUsername("ana")).thenReturn(true);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.register("ana", "Skrivno123"));

        assertEquals("Username already exists", exception.getMessage());
        verify(appUserRepository, never()).save(any(AppUser.class));
    }
}
