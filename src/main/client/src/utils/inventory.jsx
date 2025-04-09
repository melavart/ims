/**
 * Count the amount of stock for the given collection.
 * This is meant for displaying information to the user, so it can return React elements.
 *
 * @param collection The collection to get the count for
 * @param stock Optionally, a list of items associated with this collection
 * @returns {number|JSX.Element|*} Visual representation of the count
 */
function countStock(collection, stock) {
    if (collection.type === 2) {
        return (<i className="bi bi-infinity"></i>);
    }

    // TODO: Update counting of individual items to ignore broken ones
    if (collection.type === 1) {
        return collection.availableQuantity;
    }

    if (collection.type === 0) {
        if (stock == null) {
            return <div className="spinner-border-sm text-primary" role="status">
                <span className="visually-hidden">Loading...</span>
            </div>;
        } else {
            let count = 0;
            for (const item of stock) {
                if (item.condition !== 2 && item.status === 0) {
                    count++;
                }
            }

            return count;
        }
    }

    return (<i className="bi bi-exclamation-octagon-fill"></i>);
}

export default countStock;