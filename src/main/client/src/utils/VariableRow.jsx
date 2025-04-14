import FormSelect from "../components/form/FormSelect.jsx";
import FormInput from "../components/form/FormInput.jsx";

function createVariableFormRow(variable, defaultValue = null) {
    const name = "var-" + variable.id;
    if (variable.type === 0) {
        return (<div className="mb-3">
            <label className="form-label">{variable.name} (Boolean)*</label>
            <FormSelect className="form-select" name={name} defaultValue={defaultValue ? defaultValue : "null"}>
                <option value="null">Please select a value</option>
                <option value="true">True</option>
                <option value="false">False</option>
            </FormSelect>
        </div>);
    }

    if (variable.type === 1) {
        return (<div className="mb-3">
            <label className="form-label">{variable.name} (Integer)*</label>
            <FormInput type="number" className="form-control" name={name}
                       defaultValue={defaultValue ? defaultValue : ""} required={true}/>
        </div>);
    }

    if (variable.type === 2) {
        return (<div className="mb-3">
            <label className="form-label">{variable.name} (Decimal number)*</label>
            <FormInput type="number" step="any" className="form-control" name={name}
                       defaultValue={defaultValue ? defaultValue : ""} required={true}/>
        </div>);
    }

    if (variable.type === 3) {
        return (<div className="mb-3">
            <label className="form-label">{variable.name} (Text)*</label>
            <FormInput type="text" className="form-control" name={name}
                       defaultValue={defaultValue ? defaultValue : ""} required={true}/>
        </div>);
    }

    return <></>;
}

export default createVariableFormRow;