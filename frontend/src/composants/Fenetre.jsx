import { useEffect, useRef } from 'react';
import { createPortal } from 'react-dom';

// Fenêtre modale (élément <dialog> du navigateur) : la touche Échap la ferme aussi
export default function Fenetre({ fermer, children }) {
    const reference = useRef(null);

    useEffect(() => {
        if (!reference.current.open) {
            reference.current.showModal();
        }
    }, []);

    return createPortal(<dialog ref={reference} onClose={fermer}>{children}</dialog>, document.body);
}
