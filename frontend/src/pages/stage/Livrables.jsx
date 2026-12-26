import { FileText, Plus } from 'lucide-react';
import { api } from '../../api/api.js';
import { Panneau, Vide } from '../../composants/Affichage.jsx';
import { BoutonFormulaire } from '../../composants/Boutons.jsx';
import { dateHeure, joindre } from '../../utils/format.js';
import { champEtape } from './champsSuivi.js';

export default function Livrables({ stageId, etapes, livrables, recharger, peutDeposer }) {
    const champs = [
        { nom: 'titre', libelle: 'Titre', requis: true, max: 200 },
        { nom: 'lien', libelle: 'Lien', type: 'url', max: 2048, aide: 'Adresse en http ou https' },
        { nom: 'description', libelle: 'Description', type: 'textarea',
            aide: 'Un lien ou une description est nécessaire.' },
        champEtape(etapes)
    ];
    const deposer = peutDeposer && (
        <BoutonFormulaire titre="Déposer un livrable" champs={champs} libelleAction="Déposer" succes="Livrable déposé" Icone={Plus}
                          envoyer={async (d) => { await api.post(`/stages/${stageId}/livrables`, d); await recharger(); }}>
            Déposer
        </BoutonFormulaire>
    );

    return (
        <Panneau titre="Livrables" Icone={FileText} action={deposer}>
            {livrables.length === 0 && <Vide>Aucun livrable.</Vide>}
            <ul className="entrees">
                {livrables.map((l) => (
                    <li key={l.id}>
                        <h3>{l.lien ? <a href={l.lien} target="_blank" rel="noopener noreferrer">{l.titre}</a> : l.titre}</h3>
                        {l.description && <p className="texte">{l.description}</p>}
                        <p className="meta">{joindre(dateHeure(l.dateDepot), l.etape?.libelle)}</p>
                    </li>
                ))}
            </ul>
        </Panneau>
    );
}
