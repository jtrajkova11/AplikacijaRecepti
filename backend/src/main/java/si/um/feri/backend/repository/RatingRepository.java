package si.um.feri.backend.repository;

import si.um.feri.backend.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    Optional<Rating> findByUserIdAndRecipeId(Long userId, Long recipeId);
}