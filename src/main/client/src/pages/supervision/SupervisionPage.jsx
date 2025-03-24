import {useContext} from "react";
import {GlobalContext} from "../Layout.jsx";
import CreateRequests from "./CreateRequests.jsx";
import ApiRequestData from "../../utils/api.jsx";
import {setAlert} from "../../components/Alert.jsx";

function SupervisorList({request, isEmployee}) {
    let removeSupervisorRequest;

    if (isEmployee) {
        removeSupervisorRequest = new ApiRequestData("/api/supervisor/employee", "DELETE", true);
    } else {
        removeSupervisorRequest = new ApiRequestData("/api/supervisor/user", "DELETE", true);
    }

    if (!request.hasData()) {
        return <h5>No information to show</h5>;
    }

    if (request.response().length === 0) {
        if (isEmployee) {
            return <><h5>No information to show</h5><p>You are not supervising anyone.</p></>;
        } else {
            return <><h5>No information to show</h5><p>You don't have any supervisors yet.</p></>;
        }
    }

    function removeSupervisor(supervisor) {
        const id = isEmployee ? supervisor.user.id : supervisor.supervisor.id;
        removeSupervisorRequest.request(null, "/" + id).then(response => {
            if (response.success) {
                setAlert("success", "Removed the user from your supervisor list.");
            }
        });
    }

    return <table className="table table-hover">
        <thead>
        <tr>
            <th scope="col">Request id</th>
            <th scope="col">User</th>
            <th scope="col"></th>
        </tr>
        </thead>
        <tbody>
        {
            request.response().map(x => {
                return <tr key={x.supervisorId}>
                    <td scope="row">{x.supervisorId}</td>
                    <td>{isEmployee ? x.user.email : x.supervisor.email}</td>
                    <td>
                        <button type="button" className="btn btn-outline-danger"
                                onClick={() => removeSupervisor(x)}>
                            Remove
                        </button>
                    </td>
                </tr>
            })
        }
        </tbody>
    </table>;
}

function SupervisionPage() {
    const session = useContext(GlobalContext).session;
    let supervisorsRequest;
    let openBorrowRequests; // TODO

    if (session.isEmployee()) {
        supervisorsRequest = new ApiRequestData("/api/supervisor/employee", "GET", false, false);
    } else {
        supervisorsRequest = new ApiRequestData("/api/supervisor/user", "GET", false, false);
    }

    function loadData(force = false) {
        supervisorsRequest.request(null, null, true).then(response => {
            if (!response.success) {
                setAlert("danger", `Failed to load supervisors list (${response.status})`);
            }
        });
    }

    loadData();

    return (<div className="contents">
        <div className="d-flex justify-content-center py-4">
            {session.isEmployee() ? <></> : <CreateRequests onComplete={() => loadData(true)}/>}

            <div className="col-6 mx-3 mb-3">
                {supervisorsRequest.hasFailed() ? <><h3>Something when wrong while loading the page information</h3>
                    <p>Refresh the page to try again</p></> : <></>}
                {session.isEmployee() ? <h2>Supervising</h2> : <h2>Your supervisors</h2>}
                <SupervisorList isEmployee={session.isEmployee()} request={supervisorsRequest}/>
                <h2>Open requests</h2>
            </div>
        </div>
    </div>);
}

export default SupervisionPage;