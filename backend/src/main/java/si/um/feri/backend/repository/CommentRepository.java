package si.um.feri.backend.repository;

import si.um.feri.backend.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByRecipeIdOrderByCreatedAtDesc(Long recipeId);
}