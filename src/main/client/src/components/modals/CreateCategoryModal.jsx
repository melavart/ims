import {useContext, useRef, useState} from "react";
import ApiRequestData from "../../utils/api.jsx";
import FormSubmitButton from "../FormSubmitButton.jsx";
import {getVariableTypeText} from "../../utils/enums.jsx";
import {GlobalModalContext} from "../../utils/modal.jsx";
import FormInput from "../form/FormInput.jsx";
import {setAlert} from "../../utils/alert.jsx";
import StateForm from "../form/StateForm.jsx";
import PropTypes from "prop-types";

function CreateCategoryModal({created}) {
    const [vars, setVars] = useState([]);
    const context = useContext(GlobalModalContext).createContext("Create.Category.Modal", null);
    const createCategoryData = new ApiRequestData("/api/category/", "POST", true);
    const varNameRef = useRef(null);
    const varTypeRef = useRef(null);

    function variableRow(variable) {
        let typeText = getVariableTypeText(variable.type);

        return (<tr key={variable.name}>
            <th scope="row">{variable.name}</th>
            <td>{typeText}</td>
            <td>
                <button className="btn btn-outline-danger text-danger-emphasis" type="button"
                        onClick={() => removeVariable(variable.name)}>
                    <i className="bi bi-trash"></i>
                </button>
            </td>
        </tr>);
    }

    async function createCategory({data}) {
        const name = data.get("categoryName");
        if (name === "" || name == null) {
            setAlert("warning", "You need to enter a name for the category!");
            return false;
        }

        let requestData
        try {
            requestData = {
                name: name,
                variables: vars.map(x => {
                    return {
                        name: x.name,
                        type: Number(x.type)
                    }
                })
            }
        } catch {
            setAlert("error", "Failed to collect your variables. Refresh the page and try again.");
            return false;
        }

        const response = await createCategoryData.request(requestData);

        if (response.success) {
            setVars([]);
            created();
            context.hide();
            setAlert("success", `Create the new category: ${name}`);
            return true;
        } else {
            if (!response.shownError) {
                if (response.status === 409) {
                    setAlert("warning", "The server encountered a conflict. This is probably because a category with this name already exists!");
                } else if (response.status >= 0) {
                    setAlert("error", `Something unexpected went wrong during the request (${response.status})`);
                }
            }

            return false;
        }
    }

    function removeVariable(name) {
        let index = vars.findIndex(x => x.name === name);

        if (index === -1) {
            setAlert("error", "Failed to find variable.");
            console.error("Could not find index for var with name: " + name);
            return;
        }

        const copy = [...vars];
        copy.splice(index, 1);
        setVars(copy);
    }

    function createVariable() {
        const name = varNameRef.current.value;
        const type = varTypeRef.current.value;

        if (type === "-1") {
            setAlert("warning", "A variable type is required to create a variable.")
            return;
        }

        if (name == null || name === "") {
            setAlert("warning", "A variable name is required to create a variable.")
            return;
        }

        for (const variable of vars) {
            if (variable.name.toLowerCase() === name.toLowerCase()) {
                setAlert("warning", "There is already a variable with this name created.")
                return;
            }
        }

        varNameRef.current.value = "";
        varTypeRef.current.value = "-1";

        const newVars = [...vars];
        newVars.push({name: name, type: type});
        setVars(newVars);
    }

    return (<StateForm asyncAction={createCategory}>
            <div className="modal fade" id="borrowModal" tabIndex="-1" aria-labelledby="BorrowModal" aria-hidden="true"
                 ref={context.modalRef}>
                <div className="modal-dialog modal-dialog-scrollable">
                    <div className="modal-content">
                        <div className="modal-header">
                            <h1 className="modal-title fs-5" id="BorrowModal">Create new category</h1>
                            <button type="button" className="btn-close" data-bs-dismiss="modal"
                                    aria-label="Close"></button>
                        </div>
                        <div className="modal-body">
                            <div className="mb-3">
                                <label htmlFor="categoryName" className="form-label">Category name</label>
                                <FormInput type="text" id="categoryName" name="categoryName"/>
                            </div>
                            <hr/>
                            <div className="mb-3">
                                <label htmlFor="categoryName" className="form-label">Variable name</label>
                                <input className="form-control" type="text" id="categoryName" ref={varNameRef}/>
                            </div>
                            <div className="mb-3">
                                <label htmlFor="categoryName" className="form-label">Variable type</label>
                                <select className="form-select" aria-label="Default select example" ref={varTypeRef}>
                                    <option value="-1">Select variable type</option>
                                    <option value="0">Boolean (true/false)</option>
                                    <option value="1">Integer (e.g. 0, 1, 2)</option>
                                    <option value="2">Decimal number (e.g. 0.69, 4.20)</option>
                                    <option value="3">Text</option>
                                </select>
                            </div>
                            <button type="button" className="btn btn-primary w-100" onClick={createVariable}>
                                Create variable
                            </button>
                            <hr/>
                            <table className="table table-hover text-start table-transparent table-body">
                                <thead>
                                <tr>
                                    <th scope="col">Name</th>
                                    <th scope="col">Type</th>
                                    <th></th>
                                </tr>
                                </thead>
                                <tbody>
                                {vars.map(variableRow)}
                                </tbody>
                            </table>
                        </div>
                        <div className="modal-footer">
                            <button type="button" className="btn btn-outline-secondary" data-bs-dismiss="modal">
                                Close
                            </button>
                            <FormSubmitButton apiRequest={createCategoryData}>
                                Create category
                            </FormSubmitButton>
                        </div>
                    </div>
                </div>
            </div>
        </StateForm>
    );
}

CreateCategoryModal.propTypes = {
    created: PropTypes.func.isRequired
}

export default CreateCategoryModal;