package tn.iit.gestionstages;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GestionStagesApplication {

    // Fuseau métier unique : les dates automatiques (LocalDateTime.now()) et les réunions
    // sont ainsi interprétées de la même façon en local et dans Docker (conteneur en UTC par défaut)
    public static final String FUSEAU_METIER = "Africa/Tunis";

    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone(FUSEAU_METIER));
        SpringApplication.run(GestionStagesApplication.class, args);
    }
}
