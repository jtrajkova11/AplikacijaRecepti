package si.um.feri.backend.model;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(
        name = "rating",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"user_id", "recipe_id"})
        }
)
public class Rating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private AppUser user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "recipe_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Recipe recipe;

    @Column(nullable = false)
    private int score;

    public Rating() {
    }

    public Rating(AppUser user, Recipe recipe, int score) {
        this.user = user;
        this.recipe = recipe;
        this.score = score;
    }

    public Long getId() { return id; }
    public AppUser getUser() { return user; }
    public Recipe getRecipe() { return recipe; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
}
