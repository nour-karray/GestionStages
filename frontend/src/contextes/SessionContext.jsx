import { createContext, useContext, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api/api.js';
import { definirReferentiel } from '../utils/referentiel.js';
import { useNotifier } from './NotificationContext.jsx';

const SessionContext = createContext(null);

// Les listes de valeurs sont chargées avant d'afficher les pages qui les utilisent
async function avecReferentiel(utilisateur) {
    definirReferentiel(await api.get('/referentiels'));
    return utilisateur;
}

// Utilisateur connecté, partagé par toute l'application. La session elle-même est gérée par Spring Boot.
export function SessionProvider({ children }) {
    const [utilisateur, setUtilisateur] = useState(null);
    const [chargement, setChargement] = useState(true);
    const notifier = useNotifier();
    const navigate = useNavigate();

    // Au démarrage : une session est-elle déjà ouverte ?
    useEffect(() => {
        api.get('/auth/moi')
            .then(avecReferentiel)
            .then(setUtilisateur)
            .catch((erreur) => {
                if (erreur.statut !== 401) {
                    notifier(erreur.message, 'erreur');
                }
            })
            .finally(() => setChargement(false));
    }, [notifier]);

    // Événement émis par api.js quand l'API répond 401
    useEffect(() => {
        if (!utilisateur) {
            return undefined;
        }
        const fermer = () => {
            setUtilisateur(null);
            notifier('Votre session a pris fin. Reconnectez-vous.', 'erreur');
        };
        window.addEventListener('session-expiree', fermer);
        return () => window.removeEventListener('session-expiree', fermer);
    }, [utilisateur, notifier]);

    async function connecter(email, motDePasse) {
        const connecte = await api.post('/auth/connexion', { email, motDePasse });
        setUtilisateur(await avecReferentiel(connecte));
    }

    // Après une modification du profil : le nom affiché dans la barre change aussitôt
    const actualiser = (profil) => setUtilisateur((ancien) => ({
        ...ancien, nom: profil.nom, prenom: profil.prenom, email: profil.email
    }));

    async function deconnecter() {
        await api.post('/auth/deconnexion');
        setUtilisateur(null);
        navigate('/');
    }

    return (
        <SessionContext.Provider value={{ utilisateur, chargement, connecter, deconnecter, actualiser }}>
            {children}
        </SessionContext.Provider>
    );
}

export const useSession = () => useContext(SessionContext);
