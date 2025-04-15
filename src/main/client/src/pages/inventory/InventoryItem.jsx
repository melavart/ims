import {Link, useParams} from "react-router-dom";
import ErrorPage from "../ErrorPage.jsx";
import BorrowModal from "../../components/modals/BorrowModal.jsx";
import IndividualTable from "../../components/inventory/IndividualItemTable.jsx";
import {GlobalModalContext, ModalContextProvider} from "../../utils/modal.jsx";
import {GlobalContext} from "../Layout.jsx";
import {Fragment, useContext} from "react";
import ApiRequestData from "../../utils/api.jsx";
import GroupedTable from "../../components/inventory/GroupedItemTable.jsx";
import QrModal from "../../components/modals/QrModal.jsx";
import QrButton from "../../components/QrButton.jsx";
import {getFullUrl} from "../../utils/qr.jsx";
import ToolTip from "../../components/ToolTip.jsx";
import ModifyCollectionModal from "../../components/modals/ModifyCollectionModal.jsx";
import CreateIndividualItemModal from "../../components/modals/CreateIndividualItemModal.jsx";
import ShowModal from "../../components/modals/ShowModal.jsx";
import {setAlert} from "../../utils/alert.jsx";

function createItemTable(collection, items, reload) {
    if (collection.type === 0) {
        return <IndividualTable collection={collection} items={items} reload={reload}/>;
    }

    if (collection.type === 1) {
        return <GroupedTable collection={collection} reload={reload}/>;
    }

    return <></>;
}

function maxBorrowCount(bag, collection, stock) {
    if (collection.type === 2) {
        return 100; // Default value, limiting the infinite and unknown counts to 100
    } else if (collection.type === 1) {
        return collection.availableQuantity - bag.getCount(collection.type, collection.id);
    } else if (collection.type === 0) {
        if (stock == null) {
            return 0;
        }

        let count = 0;
        for (const item of stock) {
            if (item.condition !== 2 && item.status === 0 && bag.getCount(collection.type, item.id) === 0) {
                count++;
            }
        }

        return count;
    }

    return 0;
}

function compareStates(a, b) {
    if (a.condition < b.condition) {
        return -1;
    }
    if (a.condition > b.condition) {
        return 1;
    }
    return 0;
}

function BulkBorrowForm({apiData, itemData}) {
    const {bag} = useContext(GlobalContext);
    const modalContextProvider = useContext(GlobalModalContext);

    if (!apiData.hasData()) {
        return <></>
    }

    function borrowMultiple(data) {
        const collection = apiData.response();
        let count = Number(data.get("count"));

        // Type coercion is needed here to always ignore 0 values
        if (count > maxBorrowCount(bag, collection, itemData.response()) || count == 0 || count == null) {
            console.log("Cannot borrow more than is available!");
            return;
        }

        if (collection.type === 0) {
            let items = [];
            for (const item of [...itemData.response()].sort(compareStates)) {
                if (item.status === 0 && item.condition !== 2 && bag.getCount(0, item.id) === 0) {
                    items.push({id: item.id, status: item.condition});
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
                items: items,
                count: -1,
                maxCount: -1,
                opened: new Date(),
                canBorrow: true
            });
        } else if (collection.type === 1) {
            let borrowing = Math.min(collection.availableQuantity - bag.getCount(collection.type, collection.id), count);

            modalContextProvider.getContext("Borrow.Modal").show({
                collection: {
                    id: collection.id,
                    name: collection.name,
                    type: collection.type
                },
                items: [],
                count: borrowing,
                maxCount: collection.availableQuantity - bag.getCount(collection.type, collection.id),
                opened: new Date(),
                canBorrow: true
            });
        } else if (collection.type === 2) {
            modalContextProvider.getContext("Borrow.Modal").show({
                collection: {
                    id: collection.id,
                    name: collection.name,
                    type: collection.type
                },
                items: [],
                count: count,
                maxCount: 100,
                opened: new Date(),
                canBorrow: true
            });
        }
    }

    return (<form action={borrowMultiple}>
        <input type="number" min="0" max={maxBorrowCount(bag, apiData.response(), itemData.response())}
               defaultValue="0" name="count" className="form-control"/>
        <button type="submit" className="btn btn-outline-primary w-100 mt-2">
            Add to bag
        </button>
    </form>);
}

function InventoryItem() {
    const {session} = useContext(GlobalContext);
    const params = useParams();
    const apiData = new ApiRequestData("/api/collections/", "GET", false, false);
    const variableData = new ApiRequestData("/api/collections/", "GET", false, false);
    const itemData = new ApiRequestData("/api/collections/", "GET", false, false);

    const collectionData = apiData.response();

    if (params.id == null) {
        return <ErrorPage status={400} returnUrl="/inventory"/>
    }

    const id = parseInt(params.id);
    if (isNaN(id)) {
        return <ErrorPage status={400} returnUrl="/inventory"/>
    }

    function requestItems() {
        itemData.request(null, id + "/item", true, true).then(response => {
            if (!response.success && response.status >= -1 && !response.shownError) {
                setAlert("error", `Failed to load the item information (${response.status}). 
                Refresh the page to try again.`);
            }
        })
    }

    function makeRequest(force = false) {
        apiData.request(null, id, true, force).then(
            response => {
                if (response.success) {
                    if (response.data.type === 0) {
                        // Request the information of the items
                        requestItems();
                    }
                } else if (response.status >= -1 && !response.shownError) {
                    setAlert("error", `Failed to load the page information (${response.status}). 
                Refresh the page to try again.`);
                }
            }
        );

        variableData.request(null, id + "/variables", true, force).then(
            response => {
                if (!response.success && response.status >= -1 && !response.shownError) {
                    setAlert("error", `Failed to load the variable information (${response.status}). 
                Refresh the page to try again.`);
                }
            }
        );
    }

    makeRequest();

    if (apiData.hasFailed()) {
        return <ErrorPage status={apiData.status()} returnUrl="/inventory"/>;
    }

    if (apiData.hasData() && variableData.hasData()) {
        console.log("Drawing modal");
    } else {
        console.log("Not drawing modal");
    }

    const modalContext = new ModalContextProvider();
    return (
        <GlobalModalContext.Provider value={modalContext}>
            <div className="d-flex flex-column text-center contents">
                <BorrowModal/>
                <QrModal/>
                {
                    apiData.hasData() && variableData.hasData() ?
                        <>
                            <ModifyCollectionModal collection={collectionData} currentVars={variableData.response()}
                                                   refresh={() => {
                                                       makeRequest(true);
                                                   }}/>
                            <CreateIndividualItemModal collection={collectionData} reload={() => {
                                makeRequest(true);
                            }}/>
                        </> :
                        <></>
                }
                <div className="d-flex flex-column-reverse flex-md-row mb-3">
                    <div className="d-flex flex-row">
                        <Link className="btn btn-outline-primary align-self-center" to="/inventory">
                            <i className="bi bi-arrow-left-circle me-2"></i>
                            Return
                        </Link>
                        <div className="align-self-center ms-2">
                            <QrButton value={getFullUrl()} hint="QR code for collection"/>
                        </div>
                        <div className="align-self-center ms-2">
                            {
                                session.isAdmin() && apiData.hasData() ?
                                    <>
                                        <ToolTip title="Modify collection details">
                                            <ShowModal modalId="Collection.Modify.Modal">
                                                <i className="bi bi-pencil"></i>
                                            </ShowModal>
                                        </ToolTip>
                                        {
                                            collectionData.type === 0 ?
                                                <ToolTip title="Add additional items" className="ms-2">
                                                    <ShowModal modalId="Manage.Collection.Create.Modal">
                                                        <i class="bi bi-plus-circle"></i>
                                                    </ShowModal>
                                                </ToolTip> :
                                                <></>
                                        }
                                    </> :
                                    <></>
                            }
                        </div>
                    </div>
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
                <div className="row text-start">
                    <div className="col-12 col-md-6">
                        <p>
                            {
                                apiData.hasData() ?
                                    <b>{collectionData.description}</b> :
                                    <>
                                        <span className="spinner-border text-primary me-2" role="status"></span>
                                        <span role="status">Loading information...</span>
                                    </>
                            }
                            <br/>
                            <br/>
                            {
                                variableData.hasData() ?
                                    variableData.response().map(variable => {
                                        if (variable.typeVar.value == null) {
                                            return <></>;
                                        }

                                        return (<Fragment key={variable.typeVar.id.variableId}>
                                            {variable.name}: {variable.typeVar.value.toString()}
                                            <br/>
                                        </Fragment>);
                                    }) :
                                    <>
                                        <span className="spinner-border text-primary me-2" role="status"></span>
                                        <span role="status">Loading information...</span>
                                    </>
                            }
                        </p>
                    </div>
                    <div className="col-12 col-md-6 d-flex">
                        <div className="ms-md-auto">
                            {
                                apiData.hasData() ?
                                    <p>
                                        Vendor: {collectionData.vendor ? collectionData.vendor : "No vendor given"}<br/>
                                        Room: {collectionData.room ? collectionData.room : "No room given"}<br/>
                                        Position: {collectionData.position ? collectionData.position : "No position given"}
                                    </p> :
                                    <>
                                        <div className="spinner-border text-primary me-2" role="status"></div>
                                        <span role="status">Loading information...</span>
                                    </>
                            }
                            <BulkBorrowForm apiData={apiData} itemData={itemData}/>
                        </div>
                    </div>
                </div>
                {apiData.hasData() ? createItemTable(apiData.response(), itemData.response(), () => makeRequest(true)) : <></>}
            </div>
        </GlobalModalContext.Provider>
    );
}

export default InventoryItem;