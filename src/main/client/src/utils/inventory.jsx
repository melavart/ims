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

export default countStock;