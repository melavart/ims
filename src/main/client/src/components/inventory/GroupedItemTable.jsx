import {useContext} from "react";
import {GlobalContext} from "../../pages/Layout.jsx";
import {GlobalModalContext} from "../../utils/modal.jsx";

function GroupedTable({items}) {
    const modalContextProvider = useContext(GlobalModalContext);
    const {bag} = useContext(GlobalContext);

    function GroupedButton({item, itemName}) {

        if (item.available === 0) {
            return <button className="btn btn-outline-primary" type="button" disabled>Add to bag</button>;
        }

        if (item.available <= bag.getCount(item.id)) {
            return <button className="btn btn-outline-primary" type="button" disabled>Already added to bag</button>;
        }

        return (<button className="btn btn-outline-primary" type="button"
                        onClick={() => {
                            modalContextProvider.getContext("Borrow.Modal").show({
                                itemName: itemName,
                                items: [{itemId: item.id, itemState: item.state, itemCount: 1}]
                            });
                        }}>
            Add to bag
        </button>);
    }

    return (<table className="table table-hover text-start table-transparent table-body">
        <thead>
        <tr>
            <th scope="col">Item ID</th>
            <th scope="col">Total</th>
            <th scope="col">Stock</th>
            <th scope="col"></th>
        </tr>
        </thead>
        <tbody>
        {items.stock.map(item => {
            return (
                <tr key={item.id}>
                    <th scope="row">{item.id}</th>
                    <td>{item.total}</td>
                    <td>{item.available}</td>
                    <td>
                        <GroupedButton item={item} itemName={items.name}/>
                    </td>
                </tr>
            );
        })}
        </tbody>
    </table>);
}

export default GroupedTable;