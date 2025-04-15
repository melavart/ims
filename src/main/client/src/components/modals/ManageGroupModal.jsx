import {useContext} from "react";
import {GlobalModalContext} from "../../utils/modal.jsx";
import ApiRequestData from "../../utils/api.jsx";
import FormSubmitButton from "../FormSubmitButton.jsx";
import {setAlert} from "../../utils/alert.jsx";
import PropTypes from "prop-types";
import {CollectionDTO} from "../../propTypes/Collection.jsx";

function ManageGroupModal({reload, collection}) {
    const modalContextProvider = useContext(GlobalModalContext);
    const manageModalContext = modalContextProvider.createContext("Manage.Collection.Group.Modal", {
        id: 0
    });

    // TODO: Implement update request (waiting for back-end)
    const updateStateRequest = new ApiRequestData(`/api/collections/${collection.id}/item/bulk`, "PUT", true);

    function submitState(data) {
        const modification = data.get("modification");

        const count = Number.parseInt(modification);
        if (Number.isNaN(count)) {
            setAlert("warning", "The given modification is not a number.");
            return;
        }

        if (Math.abs(count) > 50) {
            setAlert("danger", "You are attempting to make a change bigger than 50! As an error prevention attempt, you can only change the count with 50 at a time.");
            return;
        }

        updateStateRequest.request(modification).then(response => {
            if (response.success) {
                setAlert("success", "Updated the item state");
                reload();
            } else if (!response.shownError) {
                if (response.status === 409) { // TODO: Check after backend update
                    setAlert("danger", `The available items cannot go into the negative!`);
                } else {
                    setAlert("danger", `Failed to update the item state (${response.status})`);
                }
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
                        <h4>Modify item count</h4>
                        <div className="mb-3">
                            <label htmlFor="modification" className="form-label">Return state</label>
                            <input className="form-control" type="number" aria-label="Default select example"
                                   min={-50} max={50} defaultValue={0} id="modification" name="modification">
                            </input>
                        </div>
                        <FormSubmitButton classes="btn btn-outline-primary w-100" apiRequest={updateStateRequest}>
                            Update count
                        </FormSubmitButton>
                        <hr/>
                        <p>
                            The count will be modified with the amount above. This will <b>not</b> be the new count.
                            <br/><br/>
                            Example if you modify it by entering -3, and the collection currently has 10 items, the new
                            count will be 7.
                        </p>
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

ManageGroupModal.propTypes = {
    reload: PropTypes.func.isRequired,
    collection: PropTypes.shape(CollectionDTO).isRequired
}

export default ManageGroupModal;