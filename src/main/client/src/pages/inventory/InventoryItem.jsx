import {Link, useParams} from "react-router-dom";
import ErrorPage from "../ErrorPage.jsx";
import BorrowModal from "../../components/modals/BorrowModal.jsx";
import ReturnModal from "../../components/modals/ReturnModal.jsx";
import IndividualTable from "../../components/inventory/IndividualItemTable.jsx";
import countStock from "../../utils/inventory.jsx";
import {GlobalModalContext, ModalContextProvider} from "../../utils/modal.jsx";
import {GlobalContext} from "../Layout.jsx";
import {Fragment, useContext} from "react";
import ApiRequestData from "../../utils/api.jsx";
import {setAlert} from "../../components/Alert.jsx";
import GroupedTable from "../../components/inventory/GroupedItemTable.jsx";

function createItemTable(collection) {
    if (collection.type === 0) {
        return <IndividualTable collection={collection}/>;
    }

    if (collection.type === 1) {
        return <GroupedTable collection={collection}/>;
    }

    return <></>;
}

function maxBorrowCount(bag, collection) {
    let stock = countStock(collection);

    if (typeof (stock) !== "number") {
        return 100; // Default value, limiting the infinite and unknown counts to 100
    }

    for (const item of collection.stock) {
        stock -= bag.getCount(collection.type, item.id);
    }

    if (stock < 0) {
        return 0;
    }

    return stock;
}

function BulkBorrowForm({apiData}) {
    const {bag} = useContext(GlobalContext);
    const modalContextProvider = useContext(GlobalModalContext);

    if (!apiData.hasData()) {
        return <></>
    }

    function borrowMultiple(data) {
        const collection = apiData.response();
        let count = Number(data.get("count"));

        // Type coercion is needed here to always ignore 0 values
        if (count > maxBorrowCount(bag, collection) || count == 0 || count == null) {
            console.log("Cannot borrow more than is available!");
            return;
        }

        if (collection.type === 0) {
            let items = [];
            for (const item of collection.items) {
                if (item.status === 0 && item.condition !== 2) {
                    items.push({id: item.id, state: item.condition});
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
                itemsOrCount: items
            });
        } else if (collection.type === 1) {
            let borrowing = Math.min(collection.availableQuantity - bag.getCount(collection.type, collection.id), count);

            modalContextProvider.getContext("Borrow.Modal").show({
                collection: {
                    id: collection.id,
                    name: collection.name,
                    type: collection.type
                },
                itemsOrCount: borrowing
            });
        } else if (collection.type === 2) {
            modalContextProvider.getContext("Borrow.Modal").show({
                collection: {
                    id: collection.id,
                    name: collection.name,
                    type: collection.type
                },
                itemsOrCount: count
            });
        }
    }

    return (<form action={borrowMultiple}>
        <input type="number" min="0" max={maxBorrowCount(bag, apiData.response())}
               defaultValue="0" name="count" className="form-control"/>
        <button type="submit" className="btn btn-outline-primary w-100 mt-2">
            Add to bag
        </button>
    </form>);
}

function InventoryItem() {
    const params = useParams();
    const apiData = new ApiRequestData("/api/collections/", "GET", false, false);

    if (params.id == null) {
        return <ErrorPage status={400} returnUrl="/inventory"/>
    }

    const id = parseInt(params.id);
    if (isNaN(id)) {
        return <ErrorPage status={400} returnUrl="/inventory"/>
    }

    function makeRequest(force = false) {
        apiData.request(null, id, true, force).then(
            response => {
                if (!response.success && response.status >= -1) {
                    setAlert("error", `Failed to load the page information (${response.status}). 
                Refresh the page to try again.`);
                }
            }
        );
    }

    makeRequest();

    if (apiData.hasFailed()) {
        return <ErrorPage status={apiData.status()} returnUrl="/inventory"/>;
    }

    return (
        <GlobalModalContext.Provider value={new ModalContextProvider()}>
            <div className="d-flex flex-column text-center contents">
                <BorrowModal/>
                <div className="d-flex flex-row">
                    <Link className="btn btn-outline-primary align-self-center" to="/inventory">
                        <i className="bi bi-arrow-left-circle me-2"></i>
                        Return
                    </Link>
                    <h1 className="fw-bold mx-auto">
                        {
                            apiData.hasData() ?
                                apiData.response().name :
                                <>
                                    <div className="spinner-border text-primary me-2" role="status"></div>
                                    <span role="status">Loading information...</span>
                                </>
                        }
                    </h1>
                </div>
                <div className="d-flex flex-row text-start justify-content-between">
                    <p>
                        {
                            apiData.hasData() ?
                                apiData.response().variables.map(variable => {
                                    return (<Fragment key={variable.name}>
                                        {variable.name}: {variable.value}
                                        <br/>
                                    </Fragment>);
                                }) :
                                <></>
                        }
                    </p>
                    <div>
                        <BulkBorrowForm apiData={apiData}/>
                    </div>
                </div>
                {apiData.hasData() ? createItemTable(apiData.response()) : <></>}
            </div>
        </GlobalModalContext.Provider>
    );
}

export default InventoryItem;