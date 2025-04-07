import {useContext} from "react";
import {StateFormContext} from "./StateForm.jsx";
import {number} from "prop-types";

function FormInput({
                       name,
                       className,
                       type,
                       id = null,
                       step = null,
                       min = null,
                       max = null,
                       defaultValue = "",
                       required = null,
                       onChange = null
                   }) {
    const context = useContext(StateFormContext);

    if (name == null && id != null) {
        name = id;
    }

    return <input type={type} className={className} id={id} step={step} min={min} max={max}
                  name={name} required={required} value={context.getValue(name, defaultValue)}
                  onChange={ev => {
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
                          }

                          val = numberVal.toString();
                      }

                      context.setValue(name, val)
                      if (onChange != null) {
                          onChange(val);
                      }
                  }}/>
}

export default FormInput;