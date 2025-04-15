import PropTypes from "prop-types";
import ApiRequestData from "../utils/api.jsx";

function ApiButton({
                       apiRequest,
                       children,
                       classes = "btn btn-outline-primary",
                       requestData = null,
                       pathExtension = null,
                       onCompleted = null
                   }) {
    return apiRequest.isRequesting() ?
        <button type="button" className={classes} disabled>
            <span className="spinner-border spinner-border-sm me-2" aria-hidden="true"></span>
            <span role="status">Processing...</span>
        </button> :
        <button type="button" className={classes}
                onClick={() => apiRequest.request(requestData, pathExtension).then(response => {
                    if (onCompleted != null) {
                        onCompleted(response);
                    }
                })}>
            {children}
        </button>
}

ApiButton.propTypes = {
    apiRequest: PropTypes.instanceOf(ApiRequestData).isRequired,
    children: PropTypes.element.isRequired,
    classes: PropTypes.string,
    requestData: PropTypes.any,
    pathExtension: PropTypes.string,
    onCompleted: PropTypes.func
}

export default ApiButton;