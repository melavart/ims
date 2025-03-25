import {useContext} from "react";
import {StateFormContext} from "./StateForm.jsx";

function FormInput({
                       name,
                       className,
                       type,
                       id = null,
                       step = null,
                       min = null,
                       max = null,
                       defaultValue = null,
                       required = null
                   }) {
    const context = useContext(StateFormContext);

    if (name == null && id != null) {
        name = id;
    }

    return <input type={type} className={className} id={id} step={step} min={min} max={max}
                  name={name} required={required} value={context.getValue(name, defaultValue)}
                  onChange={ev => context.setValue(name, ev)}/>
}

export default FormInput;