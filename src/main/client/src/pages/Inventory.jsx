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
                <div className="offcanvas offcanvas-end" tabIndex="-1" id="filterCanvas"
                     aria-labelledby="filterCanvasLabel">
                    <div className="offcanvas-header">
                        <h5 className="offcanvas-title" id="filterCanvasLabel">
                            <i className="bi bi-funnel me-2"></i>Filter
                        </h5>
                        <button type="button" className="btn-close" data-bs-dismiss="offcanvas"
                                aria-label="Close"></button>
                    </div>
                    <div className="offcanvas-body d-flex flex-column">
                        <div className="mb-3">
                            <label htmlFor="category-select" className="form-label">Category</label>
                            <select className="form-select" id="category-select">
                                <option selected>No category selected</option>
                                <option value="1">Batteries</option>
                            </select>
                        </div>
                        <div className="mb-3">
                            <label htmlFor="category-select" className="form-label">Voltage (V)</label>
                            <div className="form-check form-switch">
                                <input className="form-check-input" type="checkbox" role="switch" id="Voltage (V) | 5"/>
                                <label className="form-check-label" htmlFor="Voltage (V) | 5">
                                    5
                                </label>
                            </div>
                            <div className="form-check form-switch">
                                <input className="form-check-input" type="checkbox" role="switch" id="Voltage (V) | 6"/>
                                <label className="form-check-label" htmlFor="Voltage (V) | 6">
                                    6
                                </label>
                            </div>
                            <div className="form-check form-switch">
                                <input className="form-check-input" type="checkbox" role="switch"
                                       id="Voltage (V) | 12"/>
                                <label className="form-check-label" htmlFor="Voltage (V) | 12">
                                    12
                                </label>
                            </div>
                        </div>
                        <button className="btn btn-primary w-75 mt-auto mx-auto" type="button"
                                data-bs-dismiss="offcanvas">
                            Apply filters
                        </button>
                    </div>
                </div>
                <form>
                    <div className="input-group mb-3">
                        <input type="text" className="form-control" placeholder="Search" id="searchInput"/>
                        <button className="btn btn-outline-primary px-4" type="button">
                            <i className="bi bi-search me-2"></i>
                            Search
                        </button>
                        <button className="btn btn-outline-primary px-4" type="button"
                                data-bs-toggle="offcanvas" data-bs-target="#filterCanvas"
                                aria-controls="filterCanvas">
                            <i className="bi bi-funnel me-2"></i>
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