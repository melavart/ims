import {useContext, useState} from "react";
import {GlobalModalContext} from "../../utils/modal.jsx";
import ApiRequestData from "../../utils/api.jsx";
import {UnixToString} from "../../utils/date.jsx";
import {Link} from "react-router-dom";
import {GlobalContext} from "../../pages/Layout.jsx";
import ApiButton from "../ApiButton.jsx";
import {setAlert} from "../../utils/alert.jsx";
import PropTypes from "prop-types";

function BorrowRequestModal({reload}) {
    const modalContextProvider = useContext(GlobalModalContext);
    const {session} = useContext(GlobalContext);
    const context = modalContextProvider.createContext("Borrow.Request.View", -1);
    const additionalInfoRequest = new ApiRequestData("/api/borrowItems/request?requestId=", "GET", true);
    const modifyRequestData = new ApiRequestData("/api/borrowRequest/", "POST", true);
    const [currentId, setCurrentId] = useState(-1);

    if (currentId !== context.data) {
        additionalInfoRequest.request(null, context.data, true).then(response => {
            if (!response.success && !response.shownError) {
                setAlert("danger", `Failed to load borrow request information (${response.status})`);
            }
        })
        setCurrentId(context.data);
    }

    return <div className="modal fade" id="BorrowRequestModal" tabIndex="-1" aria-labelledby="BorrowRequestModal"
                aria-hidden="true"
                ref={context.modalRef}>
        <div className="modal-dialog">
            <div className="modal-content">
                <div className="modal-header">
                    <h1 className="modal-title fs-5" id="BorrowRequestModal">Request information</h1>
                    <button type="button" className="btn-close" data-bs-dismiss="modal"
                            aria-label="Close"></button>
                </div>
                <div className="modal-body">
                    {
                        additionalInfoRequest.hasData() ?
                            <table className="table table-hover">
                                <thead>
                                <tr>
                                    <th scope="col">Name</th>
                                    <th scope="col">Amount</th>
                                    <th scope="col">Until</th>
                                </tr>
                                </thead>
                                <tbody>
                                {
                                    additionalInfoRequest.response().map(x => {
                                        return <tr key={x.itemId + " " + x.itemCollectionId}>
                                            <td>
                                                {
                                                    x.itemId == null ?
                                                        <Link to={"/inventory/" + x.itemCollectionId}
                                                              onClick={() => context.hide()}>
                                                            {x.itemName}
                                                        </Link> :
                                                        <Link onClick={() => context.hide()}
                                                              to={"/inventory/" + x.itemCollectionId + "?itemId=" + x.itemId}>
                                                            {x.itemName} ({x.itemId})
                                                        </Link>
                                                }
                                            </td>
                                            <td>{x.quantity}</td>
                                            <td>{UnixToString(x.borrowedUntil)}</td>
                                        </tr>;
                                    })
                                }
                                </tbody>
                            </table> :
                            <></>
                    }
                </div>
                <div className="modal-footer">
                    <button type="button" className="btn btn-outline-secondary" data-bs-dismiss="modal">
                        Close
                    </button>
                    {
                        session.isEmployee() ?
                            <>
                                <ApiButton classes="btn btn-outline-danger"
                                           apiRequest={modifyRequestData} pathExtension={currentId + "/deny"}
                                           onCompleted={() => {
                                               setAlert("success", "Denied the request.");
                                               reload();
                                               context.hide();
                                           }}>
                                    Deny request
                                </ApiButton>
                                <ApiButton apiRequest={modifyRequestData} pathExtension={currentId + "/approve"}
                                           classes="btn btn-outline-success"
                                           onCompleted={() => {
                                               setAlert("success", "Accepted the request.");
                                               reload();
                                               context.hide();
                                           }}>
                                    Accept request
                                </ApiButton>
                            </> :
                            <></>
                    }
                </div>
            </div>
        </div>
    </div>;
}

BorrowRequestModal.propTypes = {
    reload: PropTypes.func.isRequired
}

export default BorrowRequestModal;