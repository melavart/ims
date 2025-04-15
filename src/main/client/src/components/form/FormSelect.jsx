import {useContext} from "react";
import PropTypes from "prop-types";
import {StateFormContext} from "../../utils/forms.jsx";

function FormSelect({
                        children,
                        name,
                        id,
                        required,
                        className = "form-select",
                        defaultValue = "",
                    }) {
    const context = useContext(StateFormContext);

    if (name != null && id == null) {
        id = name;
    }

    return <select className={className} id={id} name={name} required={required}
                   value={context.getValue(name, defaultValue)}
                   onChange={ev => context.setValue(name, ev.target.value)}>
        {children}
    </select>
}

FormSelect.propTypes = {
    children: PropTypes.element,
    name: PropTypes.string.isRequired,
    id: PropTypes.string,
    required: PropTypes.bool,
    className: PropTypes.string,
    defaultValue: PropTypes.any
}

export default FormSelect;