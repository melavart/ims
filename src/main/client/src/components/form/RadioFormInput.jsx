import {useContext} from "react";
import {StateFormContext} from "../../utils/forms.jsx";
import PropTypes from "prop-types";

function RadioFormInput({
                            name,
                            id,
                            required,
                            value,
                            type = "radio",
                            className = "form-check-input",
                            defaultChecked = false,
                        }) {
    const context = useContext(StateFormContext);

    if (name != null && id == null) {
        id = name;
    }

    const currentVal = context.getValue(name, null);

    return <input type={type} className={className} id={id} name={name} required={required} value={value}
                  checked={(currentVal == null && defaultChecked) || currentVal === value}
                  onChange={() => context.setValue(name, value)}/>
}

RadioFormInput.propTypes = {
    name: PropTypes.string.isRequired,
    id: PropTypes.string,
    value: PropTypes.any,
    required: PropTypes.bool,
    type: PropTypes.string,
    className: PropTypes.string,
    defaultChecked: PropTypes.bool
}

export default RadioFormInput;