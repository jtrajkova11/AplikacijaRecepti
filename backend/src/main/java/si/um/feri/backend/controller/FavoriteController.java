
package si.um.feri.backend.controller;

import si.um.feri.backend.model.AppUser;
import si.um.feri.backend.model.Favorite;
import si.um.feri.backend.model.Recipe;
import si.um.feri.backend.repository.FavoriteRepository;
import si.um.feri.backend.repository.RecipeRepository;
import si.um.feri.backend.service.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteRepository favoriteRepository;
    private final RecipeRepository recipeRepository;
    private final AuthService authService;

    public FavoriteController(
            FavoriteRepository favoriteRepository,
            RecipeRepository recipeRepository,
            AuthService authService) {
        this.favoriteRepository = favoriteRepository;
        this.recipeRepository = recipeRepository;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<Recipe>> getFavorites(
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        AppUser user = getUserFromAuthorization(authorization);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        List<Recipe> recipes = favoriteRepository.findByUserId(user.getId())
                .stream()
                .map(Favorite::getRecipe)
                .toList();

        return ResponseEntity.ok(recipes);
    }

    @PostMapping("/{recipeId}")
    public ResponseEntity<?> addFavorite(
            @PathVariable Long recipeId,
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        AppUser user = getUserFromAuthorization(authorization);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or missing token");
        }

        Recipe recipe = recipeRepository.findById(recipeId).orElse(null);

        if (recipe == null) {
            return ResponseEntity.notFound().build();
        }

        if (favoriteRepository.findByUserIdAndRecipeId(user.getId(), recipeId).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Recipe is already in favorites");
        }

        Favorite favorite = new Favorite(user, recipe);
        favoriteRepository.save(favorite);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Recipe added to favorites");
    }

    @DeleteMapping("/{recipeId}")
    public ResponseEntity<Void> removeFavorite(
            @PathVariable Long recipeId,
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        AppUser user = getUserFromAuthorization(authorization);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Favorite favorite = favoriteRepository
                .findByUserIdAndRecipeId(user.getId(), recipeId)
                .orElse(null);

        if (favorite == null) {
            return ResponseEntity.notFound().build();
        }

        favoriteRepository.delete(favorite);

        return ResponseEntity.noContent().build();
    }

    private AppUser getUserFromAuthorization(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }

        String token = authorization.substring(7);

        try {
            return authService.getUserFromValidToken(token);
        } catch (RuntimeException exception) {
            return null;
        }
    }
}
