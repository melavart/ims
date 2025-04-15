import ApiRequestData from "../../utils/api.jsx";
import ConfirmationModal from "../modals/ConfirmationModal.jsx";
import {setAlert} from "../../utils/alert.jsx";
import PropTypes from "prop-types";
import {UserDTO} from "../../propTypes/Users.jsx";

function GuestRequestList({request, reload, supervisors}) {
    let removeSupervisorRequest = new ApiRequestData("/api/supervisor/user", "DELETE", true);

    if (!request.hasData()) {
        return <div className="spinner-border text-primary" role="status">
            <span className="visually-hidden">Loading...</span>
        </div>;
    }

    if (request.response().filter(x => x.status === 0).length === 0) {
        return <p>You have not made any supervisor requests yet.</p>;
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
                        <ConfirmationModal buttonText="Remove"
                                           buttonClasses="badge text-bg-danger text-light rounded-pill mb-2"
                                           linkButton={true}
                                           apiHelper={removeSupervisorRequest}
                                           pathExtension={"/" + supervisors.getId(x)}
                                           onCompleted={() => {
                                               setAlert("success", "Deleted the request");
                                               reload();
                                           }}>
                            Are you sure you want to remove this request?
                            You will always be able to create new request to the same supervisor.
                        </ConfirmationModal>
                    </td>
                </tr>
            })
        }
        </tbody>
    </table>;
}

GuestRequestList.propTypes = {
    request: PropTypes.instanceOf(ApiRequestData).isRequired,
    reload: PropTypes.func.isRequired,
    supervisors: PropTypes.arrayOf(PropTypes.shape(UserDTO)).isRequired
}

export default GuestRequestList;