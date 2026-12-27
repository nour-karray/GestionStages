import { CalendarDays, FileText, ListChecks, KeyRound } from 'lucide-react';
import { useState } from 'react';
import { Erreur, Vignette } from '../composants/Affichage.jsx';
import Champ from '../composants/Champ.jsx';
import LienAccueil from '../composants/LienAccueil.jsx';
import { Embleme, Marque } from '../composants/Logo.jsx';
import { useSession } from '../contextes/SessionContext.jsx';

const EMAIL = { nom: 'email', libelle: 'Email', type: 'email', requis: true, autocomplete: 'username' };
const MOT_DE_PASSE = { nom: 'motDePasse', libelle: 'Mot de passe', type: 'password', requis: true,
    autocomplete: 'current-password' };

export default function Connexion() {
    const { connecter } = useSession();
    const [email, setEmail] = useState('');
    const [motDePasse, setMotDePasse] = useState('');
    const [erreur, setErreur] = useState('');
    const [enCours, setEnCours] = useState(false);

    async function soumettre(evenement) {
        evenement.preventDefault();
        setErreur('');
        setEnCours(true);
        try {
            await connecter(email, motDePasse);
        } catch (e) {
            setErreur(e.message);
            setEnCours(false);
        }
    }

    return (
        <main className="connexion quadrillage">
            <div className="entete-connexion">
                <div className="marque"><Marque sousTitre="Suivi des stages universitaires" /></div>
                <LienAccueil />
            </div>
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
                    <Vignette Icone={ListChecks} couleur="vert" />
                    <span><strong>Étapes</strong><small>Validées par l'encadrant</small></span>
                </div>
                <div className="flottante">
                    <Vignette Icone={CalendarDays} couleur="ciel" />
                    <span><strong>Réunions</strong><small>Planifiées et suivies</small></span>
                </div>
                <div className="flottante">
                    <Vignette Icone={FileText} />
                    <span><strong>Livrables</strong><small>Déposés par l'étudiant</small></span>
                </div>
            </div>
        </div>
    );
}
