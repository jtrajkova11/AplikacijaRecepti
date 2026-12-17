package si.um.feri.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import si.um.feri.backend.model.AppUser;
import si.um.feri.backend.model.Recipe;
import si.um.feri.backend.repository.RecipeRepository;
import si.um.feri.backend.service.AuthService;

/**
 * Unit testi za osnovno število porcij pri receptu (Scrum zgodba "prilagoditev porcij").
 * Repozitorij in AuthService sta nadomeščena z Mockito mocki, zato podatkovna baza ni potrebna.
 */
@ExtendWith(MockitoExtension.class)
class RecipePortionsTest {

    private static final String AUTH_HEADER = "Bearer abc-123";

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private RecipeController recipeController;

    private AppUser user;

    @BeforeEach
    void setUp() {
        user = new AppUser("ana", "hash");
        ReflectionTestUtils.setField(user, "id", 1L);
    }

    private Recipe recipeWithPortions(Integer porcije) {
        Recipe recipe = new Recipe("Palačinke", "Sladica", "200 g moka, 2 jajci", 20);
        recipe.setPorcije(porcije);
        return recipe;
    }

    @Test
    @DisplayName("Objava brez števila porcij: privzeto je 4 porcije")
    void createRecipe_withoutPortions_defaultsToFour() {
        when(authService.getUserFromValidToken("abc-123")).thenReturn(user);
        when(recipeRepository.save(any(Recipe.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<Recipe> response =
                recipeController.createRecipe(AUTH_HEADER, recipeWithPortions(null));

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(4, response.getBody().getPorcije());
    }

    @Test
    @DisplayName("Objava s 6 porcijami: število porcij se shrani")
    void createRecipe_withValidPortions_savesThem() {
        when(authService.getUserFromValidToken("abc-123")).thenReturn(user);
        when(recipeRepository.save(any(Recipe.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<Recipe> response =
                recipeController.createRecipe(AUTH_HEADER, recipeWithPortions(6));

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(6, response.getBody().getPorcije());
    }

    @Test
    @DisplayName("Objava z mejnima vrednostma 1 in 50 je dovoljena")
    void createRecipe_withBoundaryPortions_isAccepted() {
        when(authService.getUserFromValidToken("abc-123")).thenReturn(user);
        when(recipeRepository.save(any(Recipe.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertEquals(HttpStatus.CREATED,
                recipeController.createRecipe(AUTH_HEADER, recipeWithPortions(1)).getStatusCode());
        assertEquals(HttpStatus.CREATED,
                recipeController.createRecipe(AUTH_HEADER, recipeWithPortions(50)).getStatusCode());
    }

    @Test
    @DisplayName("Objava z 0, negativnimi ali preveč porcijami: zahtevek je zavrnjen (400)")
    void createRecipe_withInvalidPortions_returns400AndDoesNotSave() {
        when(authService.getUserFromValidToken("abc-123")).thenReturn(user);

        for (int invalid : new int[] {0, -3, 51, 1000}) {
            ResponseEntity<Recipe> response =
                    recipeController.createRecipe(AUTH_HEADER, recipeWithPortions(invalid));

            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode(),
                    "porcije=" + invalid + " morajo biti zavrnjene");
        }

        verify(recipeRepository, never()).save(any(Recipe.class));
    }

    @Test
    @DisplayName("Urejanje: avtor lahko spremeni število porcij")
    void updateRecipe_ownerChangesPortions() {
        Recipe existing = recipeWithPortions(4);
        existing.setUser(user);

        when(authService.getUserFromValidToken("abc-123")).thenReturn(user);
        when(recipeRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(recipeRepository.save(any(Recipe.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Recipe update = recipeWithPortions(8);
        ResponseEntity<Recipe> response = recipeController.updateRecipe(10L, AUTH_HEADER, update);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(8, response.getBody().getPorcije());
    }

    @Test
    @DisplayName("Urejanje z neveljavnim številom porcij: 400 in recept se ne shrani")
    void updateRecipe_invalidPortions_returns400() {
        Recipe existing = recipeWithPortions(4);
        existing.setUser(user);

        when(authService.getUserFromValidToken("abc-123")).thenReturn(user);
        when(recipeRepository.findById(10L)).thenReturn(Optional.of(existing));

        ResponseEntity<Recipe> response =
                recipeController.updateRecipe(10L, AUTH_HEADER, recipeWithPortions(0));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(recipeRepository, never()).save(any(Recipe.class));
        assertEquals(4, existing.getPorcije());
    }

    @Test
    @DisplayName("Urejanje brez števila porcij ohrani obstoječo vrednost")
    void updateRecipe_withoutPortions_keepsExistingValue() {
        Recipe existing = recipeWithPortions(6);
        existing.setUser(user);

        when(authService.getUserFromValidToken("abc-123")).thenReturn(user);
        when(recipeRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(recipeRepository.save(any(Recipe.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<Recipe> response =
                recipeController.updateRecipe(10L, AUTH_HEADER, recipeWithPortions(null));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(6, response.getBody().getPorcije());
    }
}
