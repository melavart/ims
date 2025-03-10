import {useRef, useState} from "react";

function CreateCategoryModal({modal}) {
    const [vars, setVars] = useState([]);
    const varNameRef = useRef(null);
    const varTypeRef = useRef(null);

    function VariableRow({variable}) {
        let typeText;

        if (variable.type === "bool") {
            typeText = "Boolean (true/false)";
        } else if (variable.type === "int") {
            typeText = "Integer (e.g. 0, 1, 2)";
        } else if (variable.type === "double") {
            typeText = "Decimal number (e.g. 0.69, 4.20)";
        } else if (variable.type === "string") {
            typeText = "Text";
        } else {
            typeText = "Unknown!"
        }

        return (<tr key={variable.name}>
            <th scope="row">{variable.name}</th>
            <td>{typeText}</td>
        </tr>);
    }

    function createCategory(data) {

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
        console.log("Creating variable");

        const name = varNameRef.current.value;
        const type = varTypeRef.current.value;

        if (type === "null") {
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
        varTypeRef.current.value = "null";

        const newVars = [...vars];
        newVars.push({name: name, type: type});
        setVars(newVars);
    }

    console.log("Vars: " + JSON.stringify(vars));

    return (<div className="modal fade" id="borrowModal" tabIndex="-1" aria-labelledby="BorrowModal" aria-hidden="true"
                 ref={modal.modalRef}>
            <div className="modal-dialog modal-dialog-scrollable">
                <div className="modal-content">
                    <div className="modal-header">
                        <h1 className="modal-title fs-5" id="BorrowModal">Create new category</h1>
                        <button type="button" className="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <form>
                        <div className="modal-body">
                            <div className="mb-3">
                                <label htmlFor="categoryName" className="form-label">Category name</label>
                                <input type="text" className="form-control" id="categoryName" name="name"/>
                            </div>
                            <hr/>
                            <div className="mb-3">
                                <label htmlFor="categoryName" className="form-label">Variable name</label>
                                <input type="text" className="form-control" id="categoryName" ref={varNameRef}/>
                            </div>
                            <div className="mb-3">
                                <label htmlFor="categoryName" className="form-label">Variable type</label>
                                <select className="form-select" aria-label="Default select example" ref={varTypeRef}>
                                    <option value="null">Select variable type</option>
                                    <option value="bool">Boolean (true/false)</option>
                                    <option value="int">Integer (e.g. 0, 1, 2)</option>
                                    <option value="double">Decimal number (e.g. 0.69, 4.20)</option>
                                    <option value="string">Text</option>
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
                            <button type="submit" className="btn btn-outline-primary" data-bs-dismiss="modal"
                                    onSubmit={event => event.preventDefault()}>
                                Create category
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
}

export default CreateCategoryModal;