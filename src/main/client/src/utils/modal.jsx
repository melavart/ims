import {createContext, useRef, useState} from "react";
import {Modal} from 'bootstrap';
import modal from "bootstrap/js/src/modal.js";

const GlobalModalContext = createContext(null);

class ModalContext {
    constructor(defaultInfo) {
        const [data, setData] = useState(defaultInfo);
        const modalRef = useRef(null);

        this.data = data;
        this.setData = setData;
        this.modalRef = modalRef;
        this.modal = null;
    }

    show(info = null) {
        this.setData(info);

        if (this.modal == null) {
            this.modal = new Modal(this.modalRef.current);
        }

        this.modal.show();
    }
}

class ModalContextProvider {
    constructor() {
        this.contexts = {};
    }

    createContext(modalName, defaultInfo) {
        const context = new ModalContext(defaultInfo);
        this.contexts[modalName] = context;
        return context;
    }

    getContext(modalName) {
        return this.contexts[modalName];
    }
}

export {GlobalModalContext, ModalContext, ModalContextProvider};