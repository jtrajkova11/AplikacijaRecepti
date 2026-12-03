package si.um.feri.backend.controller;

import si.um.feri.backend.model.AppUser;
import si.um.feri.backend.model.Comment;
import si.um.feri.backend.model.Rating;
import si.um.feri.backend.model.Recipe;
import si.um.feri.backend.repository.CommentRepository;
import si.um.feri.backend.repository.RatingRepository;
import si.um.feri.backend.repository.RecipeRepository;
import si.um.feri.backend.service.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api")
public class FeedbackController {

    private final CommentRepository commentRepository;
    private final RatingRepository ratingRepository;
    private final RecipeRepository recipeRepository;
    private final AuthService authService;

    public FeedbackController(
            CommentRepository commentRepository,
            RatingRepository ratingRepository,
            RecipeRepository recipeRepository,
            AuthService authService) {
        this.commentRepository = commentRepository;
        this.ratingRepository = ratingRepository;
        this.recipeRepository = recipeRepository;
        this.authService = authService;
    }

    @GetMapping("/feedback/summary")
    public Map<Long, Map<String, Object>> getSummary(
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        AppUser user = getUserFromAuthorization(authorization);

        Map<Long, List<Rating>> grouped = ratingRepository.findAll().stream()
                .collect(Collectors.groupingBy(r -> r.getRecipe().getId()));

        Map<Long, Map<String, Object>> result = new HashMap<>();

        grouped.forEach((recipeId, ratings) -> {
            double average = ratings.stream()
                    .mapToInt(Rating::getScore)
                    .average()
                    .orElse(0);

            Integer mine = user == null ? null : ratings.stream()
                    .filter(r -> r.getUser().getId().equals(user.getId()))
                    .map(Rating::getScore)
                    .findFirst()
                    .orElse(null);

            Map<String, Object> entry = new HashMap<>();
            entry.put("average", Math.round(average * 10) / 10.0);
            entry.put("count", ratings.size());
            entry.put("mine", mine);

            result.put(recipeId, entry);
        });

        return result;
    }

    @PutMapping("/recipes/{recipeId}/rating")
    public ResponseEntity<?> rateRecipe(
            @PathVariable Long recipeId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody Map<String, Integer> body) {

        AppUser user = getUserFromAuthorization(authorization);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Integer score = body.get("score");

        if (score == null || score < 1 || score > 5) {
            return ResponseEntity.badRequest().body("Score must be between 1 and 5");
        }

        Recipe recipe = recipeRepository.findById(recipeId).orElse(null);

        if (recipe == null) {
            return ResponseEntity.notFound().build();
        }

        Rating rating = ratingRepository
                .findByUserIdAndRecipeId(user.getId(), recipeId)
                .orElse(new Rating(user, recipe, score));

        rating.setScore(score);
        ratingRepository.save(rating);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/recipes/{recipeId}/comments")
    public List<Map<String, Object>> getComments(@PathVariable Long recipeId) {
        return commentRepository.findByRecipeIdOrderByCreatedAtDesc(recipeId)
                .stream()
                .map(this::toMap)
                .toList();
    }

    @PostMapping("/recipes/{recipeId}/comments")
    public ResponseEntity<?> addComment(
            @PathVariable Long recipeId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody Map<String, String> body) {

        AppUser user = getUserFromAuthorization(authorization);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String text = body.get("text");

        if (text == null || text.isBlank() || text.length() > 1000) {
            return ResponseEntity.badRequest().body("Invalid comment");
        }

        Recipe recipe = recipeRepository.findById(recipeId).orElse(null);

        if (recipe == null) {
            return ResponseEntity.notFound().build();
        }

        Comment saved = commentRepository.save(new Comment(recipe, user, text.trim()));

        return ResponseEntity.status(HttpStatus.CREATED).body(toMap(saved));
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable Long commentId,
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        AppUser user = getUserFromAuthorization(authorization);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (user.getRole() != AppUser.Role.ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        if (!commentRepository.existsById(commentId)) {
            return ResponseEntity.notFound().build();
        }

        commentRepository.deleteById(commentId);

        return ResponseEntity.noContent().build();
    }

    private Map<String, Object> toMap(Comment comment) {
        return Map.of(
                "id", comment.getId(),
                "text", comment.getText(),
                "username", comment.getUser().getUsername(),
                "createdAt", comment.getCreatedAt().toString()
        );
    }

    private AppUser getUserFromAuthorization(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }

        try {
            return authService.getUserFromValidToken(authorization.substring(7));
        } catch (RuntimeException exception) {
            return null;
        }
    }
}