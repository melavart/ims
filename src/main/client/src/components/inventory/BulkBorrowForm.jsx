import {useContext} from "react";
import {GlobalContext} from "../../pages/Layout.jsx";
import {GlobalModalContext} from "../../utils/modal.jsx";
import PropTypes from "prop-types";
import ApiRequestData from "../../utils/api.jsx";

function maxBorrowCount(bag, collection, stock) {
    if (collection.type === 2) {
        return 100; // Default value, limiting the infinite and unknown counts to 100
    } else if (collection.type === 1) {
        return collection.availableQuantity - bag.getCount(collection.type, collection.id);
    } else if (collection.type === 0) {
        if (stock == null) {
            return 0;
        }

        let count = 0;
        for (const item of stock) {
            if (item.condition !== 2 && item.status === 0 && bag.getCount(collection.type, item.id) === 0) {
                count++;
            }
        }

        return count;
    }

    return 0;
}

function compareStates(a, b) {
    if (a.condition < b.condition) {
        return -1;
    }
    if (a.condition > b.condition) {
        return 1;
    }
    return 0;
}

function BulkBorrowForm({apiData, itemData}) {
    const {bag} = useContext(GlobalContext);
    const modalContextProvider = useContext(GlobalModalContext);

    if (!apiData.hasData()) {
        return <></>
    }

    function borrowMultiple(data) {
        const collection = apiData.response();
        let count = Number(data.get("count"));

        // Type coercion is needed here to always ignore 0 values
        if (count > maxBorrowCount(bag, collection, itemData.response()) || count == 0 || count == null) {
            console.log("Cannot borrow more than is available!");
            return;
        }

        if (collection.type === 0) {
            let items = [];
            for (const item of [...itemData.response()].sort(compareStates)) {
                if (item.status === 0 && item.condition !== 2 && bag.getCount(0, item.id) === 0) {
                    items.push({id: item.id, status: item.condition});
                    count--;
                }

                if (count <= 0) {
                    break;
                }
            }

            modalContextProvider.getContext("Borrow.Modal").show({
                collection: {
                    id: collection.id,
                    name: collection.name,
                    type: collection.type
                },
                items: items,
                count: -1,
                maxCount: -1,
                opened: new Date(),
                canBorrow: true
            });
        } else if (collection.type === 1) {
            let borrowing = Math.min(collection.availableQuantity - bag.getCount(collection.type, collection.id), count);

            modalContextProvider.getContext("Borrow.Modal").show({
                collection: {
                    id: collection.id,
                    name: collection.name,
                    type: collection.type
                },
                items: [],
                count: borrowing,
                maxCount: collection.availableQuantity - bag.getCount(collection.type, collection.id),
                opened: new Date(),
                canBorrow: true
            });
        } else if (collection.type === 2) {
            modalContextProvider.getContext("Borrow.Modal").show({
                collection: {
                    id: collection.id,
                    name: collection.name,
                    type: collection.type
                },
                items: [],
                count: count,
                maxCount: 100,
                opened: new Date(),
                canBorrow: true
            });
        }
    }

    return (<form action={borrowMultiple}>
        <input type="number" min="0" max={maxBorrowCount(bag, apiData.response(), itemData.response())}
               defaultValue="0" name="count" className="form-control"/>
        <button type="submit" className="btn btn-outline-primary w-100 mt-2">
            Add to bag
        </button>
    </form>);
}

BulkBorrowForm.propTypes = {
    apiData: PropTypes.instanceOf(ApiRequestData).isRequired,
    itemData: PropTypes.instanceOf(ApiRequestData).isRequired
}

export default BulkBorrowForm