
package si.um.feri.backend.repository;

import si.um.feri.backend.model.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    List<Recipe> findByImeContainingIgnoreCase(String ime);

    List<Recipe> findByUserId(Long userId);

    Optional<Recipe> findByIdAndUserId(Long id, Long userId);

    @Modifying
    @Query("UPDATE Recipe r SET r.user = NULL WHERE r.user.id = :userId")
    void detachRecipesFromUser(@Param("userId") Long userId);
}
