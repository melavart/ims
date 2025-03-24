function countStock(collection) {
    if (collection.type === 2) {
        return (<i className="bi bi-infinity"></i>);
    }

    // TODO: Update counting of individual items to ignore broken ones
    if (collection.type === 0 || collection.type === 1) {
        return collection.availableQuantity;
    }

    return (<i className="bi bi-exclamation-octagon-fill"></i>);
}

export default countStock;