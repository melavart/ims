import ApiRequestData from "../../utils/api.jsx";
import ConfirmationModal from "../modals/ConfirmationModal.jsx";
import {setAlert} from "../../utils/alert.jsx";
import PropTypes from "prop-types";
import {UserDTO} from "../../propTypes/Users.jsx";
import GuestRequestList from "./GuestRequestList.jsx";

function SupervisorRequestList({request, reload, supervisors}) {
    let modifyRequestState = new ApiRequestData("/api/supervisor/employee/request", "PUT", true);

    if (!request.hasData()) {
        return <h5>No information to show</h5>;
    }

    if (request.response().filter(x => x.status === 0).length === 0) {
        return <p>You have not received any requests yet.</p>;
    }

    return <table className="table table-hover">
        <thead>
        <tr>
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

                return <tr key={supervisors.getId(x)}>
                    <td>{supervisors.getEmail(x)}</td>
                    <td>
                        <ConfirmationModal buttonText="Deny request" buttonClasses="btn btn-outline-danger"
                                           apiHelper={modifyRequestState}
                                           pathExtension={"/" + supervisors.getId(x) + "/deny"}
                                           onCompleted={() => {
                                               setAlert("success", "Denied the request.");
                                               reload();
                                           }}>
                            Denying the request will remove the request from your list.
                            The user will still be able to request you as their supervisor.
                        </ConfirmationModal>
                    </td>
                    <td>
                        <ConfirmationModal buttonText="Accept request" buttonClasses="btn btn-outline-success"
                                           apiHelper={modifyRequestState}
                                           pathExtension={"/" + supervisors.getId(x) + "/approve"}
                                           onCompleted={() => {
                                               setAlert("success", "Accepted the request.");
                                               reload();
                                           }}>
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

SupervisorRequestList.propTypes = {
    request: PropTypes.instanceOf(ApiRequestData).isRequired,
    reload: PropTypes.func.isRequired,
    supervisors: PropTypes.arrayOf(PropTypes.shape(UserDTO)).isRequired
}

export default SupervisorRequestList;