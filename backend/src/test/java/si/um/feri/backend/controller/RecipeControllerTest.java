package si.um.feri.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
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
 * Unit testi za RecipeController (objava, razvrščanje in urejanje receptov,
 * US-02 in US-03). Repozitorij in AuthService sta nadomeščena
 * z Mockito mocki, zato testi ne potrebujejo podatkovne baze.
 */
@ExtendWith(MockitoExtension.class)
class RecipeControllerTest {

    // Glava Authorization, kot jo pošlje frontend: "Bearer <žeton>"
    private static final String AUTH_HEADER = "Bearer abc-123";

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private RecipeController recipeController;

    private AppUser user;

    // Pred vsakim testom ustvarimo navadnega uporabnika z ID-jem 1
    @BeforeEach
    void setUp() {
        user = new AppUser("ana", "hash");
        ReflectionTestUtils.setField(user, "id", 1L);
    }

    @Test
    @DisplayName("Objava recepta: prijavljen uporabnik postane avtor recepta (201)")
    void createRecipe_validToken_setsOwnerAndReturns201() {
        when(authService.getUserFromValidToken("abc-123")).thenReturn(user);
        // save() vrne isti objekt, ki ga je dobil
        when(recipeRepository.save(any(Recipe.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Recipe input = new Recipe("Jabolčna pita", "Sladica", "jabolka, moka", 60);

        ResponseEntity<Recipe> response = recipeController.createRecipe(AUTH_HEADER, input);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertSame(user, response.getBody().getUser());
        verify(recipeRepository).save(input);
    }

    @Test
    @DisplayName("Razvrščanje: po času priprave padajoče je najprej recept z najdaljšim časom")
    void getAllRecipes_sortByPrepTimeDescending_returnsLongestFirst() {
        // Controller seznam razvršča na mestu, zato mora biti seznam spremenljiv
        List<Recipe> stored = new ArrayList<>(List.of(
                recipeWithPrepTime("Hitra solata", 10),
                recipeWithPrepTime("Goveji golaž", 90),
                recipeWithPrepTime("Jabolčna pita", 30)));
        when(recipeRepository.findAll()).thenReturn(stored);

        List<Recipe> result = recipeController.getAllRecipes(null, "casPriprave", "desc");

        List<Integer> times = result.stream().map(Recipe::getCasPriprave).toList();
        assertEquals(List.of(90, 30, 10), times);
    }

    @Test
    @DisplayName("Urejanje recepta: uporabnik, ki ni lastnik, dobi 403 in recept se ne spremeni")
    void updateRecipe_notOwner_returns403AndDoesNotSave() {
        AppUser otherUser = new AppUser("boris", "hash");
        ReflectionTestUtils.setField(otherUser, "id", 2L);

        Recipe existing = recipeWithPrepTime("Goveji golaž", 90);
        existing.setUser(otherUser); // recept pripada borisu, prijavljena je ana

        when(authService.getUserFromValidToken("abc-123")).thenReturn(user);
        when(recipeRepository.findById(10L)).thenReturn(Optional.of(existing));

        Recipe update = recipeWithPrepTime("Spremenjeno ime", 5);

        ResponseEntity<Recipe> response = recipeController.updateRecipe(10L, AUTH_HEADER, update);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("Goveji golaž", existing.getIme());
        verify(recipeRepository, never()).save(any(Recipe.class));
    }

    @Test
    @DisplayName("Objava recepta: prazno ime je neveljaven vnos in vrne 400")
    void createRecipe_blankName_returns400AndDoesNotSave() {
        // POZOR: ta test trenutno PADE. Odkrije napako v createRecipe, ki sprejme
        // recept s praznim imenom in vrne 201 namesto 400 (glej testiranje/porocilo_testiranja.md).
        when(authService.getUserFromValidToken("abc-123")).thenReturn(user);

        Recipe input = new Recipe("   ", "Opis", "jabolka, moka", 60);

        ResponseEntity<Recipe> response = recipeController.createRecipe(AUTH_HEADER, input);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(recipeRepository, never()).save(any(Recipe.class));
    }

    // Pomožna metoda: ustvari recept z danim imenom in časom priprave ter ID-jem 10
    private Recipe recipeWithPrepTime(String name, int prepTime) {
        Recipe recipe = new Recipe(name, "Opis", "sestavine", prepTime);
        ReflectionTestUtils.setField(recipe, "id", 10L);
        return recipe;
    }
}
