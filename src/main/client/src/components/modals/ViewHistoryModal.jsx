import {useContext, useState} from "react";
import {GlobalModalContext} from "../../utils/modal.jsx";
import ApiRequestData from "../../utils/api.jsx";
import PropTypes from "prop-types";
import {setAlert} from "../../utils/alert.jsx";
import {UnixToString} from "../../utils/date.jsx";
import {getHtmlDamage} from "../../utils/enums.jsx";
import getApiUrl from "../../utils/dev.jsx";
import {GlobalContext} from "../../pages/Layout.jsx";

function createHistoryRow(element, emails) {
    if (element.type === "history") {
        return (<li className="list-group-item d-flex justify-content-between align-items-start">
            <div className="mx-auto">
                <div className="fw-bold">Borrow</div>
                Borrowed by: {emails[element.info.userId]}<br/>
                Borrowed from: {UnixToString(element.info.borrowDate)}<br/>
                Borrowed until: {UnixToString(element.info.borrowedUntil)}<br/>
                Return date: {UnixToString(element.info.returnDate)}
            </div>
        </li>);
    }

    return (<li className="list-group-item d-flex justify-content-between align-items-start">
        <div className="mx-auto">
            <div className="fw-bold">Damage report</div>
            Borrowed by: {emails[element.info.borrow.userId]}<br/>
            Severity: {getHtmlDamage(element.info.damageCondition)}<br/>
            Report date: {UnixToString(element.info.reportedDate)}<br/>
            Description from user: <br/>{element.info.description}
        </div>
    </li>);
}

function ViewHistoryTable({borrowHistoryRequest, damageHistoryRequest, page}) {
    const {session} = useContext(GlobalContext);
    const [emails, setEmails] = useState({update: 0, emails: {}});
    const [requested, setRequested] = useState([]);
    const displayElements = [];
    const history = borrowHistoryRequest.response();
    const damage = damageHistoryRequest.hasData() ? damageHistoryRequest.response() : [];

    let madeNewRequest = false;
    let skipped = 0;
    let i = 0;
    let j = 0;

    const fullRequested = [...requested];

    while (i < history.length || j < damage.length) { // Interesting way to do pagination...
        let current = null;
        let borrow = null;
        if (i < history.length && j >= damage.length) {
            current = {type: "history", info: history[i]};
            borrow = history[i];
            i++;
        } else if (i >= history.length && j < damage.length) {
            current = {type: "damage", info: damage[j]};
            borrow = damage[j].borrow;
            j++;
        } else if (history[i].borrowDate < damage[j].reportedDate) {
            current = {type: "damage", info: damage[j]};
            borrow = damage[j].borrow;
            j++;
        } else {
            current = {type: "history", info: history[i]};
            borrow = history[i];
            i++;
        }

        if (skipped < page * 25) {
            skipped++;
            continue;
        }

        if (!fullRequested.includes(borrow.userId)) {
            fullRequested.push(borrow.userId);
            madeNewRequest = true;

            // Get the email of the user
            fetch(getApiUrl("/api/user/" + borrow.userId), {
                "headers": {
                    "Authorization": `Bearer ${session.session.token}`
                }
            }).then(response => {
                if (response.ok) {
                    response.json().then(json => {
                        emails.emails[borrow.userId] = json.email
                        setEmails({
                            update: emails.update,
                            emails: emails.emails
                        })

                        console.log(emails);
                    });
                }
            })
        }

        displayElements.push(current);

        if (displayElements.length > 25) {
            break;
        }
    }

    if (madeNewRequest) {
        setRequested(fullRequested);
    }

    return <ol className="list-group">
        {displayElements.map(x => createHistoryRow(x, emails.emails))}
    </ol>;
}

ViewHistoryTable.propTypes = {
    borrowHistoryRequest: PropTypes.instanceOf(ApiRequestData).isRequired,
    damageHistoryRequest: PropTypes.instanceOf(ApiRequestData).isRequired,
    page: PropTypes.number.isRequired
}

function ViewHistoryModal() {
    const borrowHistoryRequest = new ApiRequestData("/api/borrowItems/history", "GET", true);
    const damageHistoryRequest = new ApiRequestData("/api/damage/", "GET", true);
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
            damageHistoryRequest.request(null, `${context.data.collectionId}/${context.data.itemId}`, true)
                .then(handleResponse);
        }

        borrowHistoryRequest.request(null, query, true).then(handleResponse);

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
                            borrowHistoryRequest.hasData() && (damageHistoryRequest.hasData() || !context.data.isIndividual) ?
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