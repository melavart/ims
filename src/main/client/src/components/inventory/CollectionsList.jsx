import {useContext} from "react";
import {GlobalContext} from "../../pages/Layout.jsx";
import {Link} from "react-router-dom";
import PropTypes from "prop-types";
import ApiRequestData from "../../utils/api.jsx";
import {ItemDTO} from "../../propTypes/Collection.jsx";
import countStock from "../../utils/inventory.jsx";

function showItem(itemGroup, stock) {
    const targetUrl = "/inventory/" + itemGroup.id;
    return (
        <li className="list-group-item d-flex justify-content-between align-items-start" key={itemGroup.id}>
            <Link className="ms-2 me-auto link-underline link-underline-opacity-0 text-auto-dark" to={targetUrl}>
                <div className="fw-bold">{itemGroup.name}</div>
                Room: {itemGroup.room ? itemGroup.room : "Unknown room"}
            </Link>
            <div className="d-flex justify-content-end flex-column">
                <span className="badge text-bg-primary text-light rounded-pill mb-2">
                   Available: {countStock(itemGroup, stock)}
                </span>
                <Link className="badge text-bg-primary text-light rounded-pill" to={targetUrl}>
                    View
                </Link>
            </div>
        </li>);
}

function CollectionsList({apiData, search, stocks}) {
    const session = useContext(GlobalContext).session;

    if (apiData.isRequesting() && !apiData.hasData()) {
        return (<il>
            <div className="spinner-border text-primary" role="status">
                <span className="visually-hidden">Loading...</span>
            </div>
        </il>);
    }

    if (apiData.hasData()) {
        let data = apiData.response();

        if (search !== "") {
            let filtered = [];
            for (const item of data) {
                if (item.name.toLowerCase().includes(search)) {
                    filtered.push(item);
                }
            }

            data = filtered;
        }

        if (data.length === 0) {
            return (<il className="text-center">
                <h3>No items found</h3>
                <p>
                    {
                        session.isAdmin() ?
                            <>Try checking your search query or <Link to="/manage/create-item">create a new
                                item</Link>.</> :
                            <>Try checking your search query.</>
                    }
                </p>
            </il>);
        }

        return data.map(x => showItem(x, stocks[x.id]));
    }

    return (<il className="text-center">
        <h3>Failed to load</h3>
        <p>
            Failed to load the page information, refresh the page to try again.
        </p>
    </il>);
}

CollectionsList.propTypes = {
    apiData: PropTypes.instanceOf(ApiRequestData).isRequired,
    search: PropTypes.string,
    stocks: PropTypes.arrayOf(PropTypes.shape(ItemDTO)).isRequired
}

export default CollectionsList;