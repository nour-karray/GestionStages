import { Link, NavLink } from 'react-router-dom';
import { useSession } from '../contextes/SessionContext.jsx';
import { libelle } from '../utils/format.js';
import { BoutonAction } from './Boutons.jsx';

export default function Menu({ pages }) {
    const { utilisateur, deconnecter } = useSession();
    return (
        <div className="barre">
            <Link className="marque" to="/">Gestion des stages</Link>
            <nav aria-label="Menu principal">
                {pages.map((p) => <NavLink key={p.chemin} to={p.chemin} end={p.chemin === '/'}>{p.titre}</NavLink>)}
            </nav>
            <div className="compte">
                <span>{utilisateur.prenom} {utilisateur.nom}<small>{libelle(utilisateur.role)}</small></span>
                <BoutonAction action={deconnecter}>Se déconnecter</BoutonAction>
            </div>
        </div>
    );
}
