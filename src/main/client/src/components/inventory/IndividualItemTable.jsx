import {getHtmlBorrowed, getHtmlState} from "../../utils/enums.jsx";
import {useContext, useState} from "react";
import {GlobalContext} from "../../pages/Layout.jsx";
import {GlobalModalContext} from "../../utils/modal.jsx";
import ManageIndividualModal from "../modals/ManageIndividualModal.jsx";
import ConfirmationModal from "../modals/ConfirmationModal.jsx";
import ApiRequestData from "../../utils/api.jsx";
import {useSearchParams} from "react-router-dom";
import QrButton from "../QrButton.jsx";
import {getFullUrl} from "../../utils/qr.jsx";
import {setAlert} from "../../utils/alert.jsx";
import {CollectionDTO, ItemDTO} from "../../propTypes/Collection.jsx";
import PropTypes from "prop-types";
import ShowModal from "../modals/ShowModal.jsx";
import ToolTip from "../ToolTip.jsx";

function IndividualTable({collection, items, reload}) {
    const modalContextProvider = useContext(GlobalModalContext);
    const {bag, session} = useContext(GlobalContext);
    const [searchParams] = useSearchParams();
    const [opened, setOpened] = useState(false);

    const deleteItemRequest = new ApiRequestData("/api/collections/item/", "DELETE", true);

    // Try to show the borrow modal for a specific item if the query parameter is set
    function tryShowItem() {
        if (opened || items == null) {
            return;
        }

        setOpened(true);

        const param = searchParams.get("itemId");
        if (param == null || param === "") {
            return;
        }

        const number = Number.parseInt(param);
        if (Number.isNaN(number)) {
            setAlert("danger", "Failed to open item by scanning. The itemId is not a number.");
            return;
        }

        const item = items.find(x => x.id === number);

        if (item == null) {
            setAlert("danger", "Failed to open item by scanning. The itemId is not found on this collection.");
            return;
        }

        let available = true;
        let reason = null;
        if (item.status !== 0) {
            setAlert("danger", "The scanned item is not available. If you think this is a mistake, contact your system administrator.");
            available = false;
            reason = "Item is unavailable";
        }

        if (bag.getCount(0, item.id)) {
            available = false;
            reason = "Already in bag";
        }

        // Delay this so it is executed after rendering
        setTimeout(() => {
            modalContextProvider.getContext("Borrow.Modal").show({
                collection: {
                    id: collection.id,
                    name: collection.name,
                    type: collection.type
                },
                items: [{id: item.id, status: item.condition}],
                count: -1,
                maxCount: -1,
                opened: new Date(),
                canBorrow: available,
                disabledReason: reason
            });
        }, 10);
    }


    function finishedDeleting(success) {
        if (success) {
            setAlert("success", "Deleted the item.");
            reload();
        }
    }

    function IndividualButton({item}) {
        if (bag.getCount(0, item.id) !== 0) {
            return <span className="badge text-bg-warning text-light rounded-pill my-1 my-md-auto mx-auto mx-md-1">
                Already added
            </span>;
        }

        if (item.status === 0) {
            return (<a className="badge text-bg-primary text-light rounded-pill my-1 my-md-auto mx-auto mx-md-1"
                       type="button"
                       onClick={() => {
                           modalContextProvider.getContext("Borrow.Modal").show({
                               collection: {
                                   id: collection.id,
                                   name: collection.name,
                                   type: collection.type
                               },
                               items: [{id: item.id, status: item.condition}],
                               count: -1,
                               maxCount: -1,
                               opened: new Date(),
                               canBorrow: true
                           });
                       }}>
                Add to bag
            </a>);
        }

        return <span className="badge text-bg-warning text-light rounded-pill my-1 my-md-auto mx-auto mx-md-1">
            Unavailable
        </span>;
    }

    IndividualButton.propTypes = {
        item: PropTypes.shape(ItemDTO).isRequired
    }

    function ManageIndividualButton({item}) {
        if (!session.isAdmin()) {
            return <></>;
        }

        return <>
            <a className="badge text-bg-primary text-light rounded-pill my-1 my-md-auto mx-auto mx-md-1" type="button"
               onClick={() => {
                   modalContextProvider.getContext("Manage.Collection.Individual.Modal").show(item);
               }}>
                Manage
            </a>
            <div className="d-none d-md-block">
                <ConfirmationModal buttonText={<i className="bi bi-trash-fill"></i>}
                                   buttonClasses="btn btn-outline-danger me-2"
                                   apiHelper={deleteItemRequest} pathExtension={item.id}
                                   onCompleted={finishedDeleting}>
                    Are you sure you want to remove this item?
                    This will <b>permanently</b> delete its borrow and damage history!
                </ConfirmationModal>
            </div>
        </>;
    }

    ManageIndividualButton.propTypes = {
        item: PropTypes.shape(ItemDTO).isRequired
    }

    tryShowItem();

    return (<>
        <ManageIndividualModal reload={reload}/>
        <ul className="list-group mt-5">
            {
                items == null ?
                    <li>
                        <div className="spinner-border text-primary" role="status">
                            <span className="visually-hidden">Loading...</span>
                        </div>
                    </li> :
                    items.map(item => {
                        return (
                            <li className="list-group-item d-flex justify-content-between align-items-start"
                                key={item.id}>
                                <div className="ms-2 me-auto text-start">
                                    <div className="fw-bold">[{item.id}] {getHtmlBorrowed(item.status)}</div>
                                    Condition: {getHtmlState(item.condition)}
                                </div>
                                <div className="d-flex justify-content-end flex-column flex-md-row">
                                    <IndividualButton item={item} itemName={items.name}/>
                                    <ManageIndividualButton item={item}/>
                                    <QrButton value={getFullUrl() + "?itemId=" + item.id}
                                              id={`IndividualItemTable-${item.id}`}
                                              hint="QR code for individual item"/>
                                    {
                                        session.isAdmin() ?
                                            <ToolTip title="View borrow history"
                                                     className="mx-auto mt-1 ms-md-2 mt-md-0"
                                                     id={`IndividualItemTable-HistoryHint-${item.id}`}>
                                                <ShowModal modalId="Collection.History.Modal" data={{
                                                    isIndividual: true,
                                                    itemId: item.id,
                                                    collectionId: collection.id,
                                                    collectionName: collection.name
                                                }}>
                                                    <i className="bi bi-clock-history"></i>
                                                </ShowModal>
                                            </ToolTip> : <></>
                                    }
                                </div>
                            </li>
                        );
                    })
            }
        </ul>
    </>);
}

IndividualTable.propTypes = {
    collection: PropTypes.shape(CollectionDTO).isRequired,
    items: PropTypes.arrayOf(PropTypes.shape(ItemDTO)).isRequired,
    reload: PropTypes.func.isRequired
}

export default IndividualTable;