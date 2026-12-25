import { ArrowRight, CalendarDays, CircleCheck, KeyRound, TrendingUp } from 'lucide-react';
import { useState } from 'react';
import { Erreur, Vignette } from '../composants/Affichage.jsx';
import Champ from '../composants/Champ.jsx';
import { Embleme, Marque } from '../composants/Logo.jsx';
import { useSession } from '../contextes/SessionContext.jsx';

const EMAIL = { nom: 'email', libelle: 'Email', type: 'email', requis: true, autocomplete: 'username' };
const MOT_DE_PASSE = { nom: 'motDePasse', libelle: 'Mot de passe', type: 'password', requis: true,
    autocomplete: 'current-password' };

// Comptes fictifs du profil "demo", proposés en développement seulement (voir .env.development)
const COMPTES_DEMO = import.meta.env.VITE_ACCES_RAPIDE === 'true' ? [
    { nom: 'Administrateur', email: 'admin@gmail.com', motDePasse: '0000' },
    { nom: 'Enseignant', email: 'enseignant@gmail.com', motDePasse: '0000' },
    { nom: 'Étudiant', email: 'etudiant@gmail.com', motDePasse: '0000' }
] : [];

export default function Connexion() {
    const { connecter } = useSession();
    const [email, setEmail] = useState('');
    const [motDePasse, setMotDePasse] = useState('');
    const [erreur, setErreur] = useState('');
    const [enCours, setEnCours] = useState(false);

    async function ouvrirSession(emailSaisi, motDePasseSaisi) {
        setErreur('');
        setEnCours(true);
        try {
            await connecter(emailSaisi, motDePasseSaisi);
        } catch (e) {
            setErreur(e.message);
            setEnCours(false);
        }
    }

    function soumettre(evenement) {
        evenement.preventDefault();
        ouvrirSession(email, motDePasse);
    }

    return (
        <main className="connexion quadrillage">
            <div className="marque"><Marque sousTitre="Suivi des stages universitaires" /></div>
            <div className="connexion-grille">
                <Presentation />
                <div className="carte">
                    <form onSubmit={soumettre}>
                        <h2>Ravi de vous revoir</h2>
                        <p>Entrez vos identifiants pour accéder à votre espace.</p>
                        <Champ champ={EMAIL} valeur={email} changer={(nom, valeur) => setEmail(valeur)} />
                        <Champ champ={MOT_DE_PASSE} valeur={motDePasse} changer={(nom, valeur) => setMotDePasse(valeur)} />
                        <Erreur message={erreur} />
                        <button type="submit" className="bouton principal" disabled={enCours}>
                            <KeyRound className="icone" />Se connecter
                        </button>
                    </form>
                    {COMPTES_DEMO.length > 0 && (
                        <div className="acces-rapide">
                            <p>Accès rapide aux comptes de démonstration</p>
                            <div>
                                {COMPTES_DEMO.map((c) => (
                                    <button key={c.email} type="button" className="bouton" disabled={enCours}
                                            onClick={() => ouvrirSession(c.email, c.motDePasse)}>
                                        {c.nom}<ArrowRight className="icone" />
                                    </button>
                                ))}
                            </div>
                        </div>
                    )}
                </div>
            </div>
        </main>
    );
}

function Presentation() {
    return (
        <div className="presentation">
            <h1>Suivez chaque stage, <span className="texte-degrade">de l'affectation au rapport final.</span></h1>
            <p>
                L'administration affecte les encadrants, l'enseignant valide les étapes et l'étudiant déclare son
                avancement et dépose ses livrables.
            </p>
            <div className="scene quadrillage" aria-hidden="true">
                <span className="orbite" /><span className="orbite interne" />
                <Embleme />
                <div className="flottante">
                    <Vignette Icone={CircleCheck} couleur="vert" />
                    <span><strong>Conception UML</strong><small>Étape validée</small></span>
                </div>
                <div className="flottante">
                    <Vignette Icone={CalendarDays} couleur="ciel" />
                    <span><strong>Revue de conception</strong><small>Réunion planifiée</small></span>
                </div>
                <div className="flottante">
                    <Vignette Icone={TrendingUp} />
                    <span><strong>45 % réalisé</strong><small>Avancement déclaré</small></span>
                </div>
            </div>
        </div>
    );
}
