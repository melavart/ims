import {useRef, useState} from "react";
import ApiRequestData from "../../utils/api.jsx";

function CreateCategoryModal({modal, created}) {
    const [vars, setVars] = useState([]);
    const createCategoryData = new ApiRequestData("/api/category/", "POST", true);
    const varNameRef = useRef(null);
    const varTypeRef = useRef(null);

    function VariableRow({variable}) {
        let typeText;

        if (variable.type === "0") {
            typeText = "Boolean (true/false)";
        } else if (variable.type === "1") {
            typeText = "Integer (e.g. 0, 1, 2)";
        } else if (variable.type === "2") {
            typeText = "Decimal number (e.g. 0.69, 4.20)";
        } else if (variable.type === "3") {
            typeText = "Text";
        } else {
            typeText = "Unknown!"
        }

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

    function createCategory(data) {
        const name = data.get("categoryName");
        if (name === "" || name == null) {
            console.log("no name!")
            return;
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
            return;
        }

        createCategoryData.request(requestData).then(response => {
            if (response.success) {
                setVars([]);
                created();
            } else {
                console.error("Failed request!")
            }
        })
    }

    function removeVariable(name) {
        let index = vars.indexOf(x => x.name === name);

        if (index === -1) {
            console.error("Could not find index for var with name: " + name);
        }

        const copy = [...vars];
        copy.splice(index, 1);
        setVars(copy);
    }

    function createVariable() {
        const name = varNameRef.current.value;
        const type = varTypeRef.current.value;

        if (type === "-1") {
            console.error("Invalid variable type selected!");
            return;
        }

        if (name == null || name === "") {
            console.error("No variable name given!");
            return;
        }

        for (const variable of vars) {
            if (variable.name.toLowerCase() === name.toLowerCase()) {
                return;
            }
        }

        varNameRef.current.value = "";
        varTypeRef.current.value = "-1";

        const newVars = [...vars];
        newVars.push({name: name, type: type});
        setVars(newVars);
    }

    return (<form action={createCategory}>
            <div className="modal fade" id="borrowModal" tabIndex="-1" aria-labelledby="BorrowModal" aria-hidden="true"
                 ref={modal.modalRef}>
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
                                <input type="text" className="form-control" id="categoryName" name="categoryName"/>
                            </div>
                            <hr/>
                            <div className="mb-3">
                                <label htmlFor="categoryName" className="form-label">Variable name</label>
                                <input type="text" className="form-control" id="categoryName" ref={varNameRef}/>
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
                                {vars.map(variable => <VariableRow variable={variable}/>)}
                                </tbody>
                            </table>
                        </div>
                        <div className="modal-footer">
                            <button type="button" className="btn btn-outline-secondary" data-bs-dismiss="modal">
                                Close
                            </button>
                            {createCategoryData.isRequesting() ?
                                <button type="button" className="btn btn-outline-primary" disabled>
                                    <span className="spinner-border spinner-border-sm me-2" aria-hidden="true"></span>
                                    <span role="status">Processing...</span>
                                </button> :
                                <button type="submit" className="btn btn-outline-primary"
                                        onSubmit={event => event.preventDefault()}>
                                    Create category
                                </button>}
                        </div>
                    </div>
                </div>
            </div>
        </form>
    );
}

export default CreateCategoryModal;