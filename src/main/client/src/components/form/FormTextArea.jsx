import {useContext} from "react";
import PropTypes from "prop-types";
import {StateFormContext} from "../../utils/forms.jsx";

function FormTextArea({
                          name,
                          rows,
                          required,
                          id,
                          defaultValue = "",
                          className = "form-control"
                      }) {
    const context = useContext(StateFormContext);

    if (name == null && id != null) {
        name = id;
    }

    return <textarea className={className} id={id} rows={rows} name={name} required={required}
                     value={context.getValue(name, defaultValue)}
                     onChange={ev => context.setValue(name, ev.target.value)}/>
}

FormTextArea.propTypes = {
    name: PropTypes.string.isRequired,
    rows: PropTypes.number.isRequired,
    required: PropTypes.bool,
    id: PropTypes.string,
    defaultValue: PropTypes.string,
    className: PropTypes.string
}

export default FormTextArea;