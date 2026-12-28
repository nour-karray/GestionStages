import { House } from 'lucide-react';

// Retour à la page d'accueil commune aux interfaces SSR et CSR.
// /web est servi par Spring Boot (Thymeleaf) : un vrai lien, et non un <Link> de React Router.
export default function LienAccueil() {
    return (
        <a className="lien-accueil" href="/web" title="Accueil du projet" aria-label="Accueil du projet">
            <House className="icone" /><span>Accueil du projet</span>
        </a>
    );
}
