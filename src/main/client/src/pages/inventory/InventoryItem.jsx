import {Link, useNavigate, useParams} from "react-router-dom";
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
import BulkBorrowForm from "../../components/inventory/BulkBorrowForm.jsx";
import ViewHistoryModal from "../../components/modals/ViewHistoryModal.jsx";
import ConfirmationModal from "../../components/modals/ConfirmationModal.jsx";

function createItemTable(collection, items, reload) {
    if (collection.type === 0) {
        return <IndividualTable collection={collection} items={items} reload={reload}/>;
    }

    if (collection.type === 1) {
        return <GroupedTable collection={collection} reload={reload}/>;
    }

    return <></>;
}

function InventoryItem() {
    const {session} = useContext(GlobalContext);
    const params = useParams();
    const navigate = useNavigate();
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

    const deleteCollectionData = new ApiRequestData(`/api/collections/${id}`, "DELETE", true);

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

    function finishedDeleting(success) {
        if (success) {
            setAlert("success", "Deleted the item collection.");
            navigate("/inventory");
        }
    }

    const modalContext = new ModalContextProvider();
    return (
        <GlobalModalContext.Provider value={modalContext}>
            <div className="d-flex flex-column text-center contents">
                <ViewHistoryModal/>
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
                            <QrButton value={getFullUrl()} hint="QR code for collection"
                                      id="InventoryItem-CollectionQrCode"/>
                        </div>
                        <div className="align-self-center ms-2">
                            {
                                session.isAdmin() && apiData.hasData() ?
                                    <>
                                        <ToolTip title="Modify collection details"
                                                 id="InventoryItem-ModifyCollectionDetails">
                                            <ShowModal modalId="Collection.Modify.Modal">
                                                <i className="bi bi-pencil"></i>
                                            </ShowModal>
                                        </ToolTip>
                                        {
                                            collectionData.type === 0 ?
                                                <ToolTip title="Add additional items" className="ms-2"
                                                         id="InventoryItem-AddAdditionalItems">
                                                    <ShowModal modalId="Manage.Collection.Create.Modal">
                                                        <i className="bi bi-plus-circle"></i>
                                                    </ShowModal>
                                                </ToolTip> :
                                                <ToolTip title="View borrow history" className="ms-2"
                                                         id="InventoryItem-ViewBorrowHistory">
                                                    <ShowModal modalId="Collection.History.Modal" data={{
                                                        isIndividual: false,
                                                        collectionId: collectionData.id,
                                                        collectionName: collectionData.name
                                                    }}>
                                                        <i className="bi bi-clock-history"></i>
                                                    </ShowModal>
                                                </ToolTip>
                                        }
                                        <ToolTip title="Delete item"
                                                 id="InventoryItem-DeleteItem">
                                            <ConfirmationModal buttonText={<i className="bi bi-trash-fill"></i>}
                                                               apiHelper={deleteCollectionData}
                                                               onCompleted={finishedDeleting}
                                                               buttonClasses="btn btn-outline-danger ms-2">
                                                Are you sure you want to delete this item? Deleting this item
                                                will <b>permanently</b> remove it's borrow history, including the
                                                history of all attached items!
                                            </ConfirmationModal>
                                        </ToolTip>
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
                                        Position: {collectionData.position ? collectionData.position : "No position given"}<br/>
                                        Project: {
                                        collectionData.project ?
                                            session.isEmployee() ?
                                                <Link to={"/manage/projects/" + collectionData.project.id}>
                                                    {collectionData.project.name}
                                                </Link> :
                                                collectionData.project.name :
                                            "No project"
                                    }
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