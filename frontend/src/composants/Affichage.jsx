// Petits composants d'affichage, sans état.
import { libelle } from '../utils/referentiel.js';

export const Statut = ({ code }) => <span className={'statut statut-' + code.toLowerCase()}>{libelle(code)}</span>;

export const Vide = ({ children }) => <p className="vide">{children}</p>;

export const Erreur = ({ message }) => (message ? <p className="erreur-formulaire" role="alert">{message}</p> : null);

export const Entete = ({ titre, sousTitre, children }) => (
    <header className="entete">
        <div>
            <h1>{titre}</h1>
            {sousTitre && <p>{sousTitre}</p>}
        </div>
        {children && <div className="actions">{children}</div>}
    </header>
);

// "Icone" est un composant lucide-react ; "couleur" : ciel, vert, ambre, rose (indigo par défaut)
export const Vignette = ({ Icone, couleur = '' }) => (
    <span className={'vignette ' + couleur} aria-hidden="true"><Icone className="icone" /></span>
);

export const Panneau = ({ titre, Icone, couleur, action, children }) => (
    <section className="panneau">
        <div className="titre-panneau"><h2><Vignette Icone={Icone} couleur={couleur} />{titre}</h2>{action}</div>
        {children}
    </section>
);
