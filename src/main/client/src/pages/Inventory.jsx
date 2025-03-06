import {inventory} from "../data/dummy_inventory.jsx";
import {Link} from "react-router-dom";

function countStock(type, stock) {
    if (type === "Infinite") {
        return (<i className="bi bi-infinity"></i>);
    }

    if (type === "Grouped") {
        let count = 0;
        for (const item of stock) {
            count += item.available;
        }

        return count;
    }

    if (type === "Individual") {
        let count = 0;
        for (const item of stock) {
            if (item.borrowed === "Available" && item.state !== "Broken") {
                count += 1;
            }
        }

        return count;
    }

    return (<i className="bi bi-exclamation-octagon-fill"></i>);
}

function showItem(element) {
    const targetUrl = "/inventory/" + element.id;
    return (
        <tr key={element.id}>
            <th scope="row">{element.name}</th>
            <td>{element.location}</td>
            <td>{countStock(element.stock_type, element.stock)}</td>
            <td>
                <Link className="btn btn-outline-primary" to={targetUrl}>
                    View
                </Link>
            </td>
        </tr>
    )
}

function Inventory() {
    return (
        <div>
            <div className="contents">
                <form>
                    <div className="input-group mb-3">
                        <input type="text" className="form-control" placeholder="Search" id="searchInput"/>
                        <button className="btn btn-outline-primary px-4" type="button">
                            <i className="bi bi-search me-2"></i>
                            Search
                        </button>
                        <button className="btn btn-outline-primary px-4" type="button">
                            <i className="bi bi-funnel-fill me-2"></i>
                            Filter
                        </button>
                    </div>
                </form>
                <table className="table table-hover">
                    <thead>
                    <tr>
                        <th scope="col">Item name</th>
                        <th scope="col">Location</th>
                        <th scope="col">Stock</th>
                        <th scope="col"></th>
                    </tr>
                    </thead>
                    <tbody>
                    {inventory.map(showItem)}
                    </tbody>
                </table>
            </div>
        </div>
    );
}

export default Inventory;