import {getHtmlBorrowed, getHtmlState} from "../../utils/enums.jsx";
import {useContext, useState} from "react";
import {GlobalContext} from "../../pages/Layout.jsx";
import {GlobalModalContext, ModalContextProvider} from "../../utils/modal.jsx";
import ManageIndividualModal from "../modals/ManageIndividualModal.jsx";
import ConfirmationModal from "../modals/ConfirmationModal.jsx";
import {setAlert} from "../Alert.jsx";
import ApiRequestData from "../../utils/api.jsx";
import {useSearchParams} from "react-router-dom";
import QrButton from "../QrButton.jsx";
import {getFullUrl} from "../../utils/qr.jsx";

function IndividualTable({collection, items, reload}) {
    const modalContextProvider = useContext(GlobalModalContext);
    const {bag, session} = useContext(GlobalContext);
    const [searchParams, _] = useSearchParams();
    const [opened, setOpened] = useState(false);

    // TODO: Implement delete request (waiting for back-end)
    const deleteItemRequest = new ApiRequestData("", "DELETE", true);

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

        if (item.status !== 0) {
            setAlert("danger", "The scanned item is not available. If you think this is a mistake, contact your system administrator.");
            return;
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
                opened: new Date()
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
            return <button className="btn btn-outline-primary" type="button" disabled>Already added to bag</button>;
        }

        if (item.status === 0) {
            return (<button className="btn btn-outline-primary" type="button"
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
                                    opened: new Date()
                                });
                            }}>
                Add to bag
            </button>);
        }

        return <button className="btn btn-outline-primary" type="button" disabled>Add to bag</button>;
    }

    function ManageIndividualButton({item}) {
        if (!session.isAdmin()) {
            return <></>;
        }

        return <>
            <td>
                <button className="btn btn-outline-primary" type="button" onClick={() => {
                    console.log(item);
                    modalContextProvider.getContext("Manage.Collection.Individual.Modal").show(item);
                }}>
                    Manage
                </button>
            </td>
            <td><ConfirmationModal buttonText="Delete item" buttonClasses="btn btn-outline-danger"
                                   apiHelper={deleteItemRequest} pathExtension={item.id}
                                   onCompleted={finishedDeleting}>
                Are you sure you want to remove this item?
                This will <b>permanently</b> delete its borrow history!
            </ConfirmationModal>
            </td>
        </>;
    }

    tryShowItem();

    return (<>
        <ManageIndividualModal reload={reload}/>
        <table className="table table-hover text-start table-transparent table-body">
            <thead>
            <tr>
                <th scope="col">Item ID</th>
                <th scope="col">State</th>
                <th scope="col">Borrowed</th>
                <th scope="col"></th>
                <th></th>
                {session.isAdmin() ? <>
                    <th></th>
                    <th></th>
                </> : <></>}
            </tr>
            </thead>
            <tbody>
            {
                items == null ?
                    <tr>
                        <th scope="row">
                            <div className="spinner-border text-primary" role="status">
                                <span className="visually-hidden">Loading...</span>
                            </div>
                        </th>
                        <td></td>
                        <td></td>
                        <td></td>
                    </tr> :
                    items.map(item => {
                        return (
                            <tr key={item.id}>
                                <th scope="row">{item.id}</th>
                                <td>{getHtmlState(item.condition)}</td>
                                <td>{getHtmlBorrowed(item.status)}</td>
                                <td>
                                    <IndividualButton item={item} itemName={items.name}/>
                                </td>
                                <ManageIndividualButton item={item}/>
                                <td>
                                    <QrButton value={getFullUrl() + "?itemId=" + item.id} hint="QR code for individual item"/>
                                </td>
                            </tr>
                        );
                    })
            }
            </tbody>
        </table>
    </>);
}

export default IndividualTable;