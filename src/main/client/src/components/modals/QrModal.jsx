import {useContext, useEffect, useRef, useState} from "react";
import {GlobalModalContext} from "../../utils/modal.jsx";
import {QRCodeCanvas} from "qrcode.react";

function QrModal() {
    const modalContextProvider = useContext(GlobalModalContext);
    const QRModalContext = modalContextProvider.createContext("QR.Modal", null);
    const qrRef = useRef(null);
    const [download, setDownload] = useState({value: null, url: ""});

    useEffect(() => {
        generateUrl()
    });

    function generateUrl() {
        console.log("Attempting update...")
        if (qrRef.current == null) {
            return;
        }

        if (QRModalContext.data === download.value) {
            return;
        }

        console.log("Updating QR");

        const canvas = qrRef.current;
        setDownload({value: QRModalContext.data, url: canvas.toDataURL()})
    }

    return <div className="modal fade" id="QRModal" tabIndex="-1" aria-labelledby="QRModal" aria-hidden="true"
                ref={QRModalContext.modalRef} onLoad={() => generateUrl()}>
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
                            <QRCodeCanvas value={QRModalContext.data} title={QRModalContext.data} ref={qrRef}/>
                    }
                </div>
                <div className="modal-footer">
                    <button type="button" className="btn btn-outline-secondary" data-bs-dismiss="modal">
                        Close
                    </button>
                    <a className="btn btn-outline-primary" href={download.url} download={"QR-" + QRModalContext.data}>
                        <i className="bi bi-download me-2"></i> Download
                    </a>
                </div>
            </div>
        </div>
    </div>;
}

export default QrModal;