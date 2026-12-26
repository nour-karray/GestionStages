import { X } from 'lucide-react';
import { useEffect, useRef } from 'react';
import { createPortal } from 'react-dom';

// Fenêtre modale (élément <dialog> du navigateur) : la touche Échap la ferme aussi
export default function Fenetre({ titre, fermer, children }) {
    const reference = useRef(null);

    useEffect(() => {
        if (!reference.current.open) {
            reference.current.showModal();
        }
    }, []);

    return createPortal(
        <dialog ref={reference} onClose={fermer} aria-label={titre}>
            <div className="titre-fenetre">
                <h2>{titre}</h2>
                <button type="button" className="bouton rond" aria-label="Fermer la fenêtre" onClick={fermer}>
                    <X className="icone" />
                </button>
            </div>
            {children}
        </dialog>, document.body);
}
