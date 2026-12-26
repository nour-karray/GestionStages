import { useState } from 'react';
import Champ from './Champ.jsx';
import { Erreur } from './Affichage.jsx';

// Formulaire décrit par une liste de champs, dans une fenêtre (avec "fermer") ou directement dans une page. Les erreurs de validation de l'API s'affichent sous chaque champ.
export default function Formulaire({ champs, libelleAction, envoyer, fermer }) {
    const [valeurs, setValeurs] = useState(() =>
        Object.fromEntries(champs.map((c) => [c.nom, String(c.valeur ?? '')])));
    const [erreurs, setErreurs] = useState({});
    const [message, setMessage] = useState('');
    const [enCours, setEnCours] = useState(false);

    const changer = (nom, valeur) => setValeurs((anciennes) => ({ ...anciennes, [nom]: valeur }));

    async function soumettre(evenement) {
        evenement.preventDefault();
        setErreurs({});
        setMessage('');
        setEnCours(true);
        try {
            // Un champ laissé vide est envoyé à null
            const donnees = Object.fromEntries(
                Object.entries(valeurs).map(([nom, valeur]) => [nom, valeur.trim() === '' ? null : valeur]));
            await envoyer(donnees);
        } catch (erreur) {
            setErreurs(erreur.champs || {});
            setMessage(erreur.message);
        } finally {
            setEnCours(false);
        }
    }

    return (
        <form onSubmit={soumettre}>
            {champs.map((champ) => (
                <Champ key={champ.nom} champ={champ} valeur={valeurs[champ.nom]} erreur={erreurs[champ.nom]}
                       changer={changer} />
            ))}
            <Erreur message={message} />
            <div className="actions fin">
                {fermer && <button type="button" className="bouton" onClick={fermer}>Fermer</button>}
                <button type="submit" className="bouton principal" disabled={enCours}>{libelleAction}</button>
            </div>
        </form>
    );
}
