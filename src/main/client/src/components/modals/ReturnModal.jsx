import {useContext, useState} from "react";
import {GlobalModalContext} from "../../utils/modal.jsx";

function ReturnModal() {
    const [state, setState] = useState("Perfect")
    const modalContextProvider = useContext(GlobalModalContext);
    const returnModalContext = modalContextProvider.createContext("Return.Modal", {
        itemName: null,
        itemId: null,
        itemCount: null
    });

    return (<div className="modal fade" id="returnModal" tabIndex="-1" aria-labelledby="ReturnModal" aria-hidden="true"
                 ref={returnModalContext.modalRef}>
            <div className="modal-dialog">
                <div className="modal-content">
                    <div className="modal-header">
                        <h1 className="modal-title fs-5" id="ReturnModal">Return {returnModalContext.data.itemName}</h1>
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
                                <th scope="row">{returnModalContext.data.itemId}</th>
                                <td>{returnModalContext.data.itemCount}</td>
                            </tr>
                            </tbody>
                        </table>
                        <form>
                            <div className="mb-3">
                                <label htmlFor="itemStateInput" className="form-label">Return state</label>
                                <select className="form-select" aria-label="Default select example" defaultValue={state}
                                        onChange={event => setState(event.target.value)}
                                        id="itemStateInput">
                                    <option value="Perfect">Perfect</option>
                                    <option value="Damaged">Damaged</option>
                                    <option value="Damaged">Broken</option>
                                </select>
                            </div>
                            <div className="mb-3">
                                <label htmlFor="damageInfoInput">Comments</label>
                                <textarea className="form-control" id="damageInfoInput" style={{height: "100px"}}
                                          placeholder="No comment needed when returning with a Perfect state"
                                          disabled={state === "Perfect"}>
                                </textarea>
                            </div>
                        </form>
                    </div>
                    <div className="modal-footer">
                        <button type="button" className="btn btn-outline-secondary" data-bs-dismiss="modal">
                            Close
                        </button>
                        <button type="button" className="btn btn-outline-primary" data-bs-dismiss="modal">
                            Return
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default ReturnModal;