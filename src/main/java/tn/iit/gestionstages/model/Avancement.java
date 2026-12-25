package tn.iit.gestionstages.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Entité représentant une déclaration d'avancement d'un étudiant
 * sur son stage. Chaque déclaration constitue une nouvelle ligne
 * afin de conserver l'historique de la progression.
 */
@Entity
@Table(name = "avancement")
public class Avancement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Min(0)
    @Max(100)
    @Column(nullable = false)
    private int pourcentage;

    @Column(name = "date_declaration", nullable = false, updatable = false)
    private LocalDateTime dateDeclaration;

    // Relation propriétaire : chaque déclaration appartient à un seul stage
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    // Constructeur sans argument requis par JPA
    public Avancement() {
    }

    // Constructeur paramétré
    public Avancement(String description, int pourcentage, Stage stage) {
        this.description = description;
        this.pourcentage = pourcentage;
        this.stage = stage;
    }

    // Génère automatiquement la date de déclaration lors de l'insertion
    @PrePersist
    protected void initialiserDateDeclaration() {
        this.dateDeclaration = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPourcentage() {
        return pourcentage;
    }

    public void setPourcentage(int pourcentage) {
        this.pourcentage = pourcentage;
    }

    public LocalDateTime getDateDeclaration() {
        return dateDeclaration;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @Override
    public String toString() {
        return "Avancement{" +
                "id=" + id +
                ", pourcentage=" + pourcentage +
                ", dateDeclaration=" + dateDeclaration +
                '}';
    }
}
