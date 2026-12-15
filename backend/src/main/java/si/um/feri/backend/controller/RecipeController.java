
package si.um.feri.backend.controller;

import si.um.feri.backend.model.AppUser;
import si.um.feri.backend.model.Recipe;
import si.um.feri.backend.repository.RecipeRepository;
import si.um.feri.backend.repository.FavoriteRepository;
import si.um.feri.backend.service.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeRepository recipeRepository;
    private final FavoriteRepository favoriteRepository;
    private final AuthService authService;

    static final int MIN_PORCIJE = 1;
    static final int MAX_PORCIJE = 50;
    static final int DEFAULT_PORCIJE = 4;

    public RecipeController(
            RecipeRepository recipeRepository,
            FavoriteRepository favoriteRepository,
            AuthService authService) {
        this.recipeRepository = recipeRepository;
        this.favoriteRepository = favoriteRepository;
        this.authService = authService;
    }

    @PostMapping
    public ResponseEntity<Recipe> createRecipe(
            @RequestHeader("Authorization") String authorization,
            @RequestBody Recipe recipe) {

        AppUser user = getUserFromAuthorization(authorization);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (recipe.getPorcije() == null) {
            recipe.setPorcije(DEFAULT_PORCIJE);
        } else if (!isValidPorcije(recipe.getPorcije())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        recipe.setUser(user);
        Recipe savedRecipe = recipeRepository.save(recipe);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedRecipe);
    }

    @GetMapping
    public List<Recipe> getAllRecipes(
            @RequestParam(required = false) String ime,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        List<Recipe> recipes;

        if (ime != null && !ime.isBlank()) {
            recipes = recipeRepository.findByImeContainingIgnoreCase(ime);
        } else {
            recipes = recipeRepository.findAll();
        }

        if (!sortBy.equals("ime")
                && !sortBy.equals("casPriprave")
                && !sortBy.equals("id")) {
            sortBy = "id";
        }

        final String sortField = sortBy;

        Sort.Direction sortDirection =
                direction.equalsIgnoreCase("desc")
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

        recipes.sort((r1, r2) -> {
            int result;

            if (sortField.equals("ime")) {
                result = r1.getIme().compareToIgnoreCase(r2.getIme());
            } else if (sortField.equals("casPriprave")) {
                result = Integer.compare(
                        r1.getCasPriprave(), r2.getCasPriprave());
            } else {
                result = Long.compare(r1.getId(), r2.getId());
            }

            return sortDirection == Sort.Direction.ASC ? result : -result;
        });

        return recipes;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Recipe> getRecipeById(@PathVariable Long id) {
        Optional<Recipe> recipe = recipeRepository.findById(id);

        return recipe.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Recipe> updateRecipe(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorization,
            @RequestBody Recipe updatedRecipe) {

        AppUser user = getUserFromAuthorization(authorization);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Optional<Recipe> existingRecipe = recipeRepository.findById(id);

        if (existingRecipe.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Recipe recipe = existingRecipe.get();

        if (recipe.getUser() == null
                || !recipe.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        if (updatedRecipe.getPorcije() != null
                && !isValidPorcije(updatedRecipe.getPorcije())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        recipe.setIme(updatedRecipe.getIme());
        recipe.setOpis(updatedRecipe.getOpis());
        recipe.setSestavine(updatedRecipe.getSestavine());
        recipe.setCasPriprave(updatedRecipe.getCasPriprave());
        recipe.setImageUrl(updatedRecipe.getImageUrl());

        if (updatedRecipe.getPorcije() != null) {
            recipe.setPorcije(updatedRecipe.getPorcije());
        }

        Recipe savedRecipe = recipeRepository.save(recipe);

        return ResponseEntity.ok(savedRecipe);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deleteRecipe(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorization) {

        AppUser user = getUserFromAuthorization(authorization);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Optional<Recipe> existingRecipe = recipeRepository.findById(id);

        if (existingRecipe.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Recipe recipe = existingRecipe.get();

        boolean isAdmin = user.getRole() == AppUser.Role.ADMIN;

        boolean isOwner = recipe.getUser() != null
                && recipe.getUser().getId().equals(user.getId());

        if (!isAdmin && !isOwner) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        favoriteRepository.deleteAllByRecipeId(id);

        recipeRepository.delete(recipe);

        return ResponseEntity.noContent().build();
    }

    // Število porcij mora biti celo število med MIN_PORCIJE in MAX_PORCIJE
    private boolean isValidPorcije(int porcije) {
        return porcije >= MIN_PORCIJE && porcije <= MAX_PORCIJE;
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
