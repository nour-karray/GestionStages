// Un champ de formulaire contrôlé par React : { nom, libelle, type, requis, options, aide, max, minimum, maximum }
export default function Champ({ champ, valeur, erreur, changer }) {
    const id = 'champ-' + champ.nom;
    const communs = {
        id, name: champ.nom, required: champ.requis, value: valeur,
        onChange: (e) => changer(champ.nom, e.target.value),
        'aria-invalid': erreur ? true : undefined, 'aria-describedby': id + '-erreur'
    };
    return (
        <div className="champ">
            <label htmlFor={id}>{champ.libelle}{!champ.requis && <small> (facultatif)</small>}</label>
            {champ.type === 'select' && (
                <select {...communs}>
                    {champ.options.map((o) => <option key={o.valeur} value={o.valeur}>{o.texte}</option>)}
                </select>
            )}
            {champ.type === 'textarea' && <textarea {...communs} rows={4} />}
            {champ.type !== 'select' && champ.type !== 'textarea' && (
                <input {...communs} type={champ.type || 'text'} maxLength={champ.max} min={champ.minimum}
                       max={champ.maximum} autoComplete={champ.autocomplete || 'off'} />
            )}
            {champ.aide && <small>{champ.aide}</small>}
            <span className="erreur-champ" id={id + '-erreur'}>{erreur}</span>
        </div>
    );
}
