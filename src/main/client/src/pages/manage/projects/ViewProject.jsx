import {useContext} from "react";
import {GlobalContext} from "../../Layout.jsx";
import {Link, useNavigate, useParams} from "react-router-dom";
import ErrorPage from "../../ErrorPage.jsx";
import ConfirmationModal from "../../../components/modals/ConfirmationModal.jsx";
import ApiRequestData from "../../../utils/api.jsx";
import {setAlert} from "../../../components/Alert.jsx";

function ViewProject() {
    const session = useContext(GlobalContext).session;
    const params = useParams();
    const navigate = useNavigate();

    if (!session.isEmployee()) {
        return <ErrorPage status={403}/>
    }

    if (params.id == null) {
        return <ErrorPage status={400} returnUrl="/manage/projects"/>
    }

    const id = parseInt(params.id);
    if (isNaN(id)) {
        return <ErrorPage status={400} returnUrl="/manage/projects"/>
    }

    const apiData = new ApiRequestData("/api/projects/" + id, "GET", false, false);
    const deleteProjectRequest = new ApiRequestData("/api/projects/" + id, "DELETE", true);

    function finishedDeleting(success) {
        if (success) {
            setAlert("success", "Deleted the category.");
            navigate("/manage/categories");
        }
    }

    apiData.request(null, null, true).then(response => {
        if (!response.success && response.status > 0 && !response.shownError) {
            setAlert("error", "Something unexpected went wrong while loading the page");
        }
    });

    if (apiData.hasFailed()) {
        return <ErrorPage status={apiData.status()} returnUrl="/manage/projects"/>
    }

    return (<div className="contents">
        <div className="d-flex flex-row">
            <Link className="btn btn-outline-primary align-self-center" to="/manage/projects">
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
        <div className="d-flex justify-content-center py-4">
            <div className="col-6 mx-3 mb-3">
                <ConfirmationModal buttonText="Delete project" buttonClasses="btn btn-outline-danger w-100"
                                   apiHelper={deleteProjectRequest} onCompleted={finishedDeleting}>
                    Are you sure you want to <b>permanently</b> delete this project.
                    This will unlink <i>all</i> item groups from this project.
                </ConfirmationModal>
                <table className="table table-hover">
                    <thead>
                    <tr>
                        <th scope="col">Collection name</th>
                        <th scope="col"></th>
                    </tr>
                    </thead>
                    <tbody>
                    {/*TODO: Show collections linked to this project*/}
                    </tbody>
                </table>
            </div>
        </div>
    </div>);
}

export default ViewProject;