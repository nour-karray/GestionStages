package tn.iit.gestionstages.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Entité représentant une étape pédagogique à réaliser et à faire
 * valider dans le cadre d'un stage.
 */
@Entity
@Table(name = "etape")
public class Etape {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "date_echeance")
    private LocalDate dateEcheance;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutEtape statut = StatutEtape.A_FAIRE;

    @Column(name = "date_validation")
    private LocalDateTime dateValidation;

    // Contrôle des écritures simultanées (verrouillage optimiste).
    // La valeur par défaut 0 permet d'ajouter la colonne sur des lignes déjà existantes.
    @Version
    @Column(name = "version", nullable = false, columnDefinition = "bigint default 0")
    private long version;

    // Relation propriétaire : chaque étape appartient à un seul stage
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    // Relation facultative et unidirectionnelle vers l'enseignant validateur
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "valide_par_id", nullable = true)
    private Enseignant validePar;

    // Constructeur sans argument requis par JPA
    public Etape() {
    }

    // Constructeur paramétré : statut initialisé automatiquement à A_FAIRE
    public Etape(String titre, String description, LocalDate dateEcheance, Stage stage) {
        this.titre = titre;
        this.description = description;
        this.dateEcheance = dateEcheance;
        this.stage = stage;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public long getVersion() {
        return version;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDateEcheance() {
        return dateEcheance;
    }

    public void setDateEcheance(LocalDate dateEcheance) {
        this.dateEcheance = dateEcheance;
    }

    public StatutEtape getStatut() {
        return statut;
    }

    public void setStatut(StatutEtape statut) {
        this.statut = statut;
    }

    public LocalDateTime getDateValidation() {
        return dateValidation;
    }

    public void setDateValidation(LocalDateTime dateValidation) {
        this.dateValidation = dateValidation;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public Enseignant getValidePar() {
        return validePar;
    }

    public void setValidePar(Enseignant validePar) {
        this.validePar = validePar;
    }

    @Override
    public String toString() {
        return "Etape{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", dateEcheance=" + dateEcheance +
                ", statut=" + statut +
                ", dateValidation=" + dateValidation +
                '}';
    }
}
