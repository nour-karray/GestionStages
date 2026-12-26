import { CalendarDays, NotebookPen, Pencil, Plus, X } from 'lucide-react';
import { api } from '../../api/api.js';
import { Panneau, Statut, Vide } from '../../composants/Affichage.jsx';
import { BoutonConfirmation, BoutonFormulaire } from '../../composants/Boutons.jsx';
import { dateHeure, joindre } from '../../utils/format.js';

const champs = (r) => [
    { nom: 'objet', libelle: 'Objet', requis: true, max: 200, valeur: r?.objet },
    { nom: 'dateHeure', libelle: 'Date et heure', type: 'datetime-local', requis: true,
        valeur: r?.dateHeure.substring(0, 16) },
    { nom: 'lieu', libelle: 'Lieu ou lien', max: 500, valeur: r?.lieu }
];

const CHAMPS_COMPTE_RENDU = [{ nom: 'compteRendu', libelle: 'Compte rendu', type: 'textarea', requis: true,
    aide: 'La réunion passera au statut « Réalisée ».' }];

export default function Reunions({ stageId, reunions, recharger, peutGerer }) {
    const planifier = peutGerer && (
        <BoutonFormulaire titre="Planifier une réunion" champs={champs()} libelleAction="Planifier"
                          succes="Réunion planifiée" Icone={Plus}
                          envoyer={async (d) => { await api.post(`/stages/${stageId}/reunions`, d); await recharger(); }}>
            Planifier
        </BoutonFormulaire>
    );

    return (
        <Panneau titre="Réunions" Icone={CalendarDays} couleur="ciel" action={planifier}>
            {reunions.length === 0 && <Vide>Aucune réunion.</Vide>}
            <ul className="entrees">
                {reunions.map((r) => (
                    <li key={r.id}>
                        <h3>{r.objet}</h3><Statut code={r.statut} />
                        <p className="meta">{joindre(dateHeure(r.dateHeure), r.lieu)}</p>
                        {r.compteRendu && <p className="texte">{r.compteRendu}</p>}
                        {peutGerer && r.statut === 'PLANIFIEE' && (
                            <div className="actions">
                                <BoutonFormulaire titre="Compte rendu de la réunion" champs={CHAMPS_COMPTE_RENDU}
                                                  libelleAction="Enregistrer" succes="Compte rendu enregistré" Icone={NotebookPen}
                                                  envoyer={async (d) => { await api.post(`/reunions/${r.id}/compte-rendu`, d); await recharger(); }}>
                                    Compte rendu
                                </BoutonFormulaire>
                                <BoutonFormulaire titre="Modifier la réunion" champs={champs(r)}
                                                  libelleAction="Enregistrer" succes="Réunion modifiée" Icone={Pencil}
                                                  envoyer={async (d) => { await api.put(`/reunions/${r.id}`, d); await recharger(); }}>
                                    Modifier
                                </BoutonFormulaire>
                                <BoutonConfirmation titre="Annuler cette réunion ?" libelleAction="Annuler la réunion"
                                                    texte="Elle restera visible dans l'historique." classe="danger"
                                                    succes="Réunion annulée" Icone={X}
                                                    action={async () => { await api.post(`/reunions/${r.id}/annulation`); await recharger(); }}>
                                    Annuler
                                </BoutonConfirmation>
                            </div>
                        )}
                    </li>
                ))}
            </ul>
        </Panneau>
    );
}
