import {getHtmlBorrowed, getHtmlState} from "../../utils/enums.jsx";
import {useContext} from "react";
import {GlobalContext} from "../../pages/Layout.jsx";
import {GlobalModalContext} from "../../utils/modal.jsx";

function IndividualTable({collection, items}) {
    const modalContextProvider = useContext(GlobalModalContext);
    const {bag} = useContext(GlobalContext);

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
                                    items: [{id: item.id, status: collection.condition}],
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
                        </tr>
                    );
                })
        }
        </tbody>
    </table>);
}

export default IndividualTable;