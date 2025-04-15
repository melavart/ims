import {Link} from "react-router-dom";
import PropTypes from "prop-types";

const ErrorPage = ({status, returnUrl = null}) => {
    let message;
    let statusInfo;
    switch (status) {
        case -3:
        case -2:
            statusInfo = "Failure";
            message = "Something went wrong while we were creating the request.";
            break
        case -1:
            statusInfo = "Unreachable";
            message = "The server is did not response to the request.";
            break
        case 400:
            statusInfo = "Bad Request";
            message = "We did not understand (part of) the information given.";
            break
        case 403:
            statusInfo = "Forbidden";
            message = "You do not have access to this page.";
            break
        case 404:
            statusInfo = "Not Found";
            message = "The page you are trying to access could not be found.";
            break
        case 500:
            statusInfo = "Internal server error";
            message = "There was an error on the server. If this issues persist contact the system administrator."
            break
        default:

    }

    const returnButton = returnUrl == null ? <></> :
        <Link className="btn btn-outline-primary btn-lg px-4 me-sm-3" to={returnUrl}>
            <i className="bi bi-arrow-return-left me-2"></i>Return
        </Link>;

    return (<div className="d-flex flex-column contents text-center">
        <h1 className="display-1 fw-bold">{status} {statusInfo}</h1>
        <div className="col-lg-6 mx-auto mb-5">
            <p className="display-6 lead mb-5">{message}</p>
            <div className="d-grid gap-3 justify-content-center mb-5">
                {returnButton}
                <Link type="button" className="btn btn-outline-primary btn-lg px-4 me-sm-3" to="/">
                    <i className="bi bi-house me-2"></i>Back to home
                </Link>
            </div>
        </div>
    </div>);
};

ErrorPage.propTypes = {
    status: PropTypes.number.isRequired,
    returnUrl: PropTypes.string
}

export default ErrorPage;
