import {useContext} from "react";
import {GlobalModalContext} from "../../utils/modal.jsx";
import ApiRequestData from "../../utils/api.jsx";
import FormSubmitButton from "../FormSubmitButton.jsx";
import {setAlert} from "../../utils/alert.jsx";
import PropTypes from "prop-types";
import {CollectionDTO} from "../../propTypes/Collection.jsx";

function ManageIndividualModal({reload}) {
    const modalContextProvider = useContext(GlobalModalContext);
    const manageModalContext = modalContextProvider.createContext("Manage.Collection.Individual.Modal", {
        condition: 0,
        id: 0,
        itemCollection: {}
    });

    // TODO: Implement update request (waiting for back-end)
    const updateStateRequest = new ApiRequestData("", "PUT", true);

    function submitState(data) {
        const newState = data.get("itemStateInput");
        let damageInfo = data.get("damageInfoInput");

        if (damageInfo == null || damageInfo === "") {
            damageInfo = "Modified by an administrator";
        }

        console.log({description: damageInfo, damageCondition: newState});

        // TODO: Implement update request (waiting for back-end)
        updateStateRequest.request({description: damageInfo, damageCondition: newState}).then(response => {
            if (response.success) {
                setAlert("success", "Updated the item state");
                reload();
            } else if (!response.shownError) {
                setAlert("danger", `Failed to update the item state (${response.status})`);
            }
        });
    }

    return <div className="modal fade" id="manageModal" tabIndex="-1" aria-labelledby="manageModal" aria-hidden="true"
                ref={manageModalContext.modalRef}>
        <div className="modal-dialog">
            <div className="modal-content">
                <div className="modal-header">
                    <h1 className="modal-title fs-5"
                        id="manageModal">Manage</h1>
                    <button type="button" className="btn-close" data-bs-dismiss="modal"
                            aria-label="Close"></button>
                </div>
                <div className="modal-body">
                    <form action={submitState}>
                        <h4>Modify item state</h4>
                        <div className="mb-3">
                            <label htmlFor="itemStateInput" className="form-label">New state</label>
                            <select className="form-select" aria-label="Default select example"
                                    defaultValue={manageModalContext.data.condition} id="itemStateInput"
                                    name="itemStateInput">
                                <option value="0">Perfect</option>
                                <option value="1">Damaged</option>
                                <option value="2">Broken</option>
                            </select>
                        </div>
                        <div className="mb-3">
                            <label htmlFor="damageInfoInput">Comments</label>
                            <textarea className="form-control" id="damageInfoInput" name="damageInfoInput"
                                      style={{height: "100px"}}>
                            </textarea>
                        </div>
                        <FormSubmitButton classes="btn btn-outline-primary w-100" apiRequest={updateStateRequest}>
                            Update state
                        </FormSubmitButton>
                    </form>
                </div>
                <div className="modal-footer">
                    <button type="button" className="btn btn-outline-secondary" data-bs-dismiss="modal">Close
                    </button>
                </div>
            </div>
        </div>
    </div>;
}

ManageIndividualModal.propTypes = {
    reload: PropTypes.func.isRequired
}

export default ManageIndividualModal;