import {useContext, useState} from "react";
import {GlobalModalContext} from "../../utils/modal.jsx";
import ApiRequestData from "../../utils/api.jsx";
import PropTypes from "prop-types";

function ViewHistoryTable({borrowHistoryRequest, damageHistoryRequest}) {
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
    damageHistoryRequest: PropTypes.instanceOf(ApiRequestData).isRequired
}

function ViewHistoryModal() {
    const borrowHistoryRequest = new ApiRequestData("/api", "GET", true);
    const damageHistoryRequest = new ApiRequestData("/api", "GET", true);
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

    if (damage.itemId !== context.data.itemId || damage.collectionId !== context.data.collectionId) {
        borrowHistoryRequest.request();
        damageHistoryRequest.request();

        setDamage(context.data);
    }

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
                                                  damageHistoryRequest={damageHistoryRequest}/> :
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