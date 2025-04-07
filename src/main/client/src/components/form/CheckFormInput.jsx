import {useContext} from "react";
import {StateFormContext} from "./StateForm.jsx";

function CheckFormInput({
                            name,
                            className,
                            type,
                            id = null,
                            defaultValue = "",
                            required = null
                        }) {
    const context = useContext(StateFormContext);

    if (name == null && id != null) {
        name = id;
    }

    return <input type={type} className={className} id={id} name={name} required={required}
                  checked={context.getValue(name, defaultValue)}
                  onChange={_ => context.toggleCheckedValue(name)}/>
}

export default CheckFormInput;