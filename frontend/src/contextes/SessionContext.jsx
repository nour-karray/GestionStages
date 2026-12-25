import { createContext, useContext, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api/api.js';
import { useNotifier } from './NotificationContext.jsx';

const SessionContext = createContext(null);

// Utilisateur connecté, partagé par toute l'application. La session elle-même est gérée par Spring Boot.
export function SessionProvider({ children }) {
    const [utilisateur, setUtilisateur] = useState(null);
    const [chargement, setChargement] = useState(true);
    const notifier = useNotifier();
    const navigate = useNavigate();

    // Au démarrage : une session est-elle déjà ouverte ?
    useEffect(() => {
        api.get('/auth/moi')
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
        setUtilisateur(await api.post('/auth/connexion', { email, motDePasse }));
    }

    async function deconnecter() {
        await api.post('/auth/deconnexion');
        setUtilisateur(null);
        navigate('/');
    }

    return (
        <SessionContext.Provider value={{ utilisateur, chargement, connecter, deconnecter }}>
            {children}
        </SessionContext.Provider>
    );
}

export const useSession = () => useContext(SessionContext);
