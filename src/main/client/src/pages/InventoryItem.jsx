import {Link, useParams} from "react-router-dom";
import NoPage from "./NoPage.jsx";
import {inventory} from "../data/dummy_inventory.jsx";
import utils from "../utils/inventory_utils.jsx";
import ModalHelper from "../utils/modal_utils.jsx";
import BorrowModal from "../components/BorrowModal.jsx";
import ReturnModal from "../components/ReturnModal.jsx";
import {Fragment} from "react";

function getIndividualButton(bag, references, item, itemName) {
    if (bag.getCount(item.id) !== 0) {
        return <button className="btn btn-outline-primary" type="button" disabled>Already added to bag</button>;
    }

    if (item.borrowed === "Available") {
        return (<button className="btn btn-outline-primary" type="button"
                        onClick={() => BorrowModal.showBorrowModal(references.borrowModal, itemName, [{
                            details: item,
                            count: 1
                        }])}>
            Add to bag
        </button>);
    }

    if (item.borrowed === "Borrowed") {
        return <button className="btn btn-outline-primary" type="button" disabled>Add to bag</button>;
    }

    if (item.borrowed === "SelfBorrowed") {
        return <button className="btn btn-outline-primary" type="button"
                       onClick={() => ReturnModal.showReturnModal(references.returnModal, itemName, item.id, 1)}>
            Return
        </button>;
    }

    return (<></>);
}

function createIndividualTable(bag, references, items) {
    return (<table className="table table-hover text-start table-transparent table-body">
        <thead>
        <tr>
            <th scope="col">Item ID</th>
            <th scope="col">State</th>
            <th scope="col">Borrowed</th>
            <th scope="col"></th>
        </tr>
        </thead>
        <tbody>
        {items.stock.map(item => {
            return (
                <tr key={item.id}>
                    <th scope="row">{item.id}</th>
                    <td>{utils.getHtmlState(item.state)}</td>
                    <td>{utils.getHtmlBorrowed(item.borrowed)}</td>
                    <td>{getIndividualButton(bag, references, item, items.name)}</td>
                </tr>
            );
        })}
        </tbody>
    </table>);
}

function getGroupedButton(bag, references, item, itemName) {
    if (item.available === 0) {
        return <button className="btn btn-outline-primary" type="button" disabled>Add to bag</button>;
    }

    if (item.available <= bag.getCount(item.id)) {
        return <button className="btn btn-outline-primary" type="button" disabled>Already added to bag</button>;
    }

    return (<button className="btn btn-outline-primary" type="button"
                    onClick={() => BorrowModal.showBorrowModal(references.borrowModal, itemName, [{
                        details: item,
                        count: 1
                    }])}>
        Add to bag
    </button>);
}

function createGroupedTable(bag, references, items) {
    return (<table className="table table-hover text-start table-transparent table-body">
        <thead>
        <tr>
            <th scope="col">Item ID</th>
            <th scope="col">Total</th>
            <th scope="col">Stock</th>
            <th scope="col"></th>
        </tr>
        </thead>
        <tbody>
        {items.stock.map(item => {
            return (
                <tr key={item.id}>
                    <th scope="row">{item.id}</th>
                    <td>{item.total}</td>
                    <td>{item.available}</td>
                    <td>{getGroupedButton(bag, references, item, items.name)}</td>
                </tr>
            );
        })}
        </tbody>
    </table>);
}


function createItemTable(bag, references, items) {
    if (items.stock_type === "Individual") {
        return createIndividualTable(bag, references, items);
    }

    if (items.stock_type === "Grouped") {
        return createGroupedTable(bag, references, items);
    }

    return <></>;
}

function maxBorrowCount(bag, itemGroup) {
    let stock = utils.countStock(itemGroup.stock_type, itemGroup.stock);

    if (typeof (stock) !== "number") {
        return 100; // Default value, limiting the infinite and unknown counts to 100
    }

    for (const item of itemGroup.stock) {
        stock -= bag.getCount(item.id);
    }

    if (stock < 0) {
        return 0;
    }

    return stock;
}

function InventoryItem({bag}) {
    const params = useParams();

    if (params.id == null) {
        return <NoPage/>
    }

    const id = parseInt(params.id);
    if (isNaN(id)) {
        return <NoPage/>
    }

    const itemGroup = inventory.find(x => x.id === id);
    if (itemGroup == null) {
        return <NoPage/>
    }

    let borrowModal = new ModalHelper({items: []});
    let returnModal = new ModalHelper();
    let references = {
        borrowModal: borrowModal,
        returnModal: returnModal
    }

    function borrowMultiple(data) {
        let count = Number(data.get("count"));

        // Type coercion is needed here to always ignore 0 values
        if (count > maxBorrowCount(bag, itemGroup) || count == 0 || count == null) {
            console.log("Cannot borrow more than is available!");
            return;
        }

        let items = [];
        for (const item of itemGroup.stock) {
            if (itemGroup.stock_type === "Individual") {
                if (bag.getCount(item.id) === 0 && item.state !== "Broken") {
                    items.push({details: item, count: 1});
                    count--;
                }
            } else if (itemGroup.stock_type === "Grouped") {
                let remaining = Math.min(item.available - bag.getCount(item.id), count);
                if (remaining !== 0) {
                    items.push({details: item, count: remaining})
                    count -= remaining;
                }
            } else {
                items.push({details: item, count: count})
                count = 0;
            }

            if (count <= 0) {
                break;
            }
        }

        BorrowModal.showBorrowModal(references.borrowModal, itemGroup.name, items)
    }

    return (
        <div className="d-flex flex-column text-center contents">
            <BorrowModal.BorrowModal modal={borrowModal} bag={bag}/>
            <ReturnModal.ReturnModal modal={returnModal}/>
            <div className="d-flex flex-row">
                <Link className="btn btn-outline-primary align-self-center" to="/inventory">
                    <i className="bi bi-arrow-left-circle me-2"></i>
                    Return
                </Link>
                <h1 className="fw-bold mx-auto">{itemGroup.name}</h1>
            </div>
            <div className="d-flex flex-row text-start justify-content-between">
                <p>
                    {itemGroup.variables.map(variable => {
                        return (<Fragment key={variable.name}>
                            {variable.name}: {variable.value}
                            <br/>
                        </Fragment>);
                    })}
                </p>
                <div>
                    <form action={borrowMultiple}>
                        <input type="number" min="0" max={maxBorrowCount(bag, itemGroup)}
                               defaultValue="0" name="count"
                               className="form-control" placeholder="Recipient's username"
                               aria-label="Recipient's username with two button addons"/>
                        <button type="submit" className="btn btn-outline-primary w-100 mt-2">
                            Add to bag
                        </button>
                    </form>
                </div>
            </div>
            {createItemTable(bag, references, itemGroup)}
        </div>
    );
}

export default InventoryItem;