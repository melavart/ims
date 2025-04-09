import {useContext, useState} from "react";
import ApiRequestData from "../../utils/api.jsx";
import {setAlert} from "../../components/Alert.jsx";
import {GlobalContext} from "../Layout.jsx";
import ErrorPage from "../ErrorPage.jsx";
import FormSubmitButton from "../../components/FormSubmitButton.jsx";
import CategorySelector from "../../utils/category.jsx";
import {StateForm} from "../../components/form/StateForm.jsx";
import FormInput from "../../components/form/FormInput.jsx";
import FormTextArea from "../../components/form/FormTextArea.jsx";
import FormSelect from "../../components/form/FormSelect.jsx";
import ToolTip from "../../components/ToolTip.jsx";
import {GlobalModalContext, ModalContextProvider} from "../../utils/modal.jsx";
import CollectionTypeInfoModal from "../../components/modals/CollectionTypeInfoModal.jsx";
import ShowModalButton from "../../components/modals/ShowModal.jsx";

function createFormRow(variable) {
    const name = "var-" + variable.id;
    if (variable.type === 0) {
        return (<div className="mb-3">
            <label className="form-label">{variable.name} (Boolean)</label>
            <FormSelect className="form-select" name={name}>
                <option value="null">No value (indeterminate)</option>
                <option value="true">True</option>
                <option value="false">False</option>
            </FormSelect>
        </div>);
    }

    if (variable.type === 1) {
        return (<div className="mb-3">
            <label className="form-label">{variable.name} (Integer)</label>
            <FormInput type="number" className="form-control" name={name}/>
        </div>);
    }

    if (variable.type === 2) {
        return (<div className="mb-3">
            <label className="form-label">{variable.name} (Decimal number)</label>
            <FormInput type="number" step="any" className="form-control" name={name}/>
        </div>);
    }

    if (variable.type === 3) {
        return (<div className="mb-3">
            <label className="form-label">{variable.name} (Text)</label>
            <FormInput type="text" className="form-control" name={name}/>
        </div>);
    }

    return <></>;
}

function CreateItem() {
    const session = useContext(GlobalContext).session;
    const modalContext = new ModalContextProvider();
    const categorySelector = new CategorySelector();
    const projectData = new ApiRequestData("/api/projects/", "GET", false, false);
    const createData = new ApiRequestData("/api/collections/", "POST", true);
    const [collectionType, setCollectionType] = useState("1");

    if (!session.isAdmin()) {
        return <ErrorPage status={403}/>
    }

    projectData.request(null, null, true).then(response => {
        if (!response.success && response.status > 0 && !response.shownError) {
            setAlert("error", `Something went wrong while loading the projects (${response.status})`)
        }
    });

    async function createItemCollection({data}) {
        const collectionName = data.get("collectionName");

        if (collectionName == null || collectionName === "") {
            setAlert("warning", "Item collections require a name.");
            return false;
        }

        const categoryId = parseInt(categorySelector.categorySelected);
        if (Number.isNaN(categoryId)) {
            setAlert("warning", "Item collections require a category.");
            return false;
        }

        let project = data.get("project");
        if (project === "error") {
            setAlert("warning", "Cannot create an item while project list is not loaded yet.");
            return false;
        }

        if (project === "null") {
            project = null;
        }

        let requestBody = {
            name: data.get("collectionName"),
            description: data.get("description"),
            vendor: data.get("vendor"),
            room: data.get("room"),
            position: data.get("position"),
            categoryId: categoryId,
            projectId: project
        }

        try {
            requestBody.type = Number(collectionType);
        } catch {
            setAlert("error", "An unexpected error occurred.");
            return false;
        }

        if (collectionType === "0" || collectionType === "1") {
            let count;
            try {
                count = Number(data.get("initialCount"));
                if (!Number.isInteger(count)) {
                    setAlert("warning", "Only whole numbers are allowed for the initial count.");
                    return false;
                }
            } catch {
                setAlert("warning", "The initial count is not a number.");
                return false;
            }

            requestBody.totalQuantity = count;
        }

        const variables = [];
        if (categorySelector.variableData.hasData()) {
            for (const variable of categorySelector.variableData.response().variables) {
                const value = data.get("var-" + variable.id);
                if (value == null || value === "" || value === "null") {
                    continue;
                }

                const varInfo = {id: {variableId: variable.id}, type: variable.type};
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
                            return false;
                        }
                        varInfo.value = number;
                    } catch {
                        setAlert("warning", `The input for variable ${variable.name} is not an integer.`);
                        return false;
                    }
                } else if (variable.type === 2) {
                    try {
                        varInfo.value = Number(value);
                    } catch {
                        setAlert("warning", `The input for variable ${variable.name} is not an integer.`);
                        return false;
                    }
                } else if (variable.type === 3) {
                    varInfo.value = value;
                }

                variables.push({typeVar: varInfo});
            }
        }

        requestBody.variables = variables;
        const response = await createData.request(requestBody);

        if (response.success) {
            setAlert("success", `Created the new item collection: ${collectionName}`);
            return true;
        }

        if (!response.shownError) {
            if (response.status === 409) {
                setAlert("warning", "The server encountered a conflict. This is probably because a collection with this name already exists!");
            } else if (response.status >= 0) {
                setAlert("error", `Could not create the new item collection (${response.status})`);
            }
        }

        return false;
    }

    function showVariables() {
        if (categorySelector.categorySelected === "null") {
            return <>
                <h3>Please select a category</h3>
                <p>
                    Please select a category in order to view the variables here.
                </p>
            </>;
        }

        if (categorySelector.variableData.hasData()) {
            if (categorySelector.variableData.response().variables.length === 0) {
                return <>
                    <h3>No additional variables</h3>
                    <p>
                        This category does not have any additional variables.
                    </p>
                </>;
            }

            return categorySelector.variableData.response().variables.map(createFormRow);
        }

        if (categorySelector.variableData.hasFailed()) {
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
            <FormInput type="number" className="form-control" name="initialCount" required/>
        </div>);
    }

    return (<div className="contents">
        <h1 className="modal-title fs-5" id="CreateItemModal">Create new item collection</h1>
        <StateForm asyncAction={createItemCollection}>
            <div className="mb-3">
                <label className="form-label">Item collection name*</label>
                <FormInput type="text" className="form-control" name="collectionName" required/>
            </div>
            <div className="mb-3">
                <label className="form-label">Description</label>
                <FormTextArea className="form-control" name="description" rows="3"></FormTextArea>
            </div>
            <div className="mb-3">
                <label className="form-label">Vendor</label>
                <FormInput type="text" className="form-control" name="vendor"/>
            </div>
            <div className="mb-3">
                <label className="form-label">Room</label>
                <FormInput type="text" className="form-control" name="room"/>
            </div>
            <div className="mb-3">
                <label className="form-label">Position of item within room (for example a shelf label)</label>
                <FormInput type="text" className="form-control" name="position"/>
            </div>
            <div className="mb-3">
                <label className="form-label">
                    <GlobalModalContext.Provider value={modalContext}>
                        <CollectionTypeInfoModal/>
                        Collection type*
                        <ToolTip
                            title={"Show explanation"}>
                            <button type="button" className="btn ms-2 p-0"
                                    onClick={() => modalContext.getContext("CollectionType.Info.Modal").show()}>
                                <i className="bi bi-info-circle"></i>
                            </button>
                        </ToolTip>
                    </GlobalModalContext.Provider>
                </label>
                <select className="form-select" value={collectionType} required
                        onChange={ev => setCollectionType(ev.target.value)}>
                    <option value="0">Unique (individual items)</option>
                    <option value="1">Bulk</option>
                    <option value="2">Infinite</option>
                </select>
            </div>
            <div className="mb-3">
                <label className="form-label">Category*</label>
                {categorySelector.selectorDropdown()}
            </div>
            <div className="mb-3">
                <label className="form-label">Project*</label>
                <FormSelect className="form-select" value={collectionType} required={true} name={"project"}>
                    {
                        projectData.hasData() ?
                            <>
                                <option value="null">No project selected</option>
                                {projectData.response().map(x => <option key={x.id} value={x.id}>{x.name}</option>)}
                            </> :
                            <option value="error">Loading projects...</option>
                    }
                </FormSelect>
            </div>
            <hr/>
            {typeInfo()}
            <hr/>
            {showVariables()}
            <hr/>
            <FormSubmitButton text="Create item collection" apiRequest={createData} classes="w-100"/>
        </StateForm>
    </div>);
}

export default CreateItem;