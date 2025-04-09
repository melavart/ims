import {useContext} from "react";
import {GlobalModalContext} from "../utils/modal.jsx";
import ToolTip from "./ToolTip.jsx";

function QrButton({value, hint}) {
    const modalContextProvider = useContext(GlobalModalContext);
    const context = modalContextProvider.getContext("QR.Modal");

    return <ToolTip title={hint}>
        <button className="btn btn-outline-primary" onClick={() => {
            context.show(value);
        }}>
            <i className="bi bi-qr-code"></i>
        </button>
    </ToolTip>
}

export default QrButton;