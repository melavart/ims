import {useContext} from "react";
import {GlobalContext} from "../../pages/Layout.jsx";
import {getHtmlState} from "../../utils/enums.jsx";
import {GlobalModalContext} from "../../utils/modal.jsx";

function BorrowModal() {
    const modalContextProvider = useContext(GlobalModalContext);
    const borrowModalContext = modalContextProvider.createContext("Borrow.Modal", {
        collection: {
            id: null,
            name: null,
            type: null
        },
        itemsOrCount: []
    });
    const {bag} = useContext(GlobalContext);

    function createBorrowRow(item) {
        return (<tr key={item.id}>
            <th scope="row">{item.id}</th>
            <td>{getHtmlState(item.status)}</td>
            <td>1</td>
        </tr>);
    }

    return (<div className="modal fade" id="borrowModal" tabIndex="-1" aria-labelledby="BorrowModal" aria-hidden="true"
                 ref={borrowModalContext.modalRef}>
            <div className="modal-dialog">
                <div className="modal-content">
                    <div className="modal-header">
                        <h1 className="modal-title fs-5" id="BorrowModal">Borrow {borrowModalContext.data.itemName}</h1>
                        <button type="button" className="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div className="modal-body">
                        <table className="table table-hover text-start table-transparent table-body">
                            <thead>
                            <tr>
                                <th scope="col">Item ID</th>
                                <th scope="col">State</th>
                                <th scope="col">Count</th>
                            </tr>
                            </thead>
                            <tbody>
                            {
                                borrowModalContext.data.collection.type === 0 ?
                                    borrowModalContext.data.itemsOrCount.map(createBorrowRow) :
                                    <tr>
                                        <th scope="row">{borrowModalContext.data.collection.id}</th>
                                        <td>{getHtmlState(-1)}</td>
                                        <td>{borrowModalContext.data.itemsOrCount}</td>
                                    </tr>
                            }
                            </tbody>
                        </table>
                    </div>
                    <div className="modal-footer">
                        <button type="button" className="btn btn-outline-secondary" data-bs-dismiss="modal">Close
                        </button>
                        <button type="button" className="btn btn-outline-primary" data-bs-dismiss="modal"
                                onClick={() => bag.addItems(borrowModalContext.data.collection, borrowModalContext.data.itemsOrCount)}>
                            Add to bag
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default BorrowModal;