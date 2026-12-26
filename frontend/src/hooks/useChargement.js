import { useCallback, useEffect, useState } from 'react';

/*
 * Charge des données à l'affichage du composant et permet de les recharger après une action.
 * "charger" doit être stable (fonction définie hors du composant ou avec useCallback).
 */
export function useChargement(charger) {
    const [donnees, setDonnees] = useState(null);
    const [erreur, setErreur] = useState(null);

    useEffect(() => {
        // Une réponse arrivée après un changement de page est ignorée
        let actif = true;
        setDonnees(null);
        setErreur(null);
        charger()
            .then((resultat) => actif && setDonnees(resultat))
            .catch((e) => actif && setErreur(e));
        return () => { actif = false; };
    }, [charger]);

    const recharger = useCallback(async () => setDonnees(await charger()), [charger]);

    return { donnees, erreur, recharger };
}
