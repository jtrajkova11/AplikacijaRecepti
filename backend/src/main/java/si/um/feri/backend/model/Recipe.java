
package si.um.feri.backend.model;

import jakarta.persistence.*;

@Entity
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ime;
    private String opis;
    private String sestavine;
    private int casPriprave;

    @Column(columnDefinition = "TEXT")
    private String imageUrl;

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    // Osnovno število porcij, za katero so zapisane količine sestavin (1-50).
    // Pri starih receptih je null, frontend takrat uporabi 4.
    private Integer porcije;

    public Integer getPorcije() {
        return porcije;
    }

    public void setPorcije(Integer porcije) {
        this.porcije = porcije;
    }

    @ManyToOne
    @JoinColumn(name = "user_id")
    private AppUser user;

    public Recipe() {
    }

    public Recipe(String ime, String opis, String sestavine, int casPriprave) {
        this.ime = ime;
        this.opis = opis;
        this.sestavine = sestavine;
        this.casPriprave = casPriprave;
    }

    public Long getId() {
        return id;
    }

    public String getIme() {
        return ime;
    }

    public void setIme(String ime) {
        this.ime = ime;
    }

    public String getOpis() {
        return opis;
    }

    public void setOpis(String opis) {
        this.opis = opis;
    }

    public String getSestavine() {
        return sestavine;
    }

    public void setSestavine(String sestavine) {
        this.sestavine = sestavine;
    }

    public int getCasPriprave() {
        return casPriprave;
    }

    public void setCasPriprave(int casPriprave) {
        this.casPriprave = casPriprave;
    }

    public AppUser getUser() {
        return user;
    }

    public void setUser(AppUser user) {
        this.user = user;
    }
}
