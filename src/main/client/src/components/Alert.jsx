import {useContext} from "react";
import {GlobalContext} from "../pages/Layout.jsx";

function AlertLevel({level}) {
    if (level === "error") {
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

function Alert({level, contents}) {
    if (level === "none" || contents == null) {
        return <></>;
    }

    return (<div className="toast" role="alert" aria-live="assertive" aria-atomic="true">
        <div className="toast-header">
            <AlertLevel level={level}/>
            <button type="button" className="btn-close" data-bs-dismiss="toast" aria-label="Close"></button>
        </div>
        <div className="toast-body">
            {contents}
        </div>
    </div>);
}

function Alerts() {
    const {alerts} = useContext(GlobalContext);

    return (<>
    </>);
}

export default Alerts;