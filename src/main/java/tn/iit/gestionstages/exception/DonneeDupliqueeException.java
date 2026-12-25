package tn.iit.gestionstages.exception;

// Une donnée censée être unique existe déjà (email, matricule)
public class DonneeDupliqueeException extends RuntimeException {

    public DonneeDupliqueeException(String message) {
        super(message);
    }
}
