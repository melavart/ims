import IndividualButton from "./IndividualItemButton.jsx";
import {getHtmlBorrowed, getHtmlState} from "../../utils/enums.jsx";

function IndividualTable({borrowModal, returnModal, items}) {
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
                    <td>{getHtmlState(item.state)}</td>
                    <td>{getHtmlBorrowed(item.borrowed)}</td>
                    <td>
                        <IndividualButton borrowModal={borrowModal} returnModal={returnModal} item={item}
                                          itemName={items.name}/>
                    </td>
                </tr>
            );
        })}
        </tbody>
    </table>);
}

export default IndividualTable;