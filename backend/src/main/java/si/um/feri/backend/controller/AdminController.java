
package si.um.feri.backend.controller;

import si.um.feri.backend.model.AppUser;
import si.um.feri.backend.repository.AppUserRepository;
import si.um.feri.backend.repository.AuthTokenRepository;
import si.um.feri.backend.repository.FavoriteRepository;
import si.um.feri.backend.repository.RecipeRepository;
import si.um.feri.backend.service.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:5173")
public class AdminController {

    private final AppUserRepository appUserRepository;
    private final AuthTokenRepository authTokenRepository;
    private final FavoriteRepository favoriteRepository;
    private final RecipeRepository recipeRepository;
    private final AuthService authService;

    public AdminController(
            AppUserRepository appUserRepository,
            AuthTokenRepository authTokenRepository,
            FavoriteRepository favoriteRepository,
            RecipeRepository recipeRepository,
            AuthService authService) {

        this.appUserRepository = appUserRepository;
        this.authTokenRepository = authTokenRepository;
        this.favoriteRepository = favoriteRepository;
        this.recipeRepository = recipeRepository;
        this.authService = authService;
    }

    @GetMapping("/users")
    public ResponseEntity<?> getUsers(
            @RequestHeader(value = "Authorization", required = false)
            String authorization) {

        AppUser admin = getUserFromAuthorization(authorization);

        if (admin == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (admin.getRole() != AppUser.Role.ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        List<AppUser> users = appUserRepository.findAll();

        return ResponseEntity.ok(users);
    }

    @DeleteMapping("/users/{userId}")
    @Transactional
    public ResponseEntity<?> deleteUser(
            @PathVariable Long userId,
            @RequestHeader(value = "Authorization", required = false)
            String authorization) {

        AppUser admin = getUserFromAuthorization(authorization);

        if (admin == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (admin.getRole() != AppUser.Role.ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        if (admin.getId().equals(userId)) {
            return ResponseEntity.badRequest()
                    .body("Administrator cannot delete their own account.");
        }

        AppUser user = appUserRepository.findById(userId).orElse(null);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        favoriteRepository.deleteAllByUserId(userId);
        authTokenRepository.deleteAllByUserId(userId);
        recipeRepository.detachRecipesFromUser(userId);
        appUserRepository.delete(user);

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
