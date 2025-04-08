import {useContext} from "react";
import {GlobalModalContext} from "../../utils/modal.jsx";
import QRCode from "react-qr-code";

function QrModal() {
    const modalContextProvider = useContext(GlobalModalContext);
    const QRModalContext = modalContextProvider.createContext("QR.Modal", null);

    return <div className="modal fade" id="QRModal" tabIndex="-1" aria-labelledby="QRModal" aria-hidden="true"
                ref={QRModalContext.modalRef}>
        <div className="modal-dialog">
            <div className="modal-content">
                <div className="modal-header">
                    <h1 className="modal-title fs-5" id="QRModal">Generated QR code</h1>
                    <button type="button" className="btn-close" data-bs-dismiss="modal"
                            aria-label="Close"></button>
                </div>
                <div className="modal-body">
                    {
                        QRModalContext.data == null ? <></> :
                            <QRCode value={QRModalContext.data} title={QRModalContext.data}/>
                    }
                </div>
                <div className="modal-footer">
                    <button type="button" className="btn btn-outline-secondary" data-bs-dismiss="modal">
                        Close
                    </button>
                </div>
            </div>
        </div>
    </div>;
}

export default QrModal;