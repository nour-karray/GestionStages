import { Search } from 'lucide-react';
import { useEffect, useRef, useState } from 'react';

// Recherche : attend une courte pause dans la frappe avant de prévenir le parent (donc d'appeler l'API)
export function Recherche({ libelle, rechercher }) {
    const [texte, setTexte] = useState('');
    const minuterie = useRef(null);

    useEffect(() => () => clearTimeout(minuterie.current), []);

    function changer(valeur) {
        setTexte(valeur);
        clearTimeout(minuterie.current);
        minuterie.current = setTimeout(() => rechercher(valeur.trim()), 300);
    }

    return (
        <div className="recherche">
            <Search className="icone" />
            <input type="search" placeholder={libelle} aria-label={libelle} value={texte}
                   onChange={(e) => changer(e.target.value)} />
        </div>
    );
}

export function Filtre({ libelle, options, valeur, changer }) {
    return (
        <select aria-label={libelle} value={valeur} onChange={(e) => changer(e.target.value)}>
            {options.map((o) => <option key={o.valeur} value={o.valeur}>{o.texte}</option>)}
        </select>
    );
}

// Filtre à choix unique affiché sous forme de pastilles, quand il y a peu d'options
export function Pastilles({ libelle, options, valeur, changer }) {
    return (
        <div className="actions" role="group" aria-label={libelle}>
            {options.map((o) => (
                <button key={o.valeur} type="button" className="pastille" aria-pressed={o.valeur === valeur}
                        onClick={() => changer(o.valeur)}>{o.texte}</button>
            ))}
        </div>
    );
}
