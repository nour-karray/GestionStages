// Petits composants d'affichage, sans état.
import { libelle } from '../utils/format.js';

export const Statut = ({ code }) => <span className={'statut statut-' + code.toLowerCase()}>{libelle(code)}</span>;

export const Vide = ({ children }) => <p className="vide">{children}</p>;

export const Erreur = ({ message }) => (message ? <p className="erreur-formulaire" role="alert">{message}</p> : null);

export const Entete = ({ titre, children }) => (
    <header className="entete">
        <h1>{titre}</h1>
        <div className="actions">{children}</div>
    </header>
);

export const Panneau = ({ titre, action, children }) => (
    <section className="panneau">
        <div className="titre-panneau"><h2>{titre}</h2>{action}</div>
        {children}
    </section>
);
