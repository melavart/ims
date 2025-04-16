function getVariableTypeText(variableType) {
    if (variableType === "0" || variableType === 0) {
        return "Boolean (true/false)";
    } else if (variableType === "1" || variableType === 1) {
        return "Integer (e.g. 0, 1, 2)";
    } else if (variableType === "2" || variableType === 2) {
        return "Decimal number (e.g. 0.69, 4.20)";
    } else if (variableType === "3" || variableType === 3) {
        return "Text";
    } else {
        return "Unknown!"
    }
}

function getHtmlDamage(state) {
    if (state === 0) {
        return <span className="text-warning">
            <i className="bi bi-wrench-adjustable-circle-fill me-2"></i>
            Minor
        </span>;
    }

    if (state === 1) {
        return <span className="text-warning">
            <i className="bi bi-wrench-adjustable-circle-fill me-2"></i>
            Moderate
        </span>;
    }

    if (state === 2) {
        return <span className="text-danger">
            <i className="bi bi-x-circle-fill me-2"></i>
            Severe
        </span>;
    }

    if (state === 3) {
        return <span className="text-danger">
            <i className="bi bi-x-circle-fill me-2"></i>
            Irreparable
        </span>;
    }

    return <span className="text-danger-emphasis">
            <i className="bi bi-slash-circle-fill me-2"></i>
            Unknown
        </span>;
}

function getHtmlState(state) {
    if (state === 0) {
        return <span className="text-success">
            <i className="bi bi-check-circle-fill me-2"></i>
            Good
        </span>;
    }

    if (state === 1) {
        return <span className="text-warning">
            <i className="bi bi-wrench-adjustable-circle-fill me-2"></i>
            Damaged
        </span>;
    }

    if (state === 2) {
        return <span className="text-danger">
            <i className="bi bi-x-circle-fill me-2"></i>
            Broken
        </span>;
    }

    return <span className="text-danger-emphasis">
            <i className="bi bi-slash-circle-fill me-2"></i>
            Unknown
        </span>;
}

function getHtmlBorrowed(borrowed) {
    if (borrowed === 0) {
        return <span className="text-success">
            <i className="bi bi-check-circle-fill me-2"></i>
            Available
        </span>;
    }

    if (borrowed === 1) {
        return <span className="text-warning">
            <i className="bi bi-slash-circle-fill me-2"></i>
            Borrowed
        </span>;
    }

    if (borrowed === 2) {
        return <span className="text-warning">
            <i className="bi bi-check-circle-fill me-2"></i>
            Unavailable
        </span>;
    }

    return <span className="text-danger-emphasis">
            <i className="bi bi-slash-circle-fill me-2"></i>
            Unknown
        </span>;
}

export {getVariableTypeText, getHtmlState, getHtmlBorrowed, getHtmlDamage}