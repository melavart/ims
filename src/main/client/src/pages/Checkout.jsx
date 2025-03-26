import {Link} from "react-router-dom";
import {useContext} from "react";
import {GlobalContext} from "./Layout.jsx";

function checkoutRow(bag, item) {
    return (<tr key={item.collectionId + "|" + item.itemId}>
        <th scope="row">{item.collectionId}</th>
        <th scope="row">{item.type === 0 ? item.itemId : <></>}</th>
        <td>{item.itemName}</td>
        <td>{item.count}</td>
        <td>
            <button type="button" className="btn btn-sm btn-outline-danger text-danger-emphasis"
                    onClick={() => bag.removeItem(item.itemId)}>
                <i className="bi bi-trash"></i>
            </button>
        </td>
    </tr>);
}

function showCheckoutTable(bag) {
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

    return (<div className="d-flex flex-column contents">
        <h1 className="fw-bold text-center">Borrow items</h1>
        <div className="d-flex justify-content-center py-4">
            <div className="col-5 mx-3 mb-3">
                {showCheckoutTable(bag)}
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
                </form>
            </div>
        </div>
    </div>);
}

export default Checkout;