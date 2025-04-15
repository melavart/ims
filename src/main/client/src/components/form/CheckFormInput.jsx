import {useContext} from "react";
import PropTypes from "prop-types";
import {StateFormContext} from "../../utils/forms.jsx";

function CheckFormInput({
                            name,
                            id,
                            required,
                            type = "checkbox",
                            className = "form-check-input",
                            defaultValue = false,
                        }) {
    const context = useContext(StateFormContext);

    if (name != null && id == null) {
        id = name;
    }

    return <input type={type} className={className} id={id} name={name} required={required}
                  checked={context.getValue(name, defaultValue)}
                  onChange={() => context.toggleCheckedValue(name)}/>
}

CheckFormInput.propTypes = {
    name: PropTypes.string.isRequired,
    id: PropTypes.string,
    required: PropTypes.bool,
    type: PropTypes.string,
    className: PropTypes.string,
    defaultValue: PropTypes.bool
}

export default CheckFormInput;