import {useParams} from "react-router-dom";
import NoPage from "./NoPage.jsx";
import {inventory} from "../data/dummy_inventory.jsx";
import utils from "../utils/inventory_utils.jsx";

function getButton(borrowed) {
    if (borrowed === "Available") {
        return <button className="btn btn-outline-primary" type="button">Add to bag</button>;
    }

    if (borrowed === "Borrowed") {
        return <button className="btn btn-outline-primary" type="button" disabled>Add to bag</button>;
    }

    if (borrowed === "SelfBorrowed") {
        return <button className="btn btn-outline-primary" type="button">Return</button>;
    }

    return (<></>);
}

function createIndividualTable(item) {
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
                <tr>
                    <th scope="row">{stock.id}</th>
                    <td>{utils.getHtmlState(stock.state)}</td>
                    <td>{utils.getHtmlBorrowed(stock.borrowed)}</td>
                    <td>{getButton(stock.borrowed)}</td>
                </tr>
            );
        })}
        </tbody>
    </table>);
}

function createGroupedTable(item) {

}

function createItemTable(item) {
    if (item.stock_type === "Individual") {
        return createIndividualTable(item);
    }

    return createGroupedTable(item);
}

function InventoryItem() {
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

    return (
        <div className="d-flex flex-column text-center contents">
            <h1 className="fw-bold">{item.name}</h1>
            <div className="d-flex flex-row text-start justify-content-between">
                <p>
                    {item.variables.map(variable => {
                        return (<>
                            {variable.name}: {variable.value}
                            <br/>
                        </>);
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
            {createItemTable(item)}
        </div>
    );
}

export default InventoryItem;