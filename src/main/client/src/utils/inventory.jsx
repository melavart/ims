function countStock(itemGroup) {
    if (itemGroup.type === 2) {
        return (<i className="bi bi-infinity"></i>);
    }

    if (itemGroup.type === 1) {
        return itemGroup.availableQuantity;
    }

    if (itemGroup.type === 0) {
        let count = 0;
        for (const item of itemGroup.items) {
            if (item.status === 0 && item.condition !== 2) {
                count += 1;
            }
        }

        return count;
    }

    return (<i className="bi bi-exclamation-octagon-fill"></i>);
}

export default countStock;