import ApiRequestData from "../../utils/api.jsx";
import {setAlert} from "../../utils/alert.jsx";
import PropTypes from "prop-types";
import {UserDTO} from "../../propTypes/Users.jsx";
import GuestRequestList from "./GuestRequestList.jsx";

function SupervisorList({request, isEmployee, reload, supervisors}) {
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
        const id = isEmployee ? supervisor.guestId : supervisor.employeeId;
        removeSupervisorRequest.request(null, "/" + id).then(response => {
            if (response.success) {
                setAlert("success", "Removed the user from your supervisor list.");
                reload();
            } else if (!response.shownError && response.status > 0) {
                setAlert("danger", `Failed to remove the user from your supervisor list ${response.status}.`)
            }
        });
    }

    return <table className="table table-hover">
        <thead>
        <tr>
            <th scope="col">User</th>
            <th scope="col">Status</th>
            <th scope="col"></th>
        </tr>
        </thead>
        <tbody>
        {
            request.response().map(x => {
                if (x.status === 0) {
                    return <></>;
                }

                return <tr key={supervisors.getId(x)}>
                    <td>{supervisors.getEmail(x)}</td>
                    <td>
                        {
                            x.status === 1 ?
                                <span className="text-success">Accepted</span> :
                                <span className="text-danger">Denied</span>
                        }
                    </td>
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

SupervisorList.propTypes = {
    request: PropTypes.instanceOf(ApiRequestData).isRequired,
    isEmployee: PropTypes.bool.isRequired,
    reload: PropTypes.func.isRequired,
    supervisors: PropTypes.arrayOf(PropTypes.shape(UserDTO)).isRequired
}

export default SupervisorList;