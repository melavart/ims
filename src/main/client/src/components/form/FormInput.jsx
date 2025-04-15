import {useContext} from "react";
import PropTypes from "prop-types";
import {StateFormContext} from "../../utils/forms.jsx";

function FormInput({
                       name,
                       type,
                       id,
                       step,
                       min,
                       max,
                       onChange,
                       required = false,
                       defaultValue = "",
                       className = "form-control"
                   }) {
    const context = useContext(StateFormContext);

    if (name != null && id == null) {
        id = name;
    }

    function processChange(ev) {
        let val = ev.target.value;

        if (type === "number") {
            let numberVal = Number.parseInt(val);

            if (!Number.isNaN(numberVal)) {
                if (typeof (min) == "number") {
                    numberVal = Math.max(numberVal, min);
                }

                if (typeof (max) == "number") {
                    numberVal = Math.min(numberVal, max)
                }

                val = numberVal.toString();
            }
        }

        context.setValue(name, val)
        if (onChange != null) {
            onChange(val, context);
        }
    }

    return <input type={type} className={className} id={id} step={step} min={min} max={max}
                  name={name} required={required} value={context.getValue(name, defaultValue)}
                  onChange={ev => {
                      processChange(ev)
                  }}/>
}

FormInput.propTypes = {
    name: PropTypes.string.isRequired,
    type: PropTypes.string.isRequired,
    id: PropTypes.string,
    step: PropTypes.number,
    min: PropTypes.number,
    max: PropTypes.number,
    onChange: PropTypes.func,
    required: PropTypes.bool,
    defaultValue: PropTypes.any,
    className: PropTypes.string
}

export default FormInput;