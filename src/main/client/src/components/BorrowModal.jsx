import utils from "../utils/inventory_utils.jsx";
import Bag from "../utils/bag_utils.jsx";

function showBorrowModal(modal, stock, itemName, count) {
    modal.setModalInfo({
        itemName: itemName,
        itemId: stock.id,
        itemState: stock.state,
        itemCount: count
    });

    modal.show();
}

function BorrowModal({modal}) {
    const bag = new Bag();
    let borrowInfo = modal.modalInfo;

    return (<div className="modal fade" id="borrowModal" tabIndex="-1" aria-labelledby="BorrowModal" aria-hidden="true"
                 ref={modal.modalRef}>
            <div className="modal-dialog">
                <div className="modal-content">
                    <div className="modal-header">
                        <h1 className="modal-title fs-5" id="BorrowModal">Borrow {borrowInfo.itemName}</h1>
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
                            <tr>
                                <th scope="row">{borrowInfo.itemId}</th>
                                <td>{utils.getHtmlState(borrowInfo.itemState)}</td>
                                <td>{borrowInfo.itemCount}</td>
                            </tr>
                            </tbody>
                        </table>
                    </div>
                    <div className="modal-footer">
                        <button type="button" className="btn btn-outline-secondary" data-bs-dismiss="modal">Close
                        </button>
                        <button type="button" className="btn btn-outline-primary" data-bs-dismiss="modal"
                                onClick={() => bag.addItem(borrowInfo.itemId, borrowInfo.itemCount)}>
                            Add to bag
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default {showBorrowModal, BorrowModal};