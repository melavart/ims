import {getHtmlBorrowed, getHtmlState} from "../../utils/enums.jsx";
import {useContext} from "react";
import {GlobalContext} from "../../pages/Layout.jsx";
import {GlobalModalContext} from "../../utils/modal.jsx";

function IndividualTable({items}) {
    const modalContextProvider = useContext(GlobalModalContext);
    const {bag} = useContext(GlobalContext);

    function IndividualButton({item, itemName}) {
        if (bag.getCount(item.id) !== 0) {
            return <button className="btn btn-outline-primary" type="button" disabled>Already added to bag</button>;
        }

        if (item.borrowed === "Available") {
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

        if (item.borrowed === "Borrowed") {
            return <button className="btn btn-outline-primary" type="button" disabled>Add to bag</button>;
        }

        if (item.borrowed === "SelfBorrowed") {
            return <button className="btn btn-outline-primary" type="button"
                           onClick={() => {
                               modalContextProvider.getContext("Return.Modal").show({
                                   itemName: itemName,
                                   itemId: item.id,
                                   itemCount: 1
                               });
                           }}>
                Return
            </button>;
        }

        return (<></>);
    }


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
                        <IndividualButton item={item} itemName={items.name}/>
                    </td>
                </tr>
            );
        })}
        </tbody>
    </table>);
}

export default IndividualTable;