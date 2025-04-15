import {useContext} from "react";
import {GlobalModalContext} from "../../utils/modal.jsx";
import ApiRequestData from "../../utils/api.jsx";
import createVariableFormRow from "../../utils/VariableRow.jsx";
import StateForm from "../form/StateForm.jsx";
import FormSubmitButton from "../FormSubmitButton.jsx";
import FormSelect from "../form/FormSelect.jsx";
import FormInput from "../form/FormInput.jsx";
import FormTextArea from "../form/FormTextArea.jsx";
import {setAlert} from "../../utils/alert.jsx";
import PropTypes from "prop-types";
import {CollectionDTO} from "../../propTypes/Collection.jsx";
import {TypeVarDTO} from "../../propTypes/Vars.jsx";

function ModifyCollectionModal({collection, currentVars, refresh}) {
    const projectData = new ApiRequestData("/api/projects/", "GET", false, false);
    const varData = new ApiRequestData("/api/category/" + collection.category.id, "GET", false, false);
    const updateVarData = new ApiRequestData(`/api/collections/${collection.id}/variable`, "PUT", true);
    const updateCollectionData = new ApiRequestData(`/api/collections/collection/${collection.id}`, "PUT", true);
    const modalContextProvider = useContext(GlobalModalContext);
    const modifyCollectionContext = modalContextProvider.createContext("Collection.Modify.Modal", null);

    varData.request(null, null, true);
    projectData.request(null, null, true);

    function variableModifier(variable) {
        const currentVar = currentVars.find(x => x.typeVar.id.variableId === variable.id);
        let currentValue = null;
        if (currentVar != null) {
            currentValue = currentVar.typeVar.value;
        }

        async function changeVariable({data, state}) {
            const name = "var-" + variable.id;
            const value = data.get(name);
            let jsonValue = null;

            // If the value is not null, try to get the JSON value
            if (value && value !== "null") {
                if (variable.type === 0) {
                    if (value === "true") {
                        jsonValue = true;
                    } else if (value === "false") {
                        jsonValue = false;
                    }
                } else if (variable.type === 1) {
                    try {
                        const number = Number(value);
                        if (!Number.isInteger(number)) {
                            setAlert("warning", `The input for variable ${variable.name} is not an integer.`);
                            return false;
                        }
                        jsonValue = number;
                    } catch {
                        setAlert("warning", `The input for variable ${variable.name} is not an integer.`);
                        return false;
                    }
                } else if (variable.type === 2) {
                    try {
                        jsonValue = Number(value);
                    } catch {
                        setAlert("warning", `The input for variable ${variable.name} is not an integer.`);
                        return false;
                    }
                } else if (variable.type === 3) {
                    jsonValue = value;
                }
            }

            const response = await updateVarData.request({
                type: variable.type,
                value: jsonValue,
                id: {
                    itemId: collection.id,
                    variableId: variable.id
                }
            });

            if (!response.success) {
                if (!response.shownError) {
                    setAlert("danger", `Failed to update the variable (${response.status})`);
                }

                return false;
            }

            setAlert("success", `Set the variable ${variable.name} to ${jsonValue}`);
            state.setFullState({[name]: jsonValue});
            refresh();
            return false;
        }

        return <StateForm asyncAction={changeVariable}>
            <div className="d-flex">
                <div className="flex-grow-1">
                    {createVariableFormRow(variable, currentValue)}
                </div>
                <FormSubmitButton classes="btn btn-outline-success mt-auto ms-2 mb-3" apiRequest={updateVarData}>
                    <i className="bi bi-floppy"></i> Update
                </FormSubmitButton>
            </div>
        </StateForm>
    }

    async function updateCollection({data}) {
        // TODO: Check with backend
        if (data.get("project") === "error") {
            setAlert("danger", "Please wait for the projects to load!");
            return;
        }

        const requestBody = {
            name: data.get("collectionName"),
            description: data.get("description"),
            vendor: data.get("vendor"),
            room: data.get("room"),
            position: data.get("position"),
            project: data.get("project") === "null" ? null : {id: data.get("project")}
        }

        const result = await updateCollectionData.request(requestBody);

        if (!result.success) {
            if (!result.shownError) {
                setAlert("danger", `Failed to update information (${result.status})`);
            }

            return false;
        }

        setAlert("success", "Updated the collection information");
        refresh();
        return true;
    }

    return <div className="modal fade" id="modifyCollection" tabIndex="-1" aria-labelledby="modifyCollection"
                aria-hidden="true" ref={modifyCollectionContext.modalRef}>
        <div className="modal-dialog">
            <div className="modal-content">
                <div className="modal-header">
                    <h1 className="modal-title fs-5" id="modifyCollection">Modify: {collection.name}</h1>
                    <button type="button" className="btn-close" data-bs-dismiss="modal"
                            aria-label="Close"></button>
                </div>
                <div className="modal-body">
                    <h4>Basic information</h4>
                    <StateForm asyncAction={updateCollection}>
                        <div className="mb-3">
                            <label className="form-label">Name</label>
                            <FormInput type="text" defaultValue={collection.name} required={true}
                                       name="collectionName"/>
                        </div>
                        <div className="mb-3">
                            <label className="form-label">Description</label>
                            <FormTextArea defaultValue={collection.description} name="description" rows="3"/>
                        </div>
                        <div className="mb-3">
                            <label className="form-label">Vendor</label>
                            <FormInput type="text" defaultValue={collection.vendor} name="vendor"/>
                        </div>
                        <div className="mb-3">
                            <label className="form-label">Room</label>
                            <FormInput type="text" defaultValue={collection.room} name="room"/>
                        </div>
                        <div className="mb-3">
                            <label className="form-label">Position of item within room (for example a shelf
                                label)</label>
                            <FormInput type="text" defaultValue={collection.position} name="position"/>
                        </div>
                        <div className="mb-3">
                            <label className="form-label">Project</label>
                            <FormSelect defaultValue={collection.project == null ? "null" : collection.project.id}
                                        required={true}
                                        name="project">
                                {
                                    projectData.hasData() ?
                                        <>
                                            <option value="null">No project selected</option>
                                            {projectData.response().map(x => <option key={x.id}
                                                                                     value={x.id}>{x.name}</option>)}
                                        </> :
                                        <option value="error">Loading projects...</option>
                                }
                            </FormSelect>
                        </div>
                        <FormSubmitButton apiRequest={updateCollectionData} classes="btn btn-outline-primary w-100">
                            Apply modifications
                        </FormSubmitButton>
                    </StateForm>
                    <hr/>
                    <h4>Variables</h4>
                    {
                        varData.hasData() ?
                            varData.response().variables.map(variableModifier) :
                            <p>
                                {varData.hasFailed() ?
                                    `Failed to load variable information ${varData.status()}` :
                                    "Loading variable information..."}
                            </p>
                    }
                </div>
                <div className="modal-footer">
                    <button type="button" className="btn btn-outline-secondary" data-bs-dismiss="modal">
                        Close
                    </button>
                </div>
            </div>
        </div>
    </div>;
}

ModifyCollectionModal.propTypes = {
    refresh: PropTypes.func.isRequired,
    collection: PropTypes.shape(CollectionDTO).isRequired,
    currentVars: PropTypes.arrayOf(PropTypes.shape(TypeVarDTO)).isRequired
}

export default ModifyCollectionModal;