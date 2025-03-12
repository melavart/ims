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

function getHtmlState(state) {
    if (state === "Perfect") {
        return <span className="text-success">
            <i className="bi bi-check-circle-fill me-2"></i>
            Perfect
        </span>;
    }

    if (state === "Damaged") {
        return <span className="text-warning">
            <i className="bi bi-wrench-adjustable-circle-fill me-2"></i>
            Damaged
        </span>;
    }

    if (state === "Broken") {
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
    if (borrowed === "Available") {
        return <span className="text-success">
            <i className="bi bi-check-circle-fill me-2"></i>
            Available
        </span>;
    }

    if (borrowed === "Borrowed") {
        return <span className="text-warning">
            <i className="bi bi-slash-circle-fill me-2"></i>
            Borrowed
        </span>;
    }

    if (borrowed === "SelfBorrowed") {
        return <span className="text-info">
            <i className="bi bi-check-circle-fill me-2"></i>
            Borrowed by you
        </span>;
    }

    return <span className="text-danger-emphasis">
            <i className="bi bi-slash-circle-fill me-2"></i>
            Unknown
        </span>;
}

export {getVariableTypeText, getHtmlState, getHtmlBorrowed}