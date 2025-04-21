import { useContext } from "react";
import { GlobalModalContext } from "../../utils/modal.jsx";
import PropTypes from "prop-types";


function ReturnModal({ returnBorrowedItem, returning, onUpdate }) {
    const context = useContext(GlobalModalContext).createContext("Return.Modal", {
        itemName: null,
        itemId: null,
        itemCount: null,
        borrowItem: null
    });


    const handleReturn = async () => {
        await returnBorrowedItem({
            itemId: context.data.itemId,
            quantity: context.data.itemCount,
            borrowItem: context.data.borrowItem,
        });
        if (onUpdate) {
            onUpdate();
        }
    };

    return (
        <div className="modal fade" id="returnModal" tabIndex="-1" aria-labelledby="ReturnModal" aria-hidden="true"
             ref={context.modalRef}>
            <div className="modal-dialog">
                <div className="modal-content">
                    <div className="modal-header">
                        <h1 className="modal-title fs-5" id="ReturnModal">Return {context.data.itemName}</h1>
                        <button type="button" className="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div className="modal-body">
                        <table className="table table-hover text-start table-transparent table-body mb-5">
                            <thead>
                            <tr>
                                <th scope="col">Item ID</th>
                                <th scope="col">Count</th>
                            </tr>
                            </thead>
                            <tbody>
                            <tr>
                                <th scope="row">{context.data.itemId}</th>
                                <td>{context.data.itemCount}</td>
                            </tr>
                            </tbody>
                        </table>
                    </div>
                    <div className="modal-footer">
                        <button type="button" className="btn btn-outline-secondary" data-bs-dismiss="modal">
                            Close
                        </button>
                        <button type="button" className="btn btn-outline-primary" onClick={handleReturn} data-bs-dismiss="modal">
                            {returning ? <div className="spinner-border spinner-border-sm ms-2" role="status" /> : "Return"}
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default ReturnModal;

ReturnModal.propTypes = {
    returnBorrowedItem: PropTypes.func,
    returning: PropTypes.bool,
    onUpdate: PropTypes.func
};
