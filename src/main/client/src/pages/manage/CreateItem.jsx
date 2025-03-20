import {useContext, useState} from "react";
import ApiRequestData from "../../utils/api.jsx";
import {setAlert} from "../../components/Alert.jsx";
import {GlobalContext} from "../Layout.jsx";
import ErrorPage from "../ErrorPage.jsx";

function createFormRow(variable) {
    const name = "var-" + variable.id;
    if (variable.type === 0) {
        return (<div className="mb-3">
            <label className="form-label">{variable.name} (Boolean)</label>
            <select className="form-select" name={name}>
                <option value="null">No value (indeterminate)</option>
                <option value="true">True</option>
                <option value="false">False</option>
            </select>
        </div>);
    }

    if (variable.type === 1) {
        return (<div className="mb-3">
            <label className="form-label">{variable.name} (Integer)</label>
            <input type="number" className="form-control" name={name}/>
        </div>);
    }

    if (variable.type === 2) {
        return (<div className="mb-3">
            <label className="form-label">{variable.name} (Decimal number)</label>
            <input type="number" step="any" className="form-control" name={name}/>
        </div>);
    }

    if (variable.type === 3) {
        return (<div className="mb-3">
            <label className="form-label">{variable.name} (Text)</label>
            <input type="text" className="form-control" name={name}/>
        </div>);
    }

    return <></>;
}

function CreateItem() {
    const session = useContext(GlobalContext).session;
    const categoryData = new ApiRequestData("/api/category/", "GET", false, false);
    const variableData = new ApiRequestData("/api/category/", "GET", true);
    const createData = new ApiRequestData("/api/collections/", "POST", true);
    const [collectionType, setCollectionType] = useState("1");
    const [categorySelected, setCategorySelected] = useState("null");

    if (!session.isAdmin()) {
        return <ErrorPage status={403}/>
    }

    function createItemCollection(data) {
        const collectionName = data.get("collectionName");

        if (collectionName == null || collectionName === "") {
            setAlert("warning", "Item collections require a name.");
            return;
        }

        if (data.get("vendor") == null || data.get("vendor") === "") {
            setAlert("warning", "Item collections require a vendor.");
            return;
        }

        if (data.get("room") == null || data.get("room") === "") {
            setAlert("warning", "Item collections require a room.");
            return;
        }

        // TODO: Add quantity and mode
        let requestBody = {
            name: data.get("collectionName"),
            description: data.get("description"),
            vendor: data.get("vendor"),
            room: data.get("room"),
            position: data.get("position"),
        }

        try {
            requestBody.type = Number(collectionType);
        } catch {
            setAlert("error", "An unexpected error occurred.");
        }

        if (collectionType === "0" || collectionType === "1") {
            let count;
            try {
                count = Number(data.get("initialCount"));
                if (!Number.isInteger(count)) {
                    setAlert("warning", "Only whole numbers are allowed for the initial count.");
                    return;
                }
            } catch {
                setAlert("warning", "The initial count is not a number.");
                return;
            }

            if (collectionType === "0") {
                requestBody.items = Array(count).fill({condition: 0});
            } else if (collectionType === "1") {
                requestBody.totalQuantity = count;
                requestBody.availableQuantity = count;
            }
        }

        const variables = [];
        if (variableData.hasData()) {
            for (const variable of variableData.response().variables) {
                const value = data.get("var-" + variable.id);
                if (value == null || value === "" || value === "null") {
                    console.log(variable.name + " has no value!"); // TODO: remove this after testing
                    continue;
                }

                const varInfo = {id: variable.id, type: variable.type};
                if (variable.type === 0) {
                    if (value === "true") {
                        varInfo.value = true;
                    } else if (value === "false") {
                        varInfo.value = false;
                    }
                } else if (variable.type === 1) {
                    try {
                        const number = Number(value);
                        if (!Number.isInteger(number)) {
                            setAlert("warning", `The input for variable ${variable.name} is not an integer.`);
                            return;
                        }
                        varInfo.value = number;
                    } catch {
                        setAlert("warning", `The input for variable ${variable.name} is not an integer.`);
                        return;
                    }
                } else if (variable.type === 2) {
                    try {
                        varInfo.value = Number(value);
                    } catch {
                        setAlert("warning", `The input for variable ${variable.name} is not an integer.`);
                        return;
                    }
                } else if (variable.type === 3) {
                    varInfo.value = value;
                }

                variables.push(varInfo);
            }
        }

        requestBody.variables = variables;
        createData.request(requestBody).then(response => {
            if (response.success) {
                setAlert("success", `Created the new item collection: ${collectionName}`);
            } else if (response.status >= 0) {
                setAlert("error", `Could not create the new item collection (${response.status})`);
            }
        });
    }

    function showVariables() {
        if (categorySelected === "null") {
            return <>
                <h3>No additional variables</h3>
                <p>
                    You don't have a category selected. So no additional variables are needed.
                </p>
            </>;
        }

        if (variableData.hasData()) {
            if (variableData.response().variables.length === 0) {
                return <>
                    <h3>No additional variables</h3>
                    <p>
                        This category does not have any additional variables.
                    </p>
                </>;
            }

            return variableData.response().variables.map(createFormRow);
        }

        if (variableData.hasFailed()) {
            return <>
                <h3>No additional variables</h3>
                <p className="text-danger-emphasis">
                    Failed to load the additional variables. Refresh the page and try again.
                </p>
            </>;
        }

        return <>
            <h3>Loading variables</h3>
            <p>
                The variables are still loading. This may take a minute.
            </p>
        </>;
    }

    function selectCategory(ev) {
        if (ev.target.value === "null") { // When deselecting, just remove the data
            setCategorySelected("null");
            variableData.clear();
            return;
        }

        // Request the data for this category
        variableData.request(null, ev.target.value, true).then(response => {
            if (!response.success && response.status > 0) {
                if (!categoryData.hasData()) {
                    setAlert("error", `Failed to load information for the category (${response.status})`)
                } else {
                    const selected = categoryData.response().find(x => x.id.toString() === ev.target.value);

                    if (selected == null) {
                        setAlert("error", `Failed to load information for unknown category (${response.status})`)
                    } else {
                        setAlert("error", `Failed to load information for category ${selected.name} (${response.status})`)
                    }
                }
            }
        });
        setCategorySelected(ev.target.value)
    }

    function typeInfo() {
        if (collectionType === "2") {
            return <>
                <h3>No count information</h3>
                <p>
                    For items with infinite amounts, no initial item count is needed.
                </p>
            </>;
        }

        return (<div className="mb-3">
            <label className="form-label">Initial item count*</label>
            <input type="number" className="form-control" name="initialCount"/>
        </div>);
    }

    categoryData.request(null, null, true).then(
        response => {
            if (!response.success && response.status >= -1) {
                setAlert("error", `Failed to load the page information (${response.status}). 
                Refresh the page to try again.`);
            }
        }
    );

    return (<div className="contents">
        <h1 className="modal-title fs-5" id="CreateItemModal">Create new item collection</h1>
        <form action={createItemCollection}>
            <div className="mb-3">
                <label className="form-label">Item collection name*</label>
                <input type="text" className="form-control" name="collectionName" required/>
            </div>
            <div className="mb-3">
                <label className="form-label">Description</label>
                <textarea className="form-control" name="description" rows="3"></textarea>
            </div>
            <div className="mb-3">
                <label className="form-label">Vendor*</label>
                <input type="text" className="form-control" name="vendor" required/>
            </div>
            <div className="mb-3">
                <label className="form-label">Room*</label>
                <input type="text" className="form-control" name="room" required/>
            </div>
            <div className="mb-3">
                <label className="form-label">Position of item within room (for example, shelf label)</label>
                <input type="text" className="form-control" name="position"/>
            </div>
            <div className="mb-3">
                <label className="form-label">Collection type*</label>
                <select className="form-select" value={collectionType} required
                        onChange={ev => setCollectionType(ev.target.value)}>
                    <option value="0">Unique (individual items)</option>
                    <option value="1">Bulk</option>
                    {/*<option value="2">Infinite (not counted)</option>*/}
                </select>
            </div>
            <div className="mb-3">
                <label className="form-label">Category*</label>
                <select className="form-select" value={categorySelected}
                        onChange={selectCategory} required>
                    {
                        categoryData.hasData() ?
                            <>
                                <option value="null">No category</option>
                                {categoryData.response().map(x => <option value={x.id}
                                                                          key={x.id}>{x.name}</option>)}
                            </> :
                            <option value="null">Not loaded yet</option>
                    }
                </select>
            </div>
            <hr/>
            {typeInfo()}
            <hr/>
            {showVariables()}
            <hr/>
            <button type="submit" className="btn btn-primary w-100">Create item collection</button>
        </form>
    </div>);
}

export default CreateItem;