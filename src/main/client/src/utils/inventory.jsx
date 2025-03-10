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

function countStock(type, stock) {
    if (type === "Infinite") {
        return (<i className="bi bi-infinity"></i>);
    }

    if (type === "Grouped") {
        let count = 0;
        for (const item of stock) {
            count += item.available;
        }

        return count;
    }

    if (type === "Individual") {
        let count = 0;
        for (const item of stock) {
            if (item.borrowed === "Available" && item.state !== "Broken") {
                count += 1;
            }
        }

        return count;
    }

    return (<i className="bi bi-exclamation-octagon-fill"></i>);
}

export default {countStock, getHtmlState, getHtmlBorrowed};