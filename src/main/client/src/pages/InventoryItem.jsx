import {Link, useParams} from "react-router-dom";
import NoPage from "./NoPage.jsx";
import {inventory} from "../data/dummy_inventory.jsx";
import utils from "../utils/inventory_utils.jsx";
import ModalHelper from "../utils/modal_utils.jsx";
import BorrowModal from "../components/BorrowModal.jsx";
import ReturnModal from "../components/ReturnModal.jsx";
import {Fragment} from "react";

function getButton(references, item, itemName) {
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

function createIndividualTable(references, items) {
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
        {items.stock.map(stock => {
            return (
                <tr key={stock.id}>
                    <th scope="row">{stock.id}</th>
                    <td>{utils.getHtmlState(stock.state)}</td>
                    <td>{utils.getHtmlBorrowed(stock.borrowed)}</td>
                    <td>{getButton(references, stock, items.name)}</td>
                </tr>
            );
        })}
        </tbody>
    </table>);
}

function createGroupedTable(references, items) {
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
        {items.stock.map(stock => {
            return (
                <tr key={stock.id}>
                    <th scope="row">{stock.id}</th>
                    <td>{stock.total}</td>
                    <td>{stock.available}</td>
                    <td>{getButton(references, stock, items.name)}</td>
                </tr>
            );
        })}
        </tbody>
    </table>);
}


function createItemTable(references, items) {
    if (items.stock_type === "Individual") {
        return createIndividualTable(references, items);
    }

    if (items.stock_type === "Grouped") {
        return createGroupedTable(references, items);
    }

    return <></>;
}

function InventoryItem(bag) {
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
                    <input type="number" min="0" max={utils.countStock(itemGroup.stock_type, itemGroup.stock)}
                           defaultValue="0"
                           className="form-control" placeholder="Recipient's username"
                           aria-label="Recipient's username with two button addons"/>
                    <button className="btn btn-outline-primary w-100 mt-2">
                        Add to bag
                    </button>
                </div>
            </div>
            {createItemTable(references, itemGroup)}
        </div>
    );
}

export default InventoryItem;