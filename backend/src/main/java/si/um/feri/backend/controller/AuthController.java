
package si.um.feri.backend.controller;

import si.um.feri.backend.model.AppUser;
import si.um.feri.backend.model.AuthToken;
import si.um.feri.backend.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            String password = request.get("password");

            if (username == null || username.isBlank()
                    || password == null || password.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Username and password are required"));
            }

            AppUser user = authService.register(username, password);

            return ResponseEntity.status(HttpStatus.CREATED).body(
                    Map.of(
                            "id", user.getId(),
                            "username", user.getUsername(),
                            "message", "Registration successful"
                    )
            );

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            String password = request.get("password");

            if (username == null || username.isBlank()
                    || password == null || password.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Username and password are required"));
            }

            AuthToken token = authService.login(username, password);

            return ResponseEntity.ok(
                    Map.of(
                            "id", token.getUser().getId(),
                            "username", token.getUser().getUsername(),
                            "token", token.getToken(),
                            "role", token.getUser().getRole().name(),
                            "message", "Login successful"
                    )
            );

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid username or password"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody Map<String, String> request) {
        try {
            String token = request.get("token");

            if (token == null || token.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Token is required"));
            }

            authService.logout(token);

            return ResponseEntity.ok(
                    Map.of("message", "Logout successful")
            );

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid token"));
        }
    }
}
