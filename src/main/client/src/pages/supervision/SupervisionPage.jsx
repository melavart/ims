import {useContext} from "react";
import {GlobalContext} from "../Layout.jsx";
import CreateRequests from "./CreateRequests.jsx";
import ApiRequestData from "../../utils/api.jsx";
import {setAlert} from "../../components/Alert.jsx";
import ConfirmationModal from "../../components/modals/ConfirmationModal.jsx";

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
            } else (!response.shownError && response.status > 0)
            {
                setAlert("danger", `Failed ot remove the user from your supervisor list ${response.status}.`)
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

function SupervisorRequestList({request}) {
    let modifyRequestState = new ApiRequestData("/api/supervisor/employee", "PUT", true);

    if (!request.hasData()) {
        return <h5>No information to show</h5>;
    }

    if (request.response().length === 0) {
        return <><h5>No information to show</h5><p>You have not received any requests yet.</p></>;
    }

    return <table className="table table-hover">
        <thead>
        <tr>
            <th scope="col">Request id</th>
            <th scope="col">User</th>
            <th scope="col"></th>
            <th scope="col"></th>
        </tr>
        </thead>
        <tbody>
        {
            request.response().map(x => {
                if (x.status !== 0) {
                    return <></>;
                }

                return <tr key={x.supervisorId}>
                    <td scope="row">{x.supervisorId}</td>
                    <td>{x.user.email}</td>
                    <td>
                        <ConfirmationModal buttonText="Deny request" buttonClasses="btn btn-outline-danger"
                                           apiHelper={modifyRequestState} pathExtension={"/" + x.user.id + "/deny"}
                                           onCompleted={() => setAlert("success", "Denied the request")}>
                            Denying the request will remove the request from your list.
                            The user will still be able to request you as their supervisor.
                        </ConfirmationModal>
                    </td>
                    <td>
                        <ConfirmationModal buttonText="Accept request" buttonClasses="btn btn-outline-success"
                                           apiHelper={modifyRequestState}
                                           pathExtension={"/" + x.user.id + "/approve"}
                                           onCompleted={() => setAlert("success", "Accepted the request")}>
                            Accepting the request will allow the user to send you approval requests.
                            You can always remove this user from your supervisor list.
                        </ConfirmationModal>
                    </td>
                </tr>
            })
        }
        </tbody>
    </table>;
}

function GuestRequestList({request}) {
    let removeSupervisorRequest = new ApiRequestData("/api/supervisor/user", "DELETE", true);

    if (!request.hasData()) {
        return <h5>No information to show</h5>;
    }

    if (request.response().length === 0) {
        return <><h5>No information to show</h5><p>You have not made any requests yet.</p></>;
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
                if (x.status === 1) {
                    return <></>;
                }

                return <tr key={x.supervisorId}>
                    <td scope="row">{x.supervisorId}</td>
                    <td>x.supervisor.email</td>
                    <td>
                        <ConfirmationModal buttonText="Remove request" buttonClasses="btn btn-outline-danger"
                                           apiHelper={removeSupervisorRequest} pathExtension={"/" + x.supervisor.id}
                                           onCompleted={() => setAlert("success", "Deleted the request")}>
                            Are you sure you want to remove this request?
                            You can also create a new request to the same supervisor.
                        </ConfirmationModal>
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
            if (!response.success && response.status >= 0 && !response.shownError) {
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
                {
                    session.isEmployee() ?
                        <SupervisorRequestList request={supervisorsRequest}/> :
                        <GuestRequestList request={supervisorsRequest}/>
                }
            </div>
        </div>
    </div>);
}

export default SupervisionPage;