import {createContext, useContext} from "react";
import {Toast} from 'bootstrap';

const AlertContext = createContext(null);

function AlertLevel({level}) {
    if (level === "error" || level === "danger") {
        return <span className="text-danger-emphasis"><i className="bi bi-exclamation-circle me-2"></i>Error</span>
    }

    if (level === "warning") {
        return <span className="text-warning-emphasis"><i className="bi bi-exclamation-circle me-2"></i>Warning</span>
    }

    if (level === "success") {
        return <span className="text-success-emphasis"><i className="bi bi-check-circle me-2"></i>Success</span>
    }

    return <span className="text-info-emphasis"><i className="bi bi-info-circle me-2"></i>Info</span>
}

function Alert({alertRef, alert}) {
    createAlertSetter();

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

class AlertSetter {
    constructor() {
        const {setAlert, alertRef} = useContext(AlertContext);
        this.setAlert = setAlert;
        this.alertRef = alertRef;
    }

    createAlert(level, content) {
        this.setAlert({level, content})
        Toast.getOrCreateInstance(this.alertRef.current).show();
    }
}

let alertSetter; // Use it as a singleton. This allows us to reference it from anywhere without creating a new context reference.

function createAlertSetter() {
    if (alertSetter == null) {
        console.log("Created new alert setter!");
        alertSetter = new AlertSetter();
    }
}

function setAlert(level, contents) {
    if (alertSetter == null) {
        console.error("No alert setter created!");
        return;
    }

    alertSetter.createAlert(level, contents);
}

export {AlertContext, setAlert, Alert};