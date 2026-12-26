package tn.iit.gestionstages.securite;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Rôles autorisés sur un contrôleur REST ou sur une de ses méthodes (la méthode est prioritaire).
 * Sans cette annotation, il suffit d'être connecté.
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RolesAutorises {

    Role[] value();
}
