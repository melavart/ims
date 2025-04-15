import {Link, useNavigate, useParams} from "react-router-dom";
import ApiRequestData from "../../../utils/api.jsx";
import {getVariableTypeText} from "../../../utils/enums.jsx";
import FormSubmitButton from "../../../components/FormSubmitButton.jsx";
import ErrorPage from "../../ErrorPage.jsx";
import ConfirmationModal from "../../../components/modals/ConfirmationModal.jsx";
import {useContext} from "react";
import {GlobalContext} from "../../Layout.jsx";
import StateForm from "../../../components/form/StateForm.jsx";
import FormSelect from "../../../components/form/FormSelect.jsx";
import FormInput from "../../../components/form/FormInput.jsx";
import {setAlert} from "../../../utils/alert.jsx";
import PropTypes from "prop-types";

function Variables({categoryId, apiData, retrieve}) {
    const deleteVarRequest = new ApiRequestData("/api/category/" + categoryId, "DELETE", true);

    function deleteVar(id) {
        deleteVarRequest.request(null, "/" + id).then(response => {
            if (response.success) {
                retrieve(true);
                setAlert("success", `Deleted the variable [${id}]`);
            } else {
                if (response.status < 0 || response.shownError) {
                    return;
                }

                // TODO: Add better response checks based on the API
                setAlert("error", "Something unexpected went wrong during the request");
            }
        })
    }

    function variableRow(variable) {
        return (<tr key={variable.name}>
            <th scope="row">{variable.name}</th>
            <td>{getVariableTypeText(variable.type)}</td>
            <td>
                <button className="btn btn-outline-danger text-danger-emphasis" type="button"
                        onClick={() => deleteVar(variable.id)}>
                    <i className="bi bi-trash"></i>
                </button>
            </td>
        </tr>);
    }

    if (apiData.hasData()) {
        let data = apiData.response().variables;

        if (data.length === 0) {
            return (<div className="text-center">
                <h3>No variables</h3>
                <p>
                    This category does not have any variables yet.
                </p>
            </div>);
        }

        return data.map(variable => variableRow(variable, apiData, deleteVarRequest));
    }

    if (apiData.isRequesting()) {
        return (<tr>
            <td><span className="placeholder col-4"></span></td>
            <td><span className="placeholder col-4"></span></td>
            <td><span className="placeholder col-4"></span></td>
        </tr>);
    }

    return (<></>);
}

Variables.propTypes = {
    categoryId: PropTypes.number.isRequired,
    apiData: PropTypes.instanceOf(ApiRequestData).isRequired,
    retrieve: PropTypes.func.isRequired
}

function ViewCategory() {
    const session = useContext(GlobalContext).session;
    const params = useParams();
    const navigate = useNavigate();

    if (!session.isAdmin()) {
        return <ErrorPage status={403}/>
    }

    if (params.id == null) {
        return <ErrorPage status={400} returnUrl="/manage/categories"/>
    }

    const id = parseInt(params.id);
    if (isNaN(id)) {
        return <ErrorPage status={400} returnUrl="/manage/categories"/>
    }

    const apiData = new ApiRequestData("/api/category/" + id, "GET", false, false);
    const createVarRequest = new ApiRequestData("/api/category/" + id, "POST", true);
    const deleteCategoryRequest = new ApiRequestData("/api/category/" + id, "DELETE", true);

    function retrieveData(force = false) {
        apiData.request(null, null, true, force).then(response => {
            if (!response.success && response.status >= -1 && !response.shownError) {
                setAlert("error", `Failed to load the page information (${response.status}). 
                Refresh the page to try again.`);
            }
        });
    }

    retrieveData();

    async function createVar({data}) {
        const name = data.get("varName");
        const type = data.get("varType");

        if (name == null || name === "") {
            setAlert("warning", "Name is required for variables.");
            return false;
        }

        if (type === "-1") {
            setAlert("warning", "Type is required for variables.");
            return false;
        }

        let requestData;
        try {
            requestData = {
                name: name,
                type: Number(type)
            }
        } catch {
            setAlert("error", "Failed to collect your variables. Refresh the page and try again.");
            return false;
        }

        const response = await createVarRequest.request(requestData);

        if (response.success) {
            retrieveData(true);
            setAlert("success", "Created the new variable");
            return true;
        } else {
            if (response.status < 0 || response.shownError) {
                return false;
            }

            // TODO: Add better response checks based on the API
            setAlert("error", "Something unexpected went wrong during the request");
            return false;
        }
    }

    function finishedDeleting(success) {
        if (success) {
            setAlert("success", "Deleted the category.");
            navigate("/manage/categories");
        }
    }

    if (apiData.hasFailed()) {
        return <ErrorPage status={apiData.status()} returnUrl="/manage/categories"/>
    }

    return (<div className="contents">
        <div className="d-flex flex-row">
            <Link className="btn btn-outline-primary align-self-center me-4" to="/manage/categories">
                <i className="bi bi-arrow-left-circle me-2"></i>
                Return
            </Link>
            {apiData.hasData() ?
                <h1 className="fw-bold mx-auto">{apiData.response().name}</h1> :
                <h1 className="fw-bold mx-auto">
                    <div className="spinner-border text-primary me-2" role="status"></div>
                    <span role="status">Loading information...</span>
                </h1>
            }
        </div>
        <div className="d-flex justify-content-center flex-column flex-md-row py-4">
            <div className="col-10 col-md-4 mx-3 mb-3">
                <StateForm asyncAction={createVar}>
                    <div className="mb-3">
                        <label htmlFor="categoryName" className="form-label">Variable name</label>
                        <FormInput type="text" id="categoryName" name="varName"/>
                    </div>
                    <div className="mb-3">
                        <label htmlFor="varType" className="form-label">Variable type</label>
                        <FormSelect name="varType">
                            <option value="-1">Select variable type</option>
                            <option value="0">Boolean (true/false)</option>
                            <option value="1">Integer (e.g. 0, 1, 2)</option>
                            <option value="2">Decimal number (e.g. 0.69, 4.20)</option>
                            <option value="3">Text</option>
                        </FormSelect>
                    </div>
                    <FormSubmitButton apiRequest={createVarRequest} classes="btn btn-outline-primary w-100">
                        Create variable
                    </FormSubmitButton>
                </StateForm>
                <hr/>
                <ConfirmationModal buttonText="Delete category" buttonClasses="btn btn-outline-danger w-100"
                                   apiHelper={deleteCategoryRequest} onCompleted={finishedDeleting}>
                    Are you sure you want to <b>permanently</b> delete this category.
                    This will unlink <i>all</i> item groups from this category.
                </ConfirmationModal>
            </div>
            <div className="vr d-none d-md-block"></div>
            <div className="col-10 col-md-6 mx-3 mb-3">
                <table className="table table-hover">
                    <thead>
                    <tr>
                        <th scope="col">Variable name</th>
                        <th scope="col">Type</th>
                        <th scope="col"></th>
                    </tr>
                    </thead>
                    <tbody>
                    <Variables apiData={apiData} categoryId={params.id} retrieve={retrieveData}/>
                    </tbody>
                </table>
            </div>
        </div>
    </div>);
}

export default ViewCategory;