import utils from "../utils/inventory_utils.jsx";

function showBorrowModal(modal, itemName, countedItems) {
    modal.setModalInfo({
        itemName: itemName,
        items: countedItems.map(item => {
            return {itemId: item.details.id, itemState: item.details.state, itemCount: item.count}
        })
    });

    modal.show();
}

function createBorrowRow(stock) {
    return (<tr key={stock.itemId}>
        <th scope="row">{stock.itemId}</th>
        <td>{utils.getHtmlState(stock.itemState)}</td>
        <td>{stock.itemCount}</td>
    </tr>);
}

function BorrowModal({modal, bag}) {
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
                            {borrowInfo.items.map(createBorrowRow)}
                            </tbody>
                        </table>
                    </div>
                    <div className="modal-footer">
                        <button type="button" className="btn btn-outline-secondary" data-bs-dismiss="modal">Close
                        </button>
                        <button type="button" className="btn btn-outline-primary" data-bs-dismiss="modal"
                                onClick={() => bag.bag.addItems(borrowInfo.itemName, borrowInfo.items)}>
                            Add to bag
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default {showBorrowModal, BorrowModal};