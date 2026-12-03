package si.um.feri.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import si.um.feri.backend.model.AppUser;
import si.um.feri.backend.model.Favorite;
import si.um.feri.backend.model.Recipe;
import si.um.feri.backend.repository.FavoriteRepository;
import si.um.feri.backend.repository.RecipeRepository;
import si.um.feri.backend.service.AuthService;

/**
 * Unit testi za FavoriteController (shranjevanje priljubljenih receptov, US-04).
 * Repozitoriji in AuthService so nadomeščeni z Mockito mocki, zato testi
 * ne potrebujejo podatkovne baze.
 */
@ExtendWith(MockitoExtension.class)
class FavoriteControllerTest {

    // Glava Authorization, kot jo pošlje frontend: "Bearer <žeton>"
    private static final String AUTH_HEADER = "Bearer abc-123";

    @Mock
    private FavoriteRepository favoriteRepository;

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private FavoriteController favoriteController;

    private AppUser user;
    private Recipe recipe;

    // Pred vsakim testom ustvarimo uporabnika in recept s fiksnima ID-jema
    @BeforeEach
    void setUp() {
        user = new AppUser("ana", "hash");
        ReflectionTestUtils.setField(user, "id", 1L);

        recipe = new Recipe("Goveji golaž", "Mesna jed", "meso, čebula", 90);
        ReflectionTestUtils.setField(recipe, "id", 10L);
    }

    @Test
    @DisplayName("Dodajanje med priljubljene: prijavljen uporabnik uspešno shrani recept (201)")
    void addFavorite_validToken_savesFavoriteAndReturns201() {
        when(authService.getUserFromValidToken("abc-123")).thenReturn(user);
        when(recipeRepository.findById(10L)).thenReturn(Optional.of(recipe));
        when(favoriteRepository.findByUserIdAndRecipeId(1L, 10L))
                .thenReturn(Optional.empty());

        ResponseEntity<?> response = favoriteController.addFavorite(10L, AUTH_HEADER);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());

        // Preverimo, da je bil shranjen zapis za pravega uporabnika in recept
        ArgumentCaptor<Favorite> captor = ArgumentCaptor.forClass(Favorite.class);
        verify(favoriteRepository).save(captor.capture());
        assertSame(user, captor.getValue().getUser());
        assertSame(recipe, captor.getValue().getRecipe());
    }

    @Test
    @DisplayName("Dodajanje med priljubljene: recept, ki je že na seznamu, vrne 409 in se ne shrani znova")
    void addFavorite_alreadyFavorite_returns409AndDoesNotSave() {
        when(authService.getUserFromValidToken("abc-123")).thenReturn(user);
        when(recipeRepository.findById(10L)).thenReturn(Optional.of(recipe));
        when(favoriteRepository.findByUserIdAndRecipeId(1L, 10L))
                .thenReturn(Optional.of(new Favorite(user, recipe)));

        ResponseEntity<?> response = favoriteController.addFavorite(10L, AUTH_HEADER);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        verify(favoriteRepository, never()).save(any(Favorite.class));
    }

    @Test
    @DisplayName("Dodajanje med priljubljene: gost brez žetona dobi 401 in se nič ne zgodi")
    void addFavorite_withoutToken_returns401() {
        ResponseEntity<?> response = favoriteController.addFavorite(10L, null);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        // Brez žetona se ne sme dotakniti niti recepta niti priljubljenih
        verifyNoInteractions(recipeRepository, favoriteRepository);
    }

    @Test
    @DisplayName("Odstranitev iz priljubljenih: obstoječ zapis se izbriše (204)")
    void removeFavorite_existingFavorite_deletesAndReturns204() {
        Favorite favorite = new Favorite(user, recipe);
        when(authService.getUserFromValidToken("abc-123")).thenReturn(user);
        when(favoriteRepository.findByUserIdAndRecipeId(1L, 10L))
                .thenReturn(Optional.of(favorite));

        ResponseEntity<Void> response = favoriteController.removeFavorite(10L, AUTH_HEADER);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(favoriteRepository).delete(favorite);
    }
}
