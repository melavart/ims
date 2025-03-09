import {useRef, useState} from "react";
import {Modal} from 'bootstrap';

class ModalHelper {
    constructor() {
        const [modalInfo, setModalInfo] = useState({});
        this.modalInfo = modalInfo;
        this.setModalInfo = setModalInfo;

        this.modalRef = useRef(null);
        this.modal = null;
    }

    show() {
        if (this.modal == null) {
            this.modal = new Modal(this.modalRef.current);
        }

        this.modal.show();
    }
}

export default ModalHelper;