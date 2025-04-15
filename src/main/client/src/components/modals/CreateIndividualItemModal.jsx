import ApiRequestData from "../../utils/api.jsx";
import {useContext} from "react";
import {GlobalModalContext} from "../../utils/modal.jsx";
import FormSubmitButton from "../FormSubmitButton.jsx";
import StateForm from "../form/StateForm.jsx";
import {setAlert} from "../../utils/alert.jsx";
import PropTypes from "prop-types";
import {CollectionDTO} from "../../propTypes/Collection.jsx";

function CreateIndividualItemModal({reload, collection}) {
    const modalContextProvider = useContext(GlobalModalContext);
    const context = modalContextProvider.createContext("Manage.Collection.Create.Modal", null);
    const addItemRequest = new ApiRequestData(`/api/collections/${collection.id}/item/unique`, "POST", true);

    async function createItem({data}) {
        const response = await addItemRequest.request({condition: data.get('itemStateInput')}); // TODO: Check after backend update

        if (response.success) {
            setAlert("success", "Crated the new item");
            reload();
            context.hide();
        } else if (!response.shownError) {
            setAlert("danger", `Failed to create the item (${response.status})`);
            reload();
        }

        return false;
    }

    return <StateForm asyncAction={createItem}>
        <div className="modal fade" id="manageModal" tabIndex="-1" aria-labelledby="manageModal" aria-hidden="true"
             ref={context.modalRef}>
            <div className="modal-dialog">
                <div className="modal-content">
                    <div className="modal-header">
                        <h1 className="modal-title fs-5"
                            id="manageModal">Manage</h1>
                        <button type="button" className="btn-close" data-bs-dismiss="modal"
                                aria-label="Close"></button>
                    </div>
                    <div className="modal-body">
                        <h4>Create new item</h4>
                        <div className="mb-3">
                            <label htmlFor="itemStateInput" className="form-label">Initial item state</label>
                            <select className="form-select" aria-label="Default select example"
                                    defaultValue={"0"} id="itemStateInput"
                                    name="itemStateInput">
                                <option value="0">Perfect</option>
                                <option value="1">Damaged</option>
                                <option value="2">Broken</option>
                            </select>
                        </div>
                    </div>
                    <div className="modal-footer">
                        <button type="button" className="btn btn-outline-secondary" data-bs-dismiss="modal">
                            Close
                        </button>
                        <FormSubmitButton apiRequest={addItemRequest}>Create item</FormSubmitButton>
                    </div>
                </div>
            </div>
        </div>
    </StateForm>;
}

CreateIndividualItemModal.propTypes = {
    reload: PropTypes.func.isRequired,
    collection: PropTypes.shape(CollectionDTO).isRequired
}

export default CreateIndividualItemModal;