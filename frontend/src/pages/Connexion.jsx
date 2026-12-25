import { useState } from 'react';
import { Erreur } from '../composants/Affichage.jsx';
import Champ from '../composants/Champ.jsx';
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
        <main className="connexion">
            <form onSubmit={soumettre}>
                <h1>Gestion des stages</h1>
                <p>Connectez-vous pour suivre vos stages.</p>
                <Champ champ={EMAIL} valeur={email} changer={(nom, valeur) => setEmail(valeur)} />
                <Champ champ={MOT_DE_PASSE} valeur={motDePasse} changer={(nom, valeur) => setMotDePasse(valeur)} />
                <Erreur message={erreur} />
                <button type="submit" className="bouton principal" disabled={enCours}>Se connecter</button>
            </form>
        </main>
    );
}
