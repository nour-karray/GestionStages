import { LogOut } from 'lucide-react';
import { Link, useLocation } from 'react-router-dom';
import { useSession } from '../contextes/SessionContext.jsx';
import { libelle } from '../utils/referentiel.js';
import { BoutonAction } from './Boutons.jsx';
import LienAccueil from './LienAccueil.jsx';
import { Marque } from './Logo.jsx';

const ESPACES = {
    ADMINISTRATEUR: 'Administration', ENSEIGNANT: 'Espace encadrant', ETUDIANT: 'Espace stagiaire'
};

export default function Menu({ pages }) {
    const { utilisateur, deconnecter } = useSession();
    return (
        <>
            <header className="barre">
                <Link className="marque" to="/"><Marque sousTitre={ESPACES[utilisateur.role]} /></Link>
                <nav className="pastilles-menu" aria-label="Menu principal">
                    <Liens pages={pages} />
                </nav>
                <LienAccueil />
                <div className={'compte role-' + utilisateur.role.toLowerCase()}>
                    <Link className="lien-profil" to="/profil" title="Mon profil" aria-label="Mon profil">
                        <span className="avatar" aria-hidden="true">{utilisateur.prenom[0]}</span>
                        <span className="nom">{utilisateur.prenom} {utilisateur.nom}</span>
                        <span className="badge">{libelle(utilisateur.role)}</span>
                    </Link>
                    <BoutonAction action={deconnecter} classe="rond" etiquette="Se déconnecter"><LogOut className="icone" /></BoutonAction>
                </div>
            </header>
            {pages.length > 1 && (
                <nav className="menu-mobile" aria-label="Menu mobile"><Liens pages={pages} /></nav>
            )}
        </>
    );
}

function Liens({ pages }) {
    const { pathname } = useLocation();
    // Le détail d'un stage appartient à la liste des stages : page d'accueil de l'enseignant et de l'étudiant
    const listeStages = pages.some((p) => p.chemin === '/stages') ? '/stages' : '/';
    const actif = pathname.startsWith('/stages/') ? listeStages : pathname;

    return pages.map(({ chemin, titre, Icone }) => (
        <Link key={chemin} to={chemin} className={chemin === actif ? 'active' : undefined}
              aria-current={chemin === actif ? 'page' : undefined}>
            <Icone className="icone" />{titre}
        </Link>
    ));
}
