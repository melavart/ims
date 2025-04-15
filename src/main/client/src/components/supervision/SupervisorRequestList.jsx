import ApiRequestData from "../../utils/api.jsx";
import ConfirmationModal from "../modals/ConfirmationModal.jsx";
import {setAlert} from "../../utils/alert.jsx";
import PropTypes from "prop-types";
import {UserDTO} from "../../propTypes/Users.jsx";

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
                        <ConfirmationModal buttonText="Deny request"
                                           buttonClasses="badge text-bg-danger text-light rounded-pill mb-2"
                                           linkButton={true}
                                           apiHelper={modifyRequestState}
                                           pathExtension={"/" + supervisors.getId(x) + "/deny"}
                                           onCompleted={() => {
                                               setAlert("success", "Denied the request.");
                                               reload();
                                           }}>
                            Denying the request will remove the request from your list.
                            The user will still be able to request you as their supervisor.
                        </ConfirmationModal>
                        <ConfirmationModal buttonText="Accept request"
                                           buttonClasses="badge text-bg-success text-light rounded-pill mb-2"
                                           linkButton={true}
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