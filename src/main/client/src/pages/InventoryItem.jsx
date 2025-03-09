import {Link, useParams} from "react-router-dom";
import NoPage from "./NoPage.jsx";
import {inventory} from "../data/dummy_inventory.jsx";
import utils from "../utils/inventory_utils.jsx";
import ModalHelper from "../utils/modal_utils.jsx";
import BorrowModal from "../components/BorrowModal.jsx";
import ReturnModal from "../components/ReturnModal.jsx";
import {Fragment} from "react";

function getButton(references, stock, itemName) {
    if (stock.borrowed === "Available") {
        return (<button className="btn btn-outline-primary" type="button"
                        onClick={() => BorrowModal.showBorrowModal(references.borrowModal, stock, itemName, 1)}>
            Add to bag
        </button>);
    }

    if (stock.borrowed === "Borrowed") {
        return <button className="btn btn-outline-primary" type="button" disabled>Add to bag</button>;
    }

    if (stock.borrowed === "SelfBorrowed") {
        return <button className="btn btn-outline-primary" type="button"
                       onClick={() => ReturnModal.showReturnModal(references.returnModal, itemName, stock.id, 1)}>
            Return
        </button>;
    }

    return (<></>);
}

function createIndividualTable(references, item) {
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
        {item.stock.map(stock => {
            return (
                <tr key={stock.id}>
                    <th scope="row">{stock.id}</th>
                    <td>{utils.getHtmlState(stock.state)}</td>
                    <td>{utils.getHtmlBorrowed(stock.borrowed)}</td>
                    <td>{getButton(references, stock, item.name)}</td>
                </tr>
            );
        })}
        </tbody>
    </table>);
}

function createGroupedTable(references, item) {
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
        {item.stock.map(stock => {
            return (
                <tr key={stock.id}>
                    <th scope="row">{stock.id}</th>
                    <td>{stock.total}</td>
                    <td>{stock.available}</td>
                    <td>{getButton(references, stock, item.name)}</td>
                </tr>
            );
        })}
        </tbody>
    </table>);
}


function createItemTable(references, item) {
    if (item.stock_type === "Individual") {
        return createIndividualTable(references, item);
    }

    if (item.stock_type === "Grouped") {
        return createGroupedTable(references, item);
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

    const item = inventory.find(x => x.id === id);
    if (item == null) {
        return <NoPage/>
    }

    let borrowModal = new ModalHelper();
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
                <h1 className="fw-bold mx-auto">{item.name}</h1>
            </div>
            <div className="d-flex flex-row text-start justify-content-between">
                <p>
                    {item.variables.map(variable => {
                        return (<Fragment key={variable.name}>
                            {variable.name}: {variable.value}
                            <br/>
                        </Fragment>);
                    })}
                </p>
                <div>
                    <input type="number" min="0" max={utils.countStock(item.stock_type, item.stock)} defaultValue="0"
                           className="form-control" placeholder="Recipient's username"
                           aria-label="Recipient's username with two button addons"/>
                    <button className="btn btn-outline-primary w-100 mt-2">
                        Add to bag
                    </button>
                </div>
            </div>
            {createItemTable(references, item)}
        </div>
    );
}

export default InventoryItem;