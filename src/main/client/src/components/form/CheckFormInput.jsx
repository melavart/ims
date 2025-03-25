import {useContext} from "react";
import {StateFormContext} from "./StateForm.jsx";

function CheckFormInput({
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
                  name={name} required={required} checked={context.getValue(name, defaultValue)}
                  onChange={_ => context.toggleCheckedValue(name)}/>
}

export default CheckFormInput;