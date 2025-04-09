import {useContext} from "react";
import {GlobalContext} from "../../pages/Layout.jsx";
import {GlobalModalContext} from "../../utils/modal.jsx";
import ManageGroupModal from "../modals/ManageGroupModal.jsx";

function GroupedTable({collection, reload}) {
    const modalContextProvider = useContext(GlobalModalContext);
    const {bag, session} = useContext(GlobalContext);

    function GroupedButton() {
        if (collection.availableQuantity === 0) {
            return <button className="btn btn-outline-primary" type="button" disabled>Add to bag</button>;
        }

        const bagCount = bag.getCount(collection.type, collection.id)
        if (collection.availableQuantity <= bagCount) {
            return <button className="btn btn-outline-primary" type="button" disabled>Already added to bag</button>;
        }

        return (<button className="btn btn-outline-primary" type="button"
                        onClick={() => {
                            modalContextProvider.getContext("Borrow.Modal").show({
                                collection: {
                                    id: collection.id,
                                    name: collection.name,
                                    type: collection.type
                                },
                                items: null,
                                count: 1,
                                maxCount: collection.availableQuantity - bagCount,
                                opened: new Date()
                            });
                        }}>
            Add to bag
        </button>);
    }

    function ManageGroupButton() {
        if (!session.isAdmin()) {
            return <></>;
        }

        return <>
            <td>
                <button className="btn btn-outline-primary" type="button" onClick={() => {
                    modalContextProvider.getContext("Manage.Collection.Group.Modal").show({id: collection.id});
                }}>
                    Manage
                </button>
            </td>
        </>;
    }

    return (<>
        <ManageGroupModal reload={reload}/>
        <table className="table table-hover text-start table-transparent table-body">
            <thead>
            <tr>
                <th scope="col">Total</th>
                <th scope="col">Stock</th>
                <th scope="col"></th>
                {session.isAdmin() ? <th></th> : <></>}
            </tr>
            </thead>
            <tbody>
            <tr>
                <td>{collection.totalQuantity}</td>
                <td>{collection.availableQuantity}</td>
                <td>
                    <GroupedButton/>
                </td>
                <ManageGroupButton/>
            </tr>
            </tbody>
        </table>
    </>);
}

export default GroupedTable;