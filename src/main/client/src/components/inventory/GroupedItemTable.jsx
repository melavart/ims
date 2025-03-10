import GroupedButton from "./GroupedItemButton.jsx";

function GroupedTable({bag, borrowModal, returnModal, items}) {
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
                        <GroupedButton bag={bag} borrowModal={borrowModal} returnModal={returnModal} item={item}
                                       itemName={items.name}/>
                    </td>
                </tr>
            );
        })}
        </tbody>
    </table>);
}

export default GroupedTable;