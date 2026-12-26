import { Plus, TrendingUp } from 'lucide-react';
import { api } from '../../api/api.js';
import { Panneau, Vide } from '../../composants/Affichage.jsx';
import { BoutonFormulaire } from '../../composants/Boutons.jsx';
import { dateHeure } from '../../utils/format.js';

export default function Avancements({ stageId, avancements, recharger, peutDeclarer }) {
    const champs = [
        { nom: 'pourcentage', libelle: 'Pourcentage global', type: 'number', requis: true, minimum: 0, maximum: 100,
            valeur: avancements[0]?.pourcentage },
        { nom: 'description', libelle: 'Travail réalisé', type: 'textarea', requis: true }
    ];
    const declarer = peutDeclarer && (
        <BoutonFormulaire titre="Déclarer mon avancement" champs={champs} libelleAction="Déclarer"
                          succes="Avancement déclaré" Icone={Plus}
                          envoyer={async (d) => { await api.post(`/stages/${stageId}/avancements`, d); await recharger(); }}>
            Déclarer
        </BoutonFormulaire>
    );

    return (
        <Panneau titre="Avancement déclaré" Icone={TrendingUp} couleur="vert" action={declarer}>
            {avancements.length === 0 && <Vide>Aucune déclaration.</Vide>}
            <ul className="entrees">
                {avancements.map((a) => (
                    <li key={a.id}>
                        <h3>{a.pourcentage} %</h3>
                        <p className="texte">{a.description}</p>
                        <p className="meta">{dateHeure(a.dateDeclaration)}</p>
                    </li>
                ))}
            </ul>
        </Panneau>
    );
}
