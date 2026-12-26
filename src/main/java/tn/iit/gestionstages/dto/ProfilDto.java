package tn.iit.gestionstages.dto;

import tn.iit.gestionstages.model.Administrateur;
import tn.iit.gestionstages.model.Enseignant;
import tn.iit.gestionstages.model.Etudiant;
import tn.iit.gestionstages.model.Utilisateur;
import tn.iit.gestionstages.securite.Role;

/**
 * Profil de l'utilisateur connecté. Les champs propres à un autre rôle sont à null.
 */
public record ProfilDto(Long id, Role role, String nom, String prenom, String email, String telephone,
                        String fonction, String matricule, String specialite, String niveau,
                        String grade, String departement) {

    public static ProfilDto depuis(Utilisateur u) {
        Etudiant etudiant = u instanceof Etudiant e ? e : null;
        Enseignant enseignant = u instanceof Enseignant e ? e : null;
        Administrateur admin = u instanceof Administrateur a ? a : null;
        String telephone = etudiant != null ? etudiant.getTelephone()
                : enseignant != null ? enseignant.getTelephone() : null;
        return new ProfilDto(u.getId(), Role.de(u), u.getNom(), u.getPrenom(), u.getEmail(), telephone,
                admin == null ? null : admin.getFonction(),
                etudiant == null ? null : etudiant.getMatricule(),
                etudiant == null ? null : etudiant.getSpecialite(),
                etudiant == null ? null : etudiant.getNiveau(),
                enseignant == null ? null : enseignant.getGrade(),
                enseignant == null ? null : enseignant.getDepartement());
    }
}
