import {useContext} from "react";
import {StateFormContext} from "./StateForm.jsx";

function FormTextArea({
                          name,
                          className,
                          rows,
                          id = null,
                          defaultValue = "",
                          required = null
                      }) {
    const context = useContext(StateFormContext);

    if (name == null && id != null) {
        name = id;
    }

    return <textarea className={className} id={id} rows={rows} name={name} required={required}
                     value={context.getValue(name, defaultValue)}
                     onChange={ev => context.setValue(name, ev.target.value)}/>
}

export default FormTextArea;