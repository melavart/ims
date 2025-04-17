import PropTypes from "prop-types";
import useGetBorrowedItems from "../hooks/queries/useGetBorrowedItems";
import { useGetReturnedItems } from "../hooks/queries/useGetBorrowedItems";
import { useEffect } from "react";
import { UnixToString } from "../utils/date.jsx";
import { useRemoveUser } from "../hooks/queries/useUser.jsx";

function BorrowInfo({ index, itemId, itemName, quantity, borrowDate }) {


    return (
        <tr key={index}>
            <td>{itemId}</td>
            <td>{itemName}</td>
            <td>{quantity}</td>
            <td>{(borrowDate) ? UnixToString(borrowDate) : "N/A"}</td>
        </tr>
    );
}

BorrowInfo.propTypes = {
    index: PropTypes.number.isRequired,
    itemId: PropTypes.number.isRequired,
    itemName: PropTypes.string.isRequired,
    quantity: PropTypes.number.isRequired,
    borrowDate: PropTypes.oneOfType([PropTypes.string, PropTypes.number]),
}


UserModal.propTypes = {
    name: PropTypes.string.isRequired,
    userID: PropTypes.string.isRequired,
    mail: PropTypes.string.isRequired,
    id: PropTypes.number.isRequired
};

function UserModal({ name = "", userID = "", mail = "", id }) {

    const { jsonBorrows, fetchBorrowedItems, loadingBorrows } = useGetBorrowedItems();
    const { jsonReturns, fetchReturnedItems, loadingReturns } = useGetReturnedItems();
    const { removeUser, removing } = useRemoveUser();

    useEffect(() => {
        if (id) {
            fetchBorrowedItems(id);
            fetchReturnedItems(id);
        }
    }, [id]);

    return (
        <div>
            <div className="modal fade" id="userModal" tabIndex="-1" aria-labelledby="exampleModalLabel"
                aria-hidden="true">
                <div className="modal-dialog modal-xl modal-dialog-centered modal-dialog-scrollable">
                    <div className="modal-content">
                        <div className="modal-header">
                            <h1 className="modal-title fs-5" id="exampleModalLabel">{name}</h1>
                            <button type="button" className="btn-close" data-bs-dismiss="modal"
                                aria-label="Close"></button>
                        </div>
                        <div className="modal-body px-5">
                            <div className="fw-bold">University ID</div>
                            {userID}
                            <div className="fw-bold mt-3">User Mail</div>
                            {mail}

                            <div className="fw-bold mt-3">Returned Items</div>
                            <table className="table table-hover table-transparent mx-auto"
                                style={{ width: "90%" }}>
                                <thead>
                                    <tr>
                                        <th scope="col">Item ID</th>
                                        <th scope="col">Name</th>
                                        <th scope="col">Quantity</th>
                                        <th scope="col">Borrow Date</th>
                                        <th></th>
                                    </tr>
                                </thead>
                                <tbody className="small">

                                    {loadingBorrows ? (
                                        <tr>
                                            <td colSpan="6" className="text-center">
                                                Loading borrowed items...
                                            </td>
                                        </tr>
                                    ) :
                                        jsonBorrows && jsonBorrows.length > 0 ? (
                                            jsonBorrows.map((item, index) => (
                                                <BorrowInfo key={index} itemId={item.itemId}
                                                    itemName={item.itemName} quantity={item.quantity}
                                                    borrowDate={item.borrowDate} />
                                            ))
                                        ) :
                                            (
                                                <tr>
                                                    <td colSpan="6" className="text-center">
                                                        No borrowed items were found for this user.
                                                    </td>
                                                </tr>
                                            )}
                                </tbody>
                            </table>

                            <div className="fw-bold mt-5">Returned Items</div>
                            <table className="table table-hover table-transparent mx-auto" style={{ width: "90%" }}>
                                <thead>
                                    <tr>
                                        <th scope="col">Item ID</th>
                                        <th scope="col">Name</th>
                                        <th scope="col">Quantity</th>
                                        <th scope="col">Return Date</th>
                                        <th></th>
                                    </tr>
                                </thead>
                                <tbody className="small">
                                    {loadingReturns ? (
                                        <tr>
                                            <td colSpan="6" className="text-center">Loading returned items...</td>
                                        </tr>
                                    ) : jsonReturns && jsonReturns.length > 0 ? (
                                        jsonReturns.map((item, index) => (
                                            <tr key={index}>
                                                <td>{item.itemId}</td>
                                                <td>{item.itemName}</td>
                                                <td>{item.quantity}</td>
                                                <td>{item.returnDate ? UnixToString(item.returnDate) : "N/A"}</td>
                                            </tr>
                                        ))
                                    ) : (
                                        <tr>
                                            <td colSpan="6" className="text-center">No returned items found for this user.</td>
                                        </tr>
                                    )}
                                </tbody>
                            </table>


                            <div className="fw-bold mt-3">Remove user from the system</div>
                            <button className="btn btn-outline-primary mx-1 my-1" type="button"
                                disabled={removing}
                                onClick={() => {
                                    removeUser(id);
                                }}>
                                <i className="bi bi-trash" />
                                Warning! Delete user from the system.
                            </button>
                        </div>
                        <div className="modal-footer">
                            <button type="button" className="btn btn-secondary px-3" data-bs-dismiss="modal">Close
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );

};

export default UserModal;
