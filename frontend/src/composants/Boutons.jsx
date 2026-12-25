import { useState } from 'react';
import { useNotifier } from '../contextes/NotificationContext.jsx';
import { Erreur } from './Affichage.jsx';
import Fenetre from './Fenetre.jsx';
import Formulaire from './Formulaire.jsx';

// Bouton qui appelle l'API : désactivé pendant l'appel, puis affiche le résultat
export function BoutonAction({ action, succes, classe = '', Icone, etiquette, children }) {
    const [enCours, setEnCours] = useState(false);
    const notifier = useNotifier();

    async function executer() {
        setEnCours(true);
        try {
            await action();
            if (succes) {
                notifier(succes);
            }
        } catch (erreur) {
            notifier(erreur.message, 'erreur');
        } finally {
            setEnCours(false);
        }
    }

    return (
        <button type="button" className={'bouton ' + classe} disabled={enCours} aria-label={etiquette}
                title={etiquette} onClick={executer}>
            {Icone && <Icone className="icone" />}{children}
        </button>
    );
}

// Bouton qui demande une confirmation avant d'agir
export function BoutonConfirmation({ titre, texte, libelleAction, action, succes, classe = '', Icone, children }) {
    const [ouvert, setOuvert] = useState(false);
    const [erreur, setErreur] = useState('');
    const [enCours, setEnCours] = useState(false);
    const notifier = useNotifier();

    function ouvrir() {
        setErreur('');
        setOuvert(true);
    }

    async function confirmer() {
        setEnCours(true);
        try {
            await action();
            setOuvert(false);
            notifier(succes);
        } catch (e) {
            setErreur(e.message);
        } finally {
            setEnCours(false);
        }
    }

    return (
        <>
            <button type="button" className={'bouton ' + classe} onClick={ouvrir}>
                {Icone && <Icone className="icone" />}{children}
            </button>
            {ouvert && (
                <Fenetre titre={titre} fermer={() => setOuvert(false)}>
                    <p>{texte}</p>
                    <Erreur message={erreur} />
                    <div className="actions fin">
                        <button type="button" className="bouton" onClick={() => setOuvert(false)}>Fermer</button>
                        <button type="button" className="bouton danger" disabled={enCours} onClick={confirmer}>
                            {libelleAction}
                        </button>
                    </div>
                </Fenetre>
            )}
        </>
    );
}

/*
 * Bouton qui ouvre un formulaire. "champs" est une liste, ou une fonction (éventuellement asynchrone)
 * quand il faut d'abord charger des listes déroulantes.
 */
export function BoutonFormulaire({ champs, titre, libelleAction, envoyer, succes, classe = '', Icone, children }) {
    const [champsOuverts, setChampsOuverts] = useState(null);
    const notifier = useNotifier();

    async function ouvrir() {
        setChampsOuverts(typeof champs === 'function' ? await champs() : champs);
    }

    async function valider(donnees) {
        await envoyer(donnees);
        setChampsOuverts(null);
        notifier(succes);
    }

    return (
        <>
            <BoutonAction action={ouvrir} classe={classe} Icone={Icone}>{children}</BoutonAction>
            {champsOuverts && (
                <Fenetre titre={titre} fermer={() => setChampsOuverts(null)}>
                    <Formulaire champs={champsOuverts} libelleAction={libelleAction} envoyer={valider}
                                fermer={() => setChampsOuverts(null)} />
                </Fenetre>
            )}
        </>
    );
}
