import {useContext} from "react";
import {GlobalModalContext} from "../utils/modal.jsx";
import ToolTip from "./ToolTip.jsx";
import PropTypes from "prop-types";

function QrButton({value, hint, id}) {
    const modalContextProvider = useContext(GlobalModalContext);
    const context = modalContextProvider.getContext("QR.Modal");

    return <ToolTip title={hint} id={id}>
        <button className="btn btn-outline-primary" onClick={() => {
            context.show(value);
        }}>
            <i className="bi bi-qr-code"></i>
        </button>
    </ToolTip>
}

QrButton.propTypes = {
    value: PropTypes.string.isRequired,
    hint: PropTypes.string.isRequired,
    id: PropTypes.string.isRequired
}

export default QrButton;