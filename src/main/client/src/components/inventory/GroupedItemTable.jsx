import {useContext} from "react";
import {GlobalContext} from "../../pages/Layout.jsx";
import {GlobalModalContext} from "../../utils/modal.jsx";
import ManageGroupModal from "../modals/ManageGroupModal.jsx";
import countStock from "../../utils/inventory.jsx";
import {Link} from "react-router-dom";

function GroupedTable({collection, reload}) {
    const modalContextProvider = useContext(GlobalModalContext);
    const {bag, session} = useContext(GlobalContext);

    function GroupedButton() {
        if (collection.availableQuantity === 0) {
            return (<span className="badge text-bg-danger text-light rounded-pill mb-2">
                Unavailable
            </span>);
        }

        const bagCount = bag.getCount(collection.type, collection.id)
        if (collection.availableQuantity <= bagCount) {
            return <span className="badge text-bg-warning text-light rounded-pill mb-2">
                    Already added
                </span>;
        }

        return (<a className="badge text-bg-primary text-light rounded-pill mb-2" type="button"
                   onClick={() => {
                       modalContextProvider.getContext("Borrow.Modal").show({
                           collection: {
                               id: collection.id, name: collection.name, type: collection.type
                           },
                           items: null,
                           count: 1,
                           maxCount: collection.availableQuantity - bagCount,
                           opened: new Date()
                       });
                   }}>
            Add to bag
        </a>);
    }

    function ManageGroupButton() {
        if (!session.isAdmin()) {
            return <></>;
        }

        return <>
            <td>
                <a className="badge text-bg-primary text-light rounded-pill mb-2" type="button" onClick={() => {
                    modalContextProvider.getContext("Manage.Collection.Group.Modal").show({id: collection.id});
                }}>
                    Manage
                </a>
            </td>
        </>;
    }

    return (<>
        <ManageGroupModal reload={reload}/>
        <ul className="list-group mt-5">
            <li className="list-group-item d-flex justify-content-between align-items-start">
                <div className="ms-2 me-auto">
                    <div className="fw-bold">Available: {collection.availableQuantity}</div>
                    Total: {collection.totalQuantity}
                </div>
                <div className="d-flex justify-content-end flex-column">
                    <GroupedButton/>
                    <ManageGroupButton/>
                </div>
            </li>
        </ul>
    </>);
}

export default GroupedTable;