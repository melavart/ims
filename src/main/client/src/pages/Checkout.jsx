import {Link} from "react-router-dom";
import {useContext, useState} from "react";
import {GlobalContext} from "./Layout.jsx";
import getApiUrl from "../utils/dev.jsx";
import ToolTip from "../components/ToolTip.jsx";

function showCheckoutTable(bag, itemData) {
    function checkoutRowIndividual(bag, item) {
        let error = <></>;

        if (itemData.items[item.collectionId] == null) {
            error = <div className="spinner-border text-primary ms-2" role="status">
                <span className="visually-hidden">Loading...</span>
            </div>;
        } else {
            let itemIndex = itemData.items[item.collectionId].findIndex(x => x.id === item.itemId);

            if (itemIndex === -1) {
                error = <ToolTip title="Failed to load item state. You may not be able to borrow it.">
                    <i className="bi bi-exclamation-circle text-danger-emphasis ms-2"></i>
                </ToolTip>;
            } else {
                let individualItem = itemData.items[item.collectionId][itemIndex];

                if (individualItem.status !== 0) {
                    error = <ToolTip title="The item is already borrowed. You will NOT be able to borrow it!">
                        <i className="bi bi-exclamation-circle text-danger-emphasis ms-2"></i>
                    </ToolTip>;
                } else if (individualItem.condition === 2) {
                    error = <ToolTip title="This item is broken. You will still be able to borrow it.">
                        <i className="bi bi-exclamation-circle text-danger-emphasis ms-2"></i>
                    </ToolTip>;
                }
            }
        }

        return (<tr key={item.collectionId + "|" + item.itemId}>
            <th scope="row">{item.collectionId}</th>
            <th scope="row">{item.type === 0 ? item.itemId : <></>}</th>
            <td>{item.itemName}</td>
            <td>{item.count}{error}</td>
            <td>
                <button type="button" className="btn btn-sm btn-outline-danger text-danger-emphasis"
                        onClick={() => bag.removeItem(item.type, item.itemId)}>
                    <i className="bi bi-trash"></i>
                </button>
            </td>
        </tr>);
    }

    function checkoutRowBulk(bag, item) {
        let error = <></>;

        if (itemData.collections[item.collectionId] == null) {
            error = <div className="spinner-border text-primary ms-2" role="status">
                <span className="visually-hidden">Loading...</span>
            </div>;
        } else {
            let available = itemData.collections[item.collectionId];
            if (available < item.count) {
                error = <ToolTip title={`There are only ${available} available. Modify the count to borrow this item.`} className="my-auto">
                    <i className="bi bi-exclamation-circle text-danger-emphasis ms-2 my-auto"></i>
                </ToolTip>;
            }
        }

        return (<tr key={item.collectionId + "|" + item.itemId}>
            <th scope="row">{item.collectionId}</th>
            <th scope="row">{item.type === 0 ? item.itemId : <></>}</th>
            <td>{item.itemName}</td>
            <td className="d-flex">
                {
                    itemData.collections[item.collectionId] == null ?
                        <input className="form-control" type="number" value={item.count} disabled/> :
                        <input className="form-control" type="number" value={item.count} min={1}
                               max={itemData.collections[item.collectionId]}
                               onChange={x => bag.setItems(item.type, item.collectionId, x.target.value)}/>

                }
                {error}
            </td>
            <td>
                <button type="button" className="btn btn-sm btn-outline-danger text-danger-emphasis"
                        onClick={() => bag.removeItem(item.type, item.itemId)}>
                    <i className="bi bi-trash"></i>
                </button>
            </td>
        </tr>);
    }

    function checkoutRowInfinite(bag, item) {
        return (<tr key={item.collectionId + "|" + item.itemId}>
            <th scope="row">{item.collectionId}</th>
            <th scope="row">{item.type === 0 ? item.itemId : <></>}</th>
            <td>{item.itemName}</td>
            <td>
                <input className="form-control" type="number" value={item.count} min={1} max={100}
                       onChange={x => bag.setItems(item.type, item.collectionId, x.target.value)}/>
            </td>
            <td>
                <button type="button" className="btn btn-sm btn-outline-danger text-danger-emphasis"
                        onClick={() => bag.removeItem(item.type, item.itemId)}>
                    <i className="bi bi-trash"></i>
                </button>
            </td>
        </tr>);
    }

    function checkoutRow(bag, item) {
        if (item.type === 0) {
            return checkoutRowIndividual(bag, item);
        }

        if (item.type === 1) {
            return checkoutRowBulk(bag, item);
        }

        if (item.type === 2) {
            return checkoutRowInfinite(bag, item);
        }

        return <></>;
    }

    if (bag.bagCount() === 0) {
        return (<>
            <h3>Your bag is currently empty</h3>
            <p>
                Add items from the <Link to="/inventory">inventory page</Link> or <Link to="/scan">scan an item</Link>.
            </p>
        </>);
    }

    return (<table className="table table-hover text-start table-transparent table-body">
        <thead>
        <tr>
            <th scope="col">Collection ID</th>
            <th scope="col">Item ID</th>
            <th scope="col">Name</th>
            <th scope="col">Count</th>
            <th></th>
        </tr>
        </thead>
        <tbody>
        {bag.list().map(item => checkoutRow(bag, item))}
        </tbody>
    </table>);
}

function Checkout() {
    const {bag} = useContext(GlobalContext);
    const [itemData, setItemData] = new useState({update: 0, collections: {}, items: {}, requested: false})

    function loadItemInfo(collectionId) {
        fetch(getApiUrl(`/api/collections/${collectionId}/item`)).then(response => {
            if (response.ok) {
                response.json().then(data => {
                    itemData.items[collectionId] = data;

                    setItemData({
                        update: itemData.update + 1,
                        collections: itemData.collections,
                        items: itemData.items,
                        requested: true
                    });
                });
            }
        });
    }

    function loadCollectionInfo(collectionId) {
        fetch(getApiUrl(`/api/collections/${collectionId}`)).then(response => {
            if (response.ok) {
                response.json().then(data => {
                    itemData.collections[collectionId] = data.availableQuantity;

                    setItemData({
                        update: itemData.update + 1,
                        collections: itemData.collections,
                        items: itemData.items,
                        requested: true
                    });
                });
            }
        });
    }

    if (!itemData.requested) {
        console.log("Starting requests!")
        let requestedCollections = []

        for (const item of bag.list()) {
            if (item.type === 0) {
                if (item.collectionId in requestedCollections) {
                    continue;
                }

                loadItemInfo(item.collectionId);
                requestedCollections.push(item.collectionId);
            } else if (item.type === 1) {
                loadCollectionInfo(item.collectionId);
            }
        }

        setItemData({
            update: 0,
            collections: itemData.collections,
            items: itemData.items,
            requested: true
        });
    }

    return (<div className="d-flex flex-column contents">
        <h1 className="fw-bold text-center">Borrow items</h1>
        <div className="d-flex justify-content-center py-4">
            <div className="col-5 mx-3 mb-3">
                {showCheckoutTable(bag, itemData)}
            </div>
            <div className="vr"></div>
            <div className="col-3 mx-3 mb-3">
                <form>
                    <h2 className="mb-5">Borrow {bag.bagCount()} item(s)</h2>
                    <div className="form-floating mb-3">
                        <input className="form-control" aria-required="true" type="date"/>
                        <label className="form-label">Borrow until</label>
                    </div>
                    <button type="button" className="btn btn-primary w-100" onClick={() => bag.updateBag([])}>
                        Borrow all items
                    </button>
                    <button type="button" className="btn btn-outline-primary w-100 mt-2" onClick={() => setItemData({
                        update: 0,
                        collections: [],
                        items: [],
                        requested: false
                    })}>
                        Refresh item info
                    </button>
                </form>
            </div>
        </div>
    </div>);
}

export default Checkout;