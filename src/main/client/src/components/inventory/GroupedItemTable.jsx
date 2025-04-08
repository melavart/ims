import {useContext} from "react";
import {GlobalContext} from "../../pages/Layout.jsx";
import {GlobalModalContext} from "../../utils/modal.jsx";

function GroupedTable({collection}) {
    const modalContextProvider = useContext(GlobalModalContext);
    const {bag} = useContext(GlobalContext);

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

    return (<table className="table table-hover text-start table-transparent table-body">
        <thead>
        <tr>
            <th scope="col">Total</th>
            <th scope="col">Stock</th>
            <th scope="col"></th>
        </tr>
        </thead>
        <tbody>
        <tr>
            <td>{collection.totalQuantity}</td>
            <td>{collection.availableQuantity}</td>
            <td>
                <GroupedButton/>
            </td>
        </tr>
        </tbody>
    </table>);
}

export default GroupedTable;