import {createContext, useRef, useState} from "react";
import {Modal} from 'bootstrap';

const GlobalModalContext = createContext(null);
const Modals = {};

/**
 * Provides context to a single modal as part of a bigger `ModalContextProvider`.
 * Each `ModalContext` can set the data for a modal and show/hide the modal.
 */
class ModalContext {
    /**
     * Create a new modal context.
     * The modal ID must be unique as it is used to get the modal from the `ModalContextProvider`.
     * @param id The ID of the modal
     * @param defaultInfo The default info
     */
    constructor(id, defaultInfo) {
        const [data, setData] = useState(defaultInfo);
        const modalRef = useRef(null);

        this.data = data;
        this.setData = setData;
        this.modalRef = modalRef;
        this.modal = null;
        this.id = id;
    }

    /**
     * Show this modal. Optionally, give info that should be shown on the modal based on its implementation.
     * @param info Optional info for the modal
     */
    show(info = null) {
        this.setData(info);

        if (this.modal == null) {
            this._getModal();
        }

        this.modal.show();
    }

    /**
     * Hide the modal.
     */
    hide() {
        if (this.modal == null) {
            this._getModal();
        }

        this.modal.hide();
    }

    /**
     * Update the modal reference.
     * @private
     */
    _getModal() {
        if (Modals[this.id] == null || !Modals[this.id]._isShown) {
            Modals[this.id] = new Modal(this.modalRef.current);
        }

        this.modal = Modals[this.id];
    }
}

/**
 * Provides context for multiple modals. Each can be retrieved based on ID.
 */
class ModalContextProvider {
    constructor() {
        this.contexts = {};
    }

    /**
     * Create the context for a modal.
     * The modal name must be unique as it is used to get the modal using `getContext(modalName)`.
     * @param modalName The name of the modal
     * @param defaultInfo The default info for this modal
     * @returns {ModalContext} The created modal context
     */
    createContext(modalName, defaultInfo) {
        const context = new ModalContext(modalName, defaultInfo);
        this.contexts[modalName] = context;
        return context;
    }

    /**
     * Get the modal context using its name. This should only be called _after_ the context was created by the modal.
     * (Make sure the order when creating components is correct!)
     * @param modalName The name of the modal to get
     * @returns {ModalContext|null} The modal context or null
     */
    getContext(modalName) {
        return this.contexts[modalName];
    }
}

export {GlobalModalContext, ModalContext, ModalContextProvider};