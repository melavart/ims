import ApiRequestData from "../../utils/api.jsx";
import ConfirmationModal from "../modals/ConfirmationModal.jsx";
import {setAlert} from "../Alert.jsx";

function SupervisorRequestList({request, reload, users}) {
    let modifyRequestState = new ApiRequestData("/api/supervisor/employee/request", "PUT", true);

    if (!request.hasData()) {
        return <h5>No information to show</h5>;
    }

    if (request.response().length === 0) {
        return <><h5>No information to show</h5><p>You have not received any requests yet.</p></>;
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
                if (x.status !== 0 || users[x.guestId] == null) {
                    return <></>;
                }

                return <tr key={x.guestId}>
                    <td>{users[x.guestId].email}</td>
                    <td>
                        <ConfirmationModal buttonText="Deny request" buttonClasses="btn btn-outline-danger"
                                           apiHelper={modifyRequestState} pathExtension={"/" + x.guestId + "/deny"}
                                           onCompleted={() => {
                                               setAlert("success", "Denied the request");
                                               reload();
                                           }}>
                            Denying the request will remove the request from your list.
                            The user will still be able to request you as their supervisor.
                        </ConfirmationModal>
                    </td>
                    <td>
                        <ConfirmationModal buttonText="Accept request" buttonClasses="btn btn-outline-success"
                                           apiHelper={modifyRequestState}
                                           pathExtension={"/" + x.guestId + "/approve"}
                                           onCompleted={() => {
                                               setAlert("success", "Accepted the request");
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

export default SupervisorRequestList;