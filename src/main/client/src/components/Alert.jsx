import {useContext} from "react";
import PropTypes from "prop-types";
import {AlertContext, createAlertSetter} from "../utils/alert.jsx";

function AlertLevel({level}) {
    if (level === "error" || level === "danger") {
        return <span className="text-danger-emphasis"><i className="bi bi-exclamation-circle me-2"></i>Error</span>
    }

    if (level === "warning") {
        return <span className="text-warning"><i className="bi bi-exclamation-circle me-2"></i>Warning</span>
    }

    if (level === "success") {
        return <span className="text-success-emphasis"><i className="bi bi-check-circle me-2"></i>Success</span>
    }

    return <span className="text-info-emphasis"><i className="bi bi-info-circle me-2"></i>Info</span>
}

AlertLevel.propTypes = {
    level: PropTypes.oneOf(["error", "danger", "warning", "success"]).isRequired
}

function Alert({alertRef, alert}) {
    createAlertSetter(useContext(AlertContext));

    if (alert == null) {
        alert = {
            level: "",
            content: ""
        }
    }

    return (<div className="toast" role="alert" aria-live="assertive" aria-atomic="true" ref={alertRef}>
        <div className="toast-header">
            <AlertLevel level={alert.level}/>
            <button type="button" className="ms-auto btn-close" data-bs-dismiss="toast" aria-label="Close"></button>
        </div>
        <div className="toast-body">
            {alert.content}
        </div>
    </div>);
}

Alert.propTypes = {
    alertRef: PropTypes.shape({current: PropTypes.instanceOf(Element)}).isRequired,
    alert: PropTypes.exact({level: PropTypes.string.isRequired, content: PropTypes.string.isRequired}).isRequired
}


export default Alert;