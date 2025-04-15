import {UnixToString} from "../../utils/date.jsx";
import ShowModalButton from "../modals/ShowModal.jsx";
import PropTypes from "prop-types";
import ApiRequestData from "../../utils/api.jsx";
import {UserDTO} from "../../propTypes/Users.jsx";

function ShowBorrowList({request, supervisors}) {
    if (!request.hasData()) {
        return <div className="spinner-border text-primary" role="status">
            <span className="visually-hidden">Loading...</span>
        </div>;
    }

    if (request.response().length === 0) {
        return <p>You have not made any borrow requests yet.</p>;
    }

    return <table className="table table-hover">
        <thead>
        <tr>
            <th scope="col">User</th>
            <th scope="col">Requested on</th>
            <th scope="col"></th>
        </tr>
        </thead>
        <tbody>
        {
            request.response().map(x => {
                if (x.status !== 0) {
                    return <></>;
                }

                return <tr key={x.id}>
                    <td>{supervisors.getEmail(x)}</td>
                    <td>{UnixToString(x.requestDate)}</td>
                    <td>
                        <ShowModalButton classes="badge text-bg-primary text-light rounded-pill mb-2"
                                         modalId="Borrow.Request.View" data={x.id} useLink={true}>
                            View
                        </ShowModalButton>
                    </td>
                </tr>
            })
        }
        </tbody>
    </table>;
}

ShowBorrowList.propTypes = {
    request: PropTypes.instanceOf(ApiRequestData).isRequired,
    supervisors: PropTypes.arrayOf(PropTypes.shape(UserDTO)).isRequired
}

export default ShowBorrowList;