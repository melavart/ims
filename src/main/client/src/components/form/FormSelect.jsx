import {useContext} from "react";
import {StateFormContext} from "./StateForm.jsx";

function FormSelect({
                       children,
                       name,
                       className,
                       id = null,
                       defaultValue = "",
                       required = null
                   }) {
    const context = useContext(StateFormContext);

    if (name == null && id != null) {
        name = id;
    }

    return <select className={className} id={id} name={name} required={required}
                   value={context.getValue(name, defaultValue)}
                   onChange={ev => context.setValue(name, ev.target.value)}>
        {children}
    </select>
}

export default FormSelect;