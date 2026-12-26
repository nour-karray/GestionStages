import { MessageSquare, Plus } from 'lucide-react';
import { api } from '../../api/api.js';
import { Panneau, Vide } from '../../composants/Affichage.jsx';
import { BoutonFormulaire } from '../../composants/Boutons.jsx';
import { dateHeure, joindre } from '../../utils/format.js';
import { champEtape, champsObservation } from './champsSuivi.js';

export default function Observations({ stageId, etapes, observations, recharger, peutAjouter }) {
    const ajouter = peutAjouter && (
        <BoutonFormulaire titre="Ajouter une observation" champs={[...champsObservation, champEtape(etapes)]}
                          libelleAction="Ajouter" succes="Observation ajoutée" Icone={Plus}
                          envoyer={async (d) => { await api.post(`/stages/${stageId}/observations`, d); await recharger(); }}>
            Ajouter
        </BoutonFormulaire>
    );

    return (
        <Panneau titre="Observations de l'encadrant" Icone={MessageSquare} couleur="ambre" action={ajouter}>
            {observations.length === 0 && <Vide>Aucune observation.</Vide>}
            <ul className="entrees">
                {observations.map((o) => (
                    <li key={o.id}>
                        <p className="texte">{o.commentaire}</p>
                        {o.recommandation && <p className="texte"><strong>Recommandation : </strong>{o.recommandation}</p>}
                        <p className="meta">{joindre(o.auteur.libelle, dateHeure(o.dateCreation), o.etape?.libelle)}</p>
                    </li>
                ))}
            </ul>
        </Panneau>
    );
}
