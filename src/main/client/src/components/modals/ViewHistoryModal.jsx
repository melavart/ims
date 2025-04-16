import {useContext, useState} from "react";
import {GlobalModalContext} from "../../utils/modal.jsx";
import ApiRequestData from "../../utils/api.jsx";
import PropTypes from "prop-types";
import {setAlert} from "../../utils/alert.jsx";

function ViewHistoryTable({borrowHistoryRequest, damageHistoryRequest, page}) {
    return <table className="table table-hover text-start table-transparent table-body mb-5">
        <thead>
        <tr>
            <th scope="col">Item ID</th>
            <th scope="col">Count</th>
        </tr>
        </thead>
        <tbody>
        <tr>
        </tr>
        </tbody>
    </table>;
}

ViewHistoryTable.propTypes = {
    borrowHistoryRequest: PropTypes.instanceOf(ApiRequestData).isRequired,
    damageHistoryRequest: PropTypes.instanceOf(ApiRequestData).isRequired,
    page: PropTypes.number.isRequired
}

function ViewHistoryModal() {
    const borrowHistoryRequest = new ApiRequestData("/api/borrowItems/history", "GET", true);
    const damageHistoryRequest = new ApiRequestData("/api", "GET", true);
    const [page, setPage] = useState(0);
    const [damage, setDamage] = useState({
        itemId: null,
        collectionId: null,
    });

    const context = useContext(GlobalModalContext).createContext("Collection.History.Modal", {
        isIndividual: null,
        itemId: null,
        collectionId: null,
        collectionName: null
    });

    function handleResponse(response) {
        if (!response.success && !response.shownError) {
            setAlert("danger", `Failed to load item history (${response.status})`);
        }
    }

    if (damage.itemId !== context.data.itemId || damage.collectionId !== context.data.collectionId) {
        let query = `?collectionId=${context.data.collectionId}`;
        if (context.data.isIndividual) {
            query += `&itemId=${context.data.itemId}`;
        }

        borrowHistoryRequest.request(null, query, true).then(handleResponse);
        damageHistoryRequest.request(null, query, true).then(handleResponse);

        setDamage(context.data);
        setPage(0);
    }

    const hasNextPage = borrowHistoryRequest.hasData() && damageHistoryRequest.hasData() &&
        25 * page < borrowHistoryRequest.response().length + damageHistoryRequest.response().length;

    return (<div className="modal fade" id="viewHistoryModal" tabIndex="-1" aria-labelledby="viewHistoryModal"
                 aria-hidden="true"
                 ref={context.modalRef}>
            <div className="modal-dialog">
                <div className="modal-content">
                    <div className="modal-header">
                        <h1 className="modal-title fs-5" id="viewHistoryModal">
                            View history for {context.data.collectionName}
                        </h1>
                        <button type="button" className="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div className="modal-body">
                        {
                            borrowHistoryRequest.hasData() && damageHistoryRequest.hasData() ?
                                <ViewHistoryTable borrowHistoryRequest={borrowHistoryRequest}
                                                  damageHistoryRequest={damageHistoryRequest}
                                                  page={page}/> :
                                <div className="d-flex justify-content-center mb-2">
                                    <div className="spinner-border text-primary me-2" role="status">
                                        <span className="visually-hidden">Loading...</span>
                                    </div>
                                    <span className="my-auto">
                                        Loading...
                                    </span>
                                </div>
                        }
                        <div className="modal-footer">
                            <nav aria-label="Page navigation example">
                                <ul className="pagination">
                                    {
                                        page === 0 ? <></> :
                                            <li className="page-item">
                                                <a className="page-link" onClick={() => setPage(page - 1)}>Previous</a>
                                            </li>
                                    }
                                    {
                                        hasNextPage ?
                                            <li className="page-item">
                                                <a className="page-link" onClick={() => setPage(page + 1)}>Next</a>
                                            </li> :
                                            <></>
                                    }
                                </ul>
                            </nav>
                            <button type="button" className="btn btn-outline-secondary" data-bs-dismiss="modal">
                                Close
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default ViewHistoryModal;