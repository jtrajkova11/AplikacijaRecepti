package si.um.feri.backend.model;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;

@Entity
@Table(name = "recipe_comment")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "recipe_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Recipe recipe;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private AppUser user;

    @Column(nullable = false, length = 1000)
    private String text;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Comment() {
    }

    public Comment(Recipe recipe, AppUser user, String text) {
        this.recipe = recipe;
        this.user = user;
        this.text = text;
    }

    public Long getId() { return id; }
    public Recipe getRecipe() { return recipe; }
    public AppUser getUser() { return user; }
    public String getText() { return text; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}