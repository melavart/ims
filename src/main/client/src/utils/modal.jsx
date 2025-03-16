import {createContext, useRef, useState} from "react";
import {Modal} from 'bootstrap';

const GlobalModalContext = createContext(null);
const Modals = {};

class ModalContext {
    constructor(id, defaultInfo) {
        const [data, setData] = useState(defaultInfo);
        const modalRef = useRef(null);

        this.data = data;
        this.setData = setData;
        this.modalRef = modalRef;
        this.modal = null;
        this.id = id;
    }

    show(info = null) {
        this.setData(info);

        if (this.modal == null) {
            this.getModal();
        }

        this.modal.show();
    }

    hide() {
        if (this.modal == null) {
            this.getModal();
        }

        this.modal.hide();
    }

    getModal() {
        if (Modals[this.id] == null || !Modals[this.id]._isShown) {
            Modals[this.id] = new Modal(this.modalRef.current);
        }

        this.modal = Modals[this.id];
    }
}

class ModalContextProvider {
    constructor() {
        this.contexts = {};
    }

    createContext(modalName, defaultInfo) {
        const context = new ModalContext(modalName, defaultInfo);
        this.contexts[modalName] = context;
        return context;
    }

    getContext(modalName) {
        return this.contexts[modalName];
    }
}

export {GlobalModalContext, ModalContext, ModalContextProvider};