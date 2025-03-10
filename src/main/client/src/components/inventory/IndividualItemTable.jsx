import utils from "../../utils/inventory.jsx";
import IndividualButton from "./IndividualItemButton.jsx";

function IndividualTable({bag, borrowModal, returnModal, items}) {
    return (<table className="table table-hover text-start table-transparent table-body">
        <thead>
        <tr>
            <th scope="col">Item ID</th>
            <th scope="col">State</th>
            <th scope="col">Borrowed</th>
            <th scope="col"></th>
        </tr>
        </thead>
        <tbody>
        {items.stock.map(item => {
            return (
                <tr key={item.id}>
                    <th scope="row">{item.id}</th>
                    <td>{utils.getHtmlState(item.state)}</td>
                    <td>{utils.getHtmlBorrowed(item.borrowed)}</td>
                    <td>
                        <IndividualButton bag={bag} borrowModal={borrowModal} returnModal={returnModal} item={item}
                                              itemName={items.name}/>
                    </td>
                </tr>
            );
        })}
        </tbody>
    </table>);
}

export default IndividualTable;