import {useContext} from "react";
import {GlobalModalContext} from "../../utils/modal.jsx";
import ApiRequestData from "../../utils/api.jsx";
import createVariableFormRow from "../../utils/VariableRow.jsx";
import {StateForm} from "../form/StateForm.jsx";
import {setAlert} from "../Alert.jsx";
import FormSubmitButton from "../FormSubmitButton.jsx";

function ModifyCollectionModal({collection, currentVars, refresh}) {
    const varData = new ApiRequestData("/api/category/" + collection.category.id, "GET", false, false);
    const updateVarData = new ApiRequestData(`/api/collections/${collection.id}/variable`, "PUT", true);
    const modalContextProvider = useContext(GlobalModalContext);
    const modifyCollectionContext = modalContextProvider.createContext("Collection.Modify.Modal", null);

    varData.request(null, null, true);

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
                <FormSubmitButton classes="btn btn-outline-success mt-auto ms-2 mb-3" apiRequest={updateVarData}
                                  text={<><i className="bi bi-floppy"></i> Update</>}/>
            </div>
        </StateForm>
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

export default ModifyCollectionModal;