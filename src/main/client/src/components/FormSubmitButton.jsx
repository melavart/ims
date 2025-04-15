import PropTypes from "prop-types";
import ApiRequestData from "../utils/api.jsx";

function FormSubmitButton({apiRequest, children, classes = "btn btn-outline-primary"}) {
    return apiRequest.isRequesting() ?
        <button type="button" className={classes} disabled>
            <span className="spinner-border spinner-border-sm me-2" aria-hidden="true"></span>
            <span role="status">Processing...</span>
        </button> :
        <button type="submit" className={classes}
                onSubmit={event => event.preventDefault()}>
            {children}
        </button>
}

FormSubmitButton.propTypes = {
    apiRequest: PropTypes.instanceOf(ApiRequestData).isRequired,
    children: PropTypes.element.isRequired,
    classes: PropTypes.string
}

export default FormSubmitButton;