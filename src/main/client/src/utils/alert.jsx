import {Toast} from "bootstrap";
import {createContext} from "react";

const AlertContext = createContext(null);

class AlertSetter {
    constructor({setAlert, alertRef}) {
        this.setAlert = setAlert;
        this.alertRef = alertRef;
    }

    createAlert(level, content) {
        this.setAlert({level, content})
        Toast.getOrCreateInstance(this.alertRef.current).show();
    }
}

let alertSetter; // Use it as a singleton. This allows us to reference it from anywhere without creating a new context reference.

function createAlertSetter(alertContext) {
    if (alertSetter == null) {
        console.log("Created new alert setter!");
        alertSetter = new AlertSetter(alertContext);
    }
}

function setAlert(level, contents) {
    if (alertSetter == null) {
        console.error("No alert setter created!");
        return;
    }

    if (contents == null) {
        console.error("Contents of an alert cannot be empty");
        return;
    }

    alertSetter.createAlert(level, contents);
}

export {AlertContext, setAlert, createAlertSetter};