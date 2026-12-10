package si.um.feri.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import si.um.feri.backend.model.AppUser;
import si.um.feri.backend.repository.AppUserRepository;
import si.um.feri.backend.repository.AuthTokenRepository;
import si.um.feri.backend.repository.FavoriteRepository;
import si.um.feri.backend.repository.RecipeRepository;
import si.um.feri.backend.service.AuthService;

/**
 * Unit testi za AdminController (skrbniško upravljanje uporabnikov, US-05).
 * Repozitoriji in AuthService so nadomeščeni z Mockito mocki, zato testi
 * ne potrebujejo podatkovne baze.
 */
@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    // Glava Authorization, kot jo pošlje frontend: "Bearer <žeton>"
    private static final String AUTH_HEADER = "Bearer admin-token";

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private AuthTokenRepository authTokenRepository;

    @Mock
    private FavoriteRepository favoriteRepository;

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private AdminController adminController;

    private AppUser admin;

    // Pred vsakim testom ustvarimo administratorja z ID-jem 1
    @BeforeEach
    void setUp() {
        admin = new AppUser("admin", "hash");
        admin.setRole(AppUser.Role.ADMIN);
        ReflectionTestUtils.setField(admin, "id", 1L);
    }

    @Test
    @DisplayName("Brisanje uporabnika: administrator odstrani uporabnika in vse njegove povezane podatke (204)")
    void deleteUser_adminDeletesOtherUser_removesUserAndRelatedData() {
        AppUser target = new AppUser("boris", "hash");
        ReflectionTestUtils.setField(target, "id", 2L);

        when(authService.getUserFromValidToken("admin-token")).thenReturn(admin);
        when(appUserRepository.findById(2L)).thenReturn(Optional.of(target));

        ResponseEntity<?> response = adminController.deleteUser(2L, AUTH_HEADER);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());

        // Povezani podatki se morajo izbrisati, preden se izbriše sam uporabnik
        InOrder inOrder = inOrder(
                favoriteRepository, authTokenRepository, recipeRepository, appUserRepository);
        inOrder.verify(favoriteRepository).deleteAllByUserId(2L);
        inOrder.verify(authTokenRepository).deleteAllByUserId(2L);
        inOrder.verify(recipeRepository).detachRecipesFromUser(2L);
        inOrder.verify(appUserRepository).delete(target);
    }

    @Test
    @DisplayName("Brisanje uporabnika: administrator ne more izbrisati lastnega računa (400)")
    void deleteUser_adminDeletesOwnAccount_returns400AndDeletesNothing() {
        when(authService.getUserFromValidToken("admin-token")).thenReturn(admin);

        ResponseEntity<?> response = adminController.deleteUser(1L, AUTH_HEADER);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(appUserRepository, never()).delete(any(AppUser.class));
        verifyNoInteractions(favoriteRepository, authTokenRepository, recipeRepository);
    }
}
