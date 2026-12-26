import { useEffect, useState } from 'react';
import { api, avecParametres } from '../api/api.js';
import { Erreur, Vide } from './Affichage.jsx';

/*
 * Tableau paginé côté serveur. "adresse" contient déjà les filtres ; augmenter "version" recharge la liste.
 * Pour revenir à la première page quand un filtre change, le parent donne key={adresse}.
 */
function ListePaginee({ adresse, colonnes, messageVide, version = 0 }) {
    const [page, setPage] = useState(0);
    const [resultat, setResultat] = useState(null);
    const [erreur, setErreur] = useState('');

    useEffect(() => {
        // Une réponse lente ne doit pas remplacer une réponse plus récente
        let actif = true;
        api.get(adresse + (adresse.includes('?') ? '&' : '?') + `page=${page}&taille=10`)
            .then((r) => {
                if (!actif) {
                    return;
                }
                if (r.contenu.length === 0 && page > 0) {
                    // La dernière ligne de la page vient d'être supprimée
                    setPage(page - 1);
                } else {
                    setResultat(r);
                    setErreur('');
                }
            })
            .catch((e) => actif && setErreur(e.message));
        return () => { actif = false; };
    }, [adresse, page, version]);

    if (erreur) {
        return <Erreur message={erreur} />;
    }
    if (!resultat) {
        return <Vide>Chargement…</Vide>;
    }
    return (
        <>
            {resultat.contenu.length === 0 ? <Vide>{messageVide}</Vide> : (
                <div className="cadre-tableau">
                    <table>
                        <thead>
                            <tr>{colonnes.map((c) => <th key={c.titre} scope="col">{c.titre}</th>)}</tr>
                        </thead>
                        <tbody>
                            {resultat.contenu.map((ligne) => (
                                <tr key={ligne.id}>
                                    {colonnes.map((c) => (
                                        <td key={c.titre} data-titre={c.titre} className={c.classe}>
                                            {c.valeur(ligne) ?? '—'}
                                        </td>
                                    ))}
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            )}
            {resultat.totalPages > 1 ? (
                <nav className="pagination" aria-label="Pagination">
                    <button type="button" className="bouton" disabled={page === 0}
                            onClick={() => setPage(page - 1)}>Précédent</button>
                    <span>Page {page + 1} sur {resultat.totalPages} ({resultat.totalElements} résultats)</span>
                    <button type="button" className="bouton" disabled={page >= resultat.totalPages - 1}
                            onClick={() => setPage(page + 1)}>Suivant</button>
                </nav>
            ) : <p className="total">{resultat.totalElements} résultat(s)</p>}
        </>
    );
}

export default function Liste({ chemin, parametres = {}, ...reste }) {
    const adresse = avecParametres(chemin, parametres);
    return <ListePaginee key={adresse} adresse={adresse} {...reste} />;
}
