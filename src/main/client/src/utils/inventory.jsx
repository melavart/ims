function countStock(collection) {
    if (collection.type === 2) {
        return (<i className="bi bi-infinity"></i>);
    }

    if (collection.type === 1) {
        return collection.availableQuantity;
    }

    if (collection.type === 0) {
        let count = 0;
        for (const item of collection.items) {
            if (item.status === 0 && item.condition !== 2) {
                count += 1;
            }
        }

        return count;
    }

    return (<i className="bi bi-exclamation-octagon-fill"></i>);
}

export default countStock;