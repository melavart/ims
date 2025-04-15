import PropTypes from "prop-types";
import CategorySelector from "../../utils/category.jsx";
import CheckFormInput from "../form/CheckFormInput.jsx";
import FormInput from "../form/FormInput.jsx";

function showFilter(variable) {
    // TODO: add all constraints

    if (variable.type === 0) {
        return (<div className="mb-3">
            <label htmlFor="category-select" className="form-label h5"><b>{variable.name}</b></label>
            <div className="form-check form-switch">
                <CheckFormInput role="switch" name={variable.name + "-indeterminate"} defaultValue={true}/>
                <label className="form-check-label" htmlFor={variable.name + "-indeterminate"}>
                    Include empty values (indeterminate)
                </label>
            </div>
            <div className="form-check">
                <CheckFormInput name={variable.name + "-true"} defaultValue={false}/>
                <label className="form-check-label" htmlFor={variable.name + "-true"}>
                    True
                </label>
            </div>
            <div className="form-check">
                <CheckFormInput name={variable.name + "-false"} defaultValue={false}/>
                <label className="form-check-label" htmlFor={variable.name + "-false"}>
                    False
                </label>
            </div>
        </div>);
    }

    if (variable.type === 1 || variable.type === 2) {
        return (<div className="mb-3">
            <label htmlFor="category-select" className="form-label h5"><b>{variable.name}</b></label>
            <div className="form-check form-switch">
                <CheckFormInput role="switch" name={variable.name + "-indeterminate"} defaultValue={true}/>
                <label className="form-check-label" htmlFor={variable.name + "-indeterminate"}>
                    Include empty values (indeterminate)
                </label>
            </div>
            <label className="form-label mt-1">Minimum</label>
            <div className="d-flex">
                <FormInput type="range" className="form-range my-auto" name={variable.name + "-min"}
                           defaultValue={0}/>
                <FormInput type="number" className="form-control w-25 ms-2" name={variable.name + "-min"}
                           defaultValue={0}/>
            </div>
            <label className="form-label mt-1">Maximum</label>
            <div className="d-flex">
                <FormInput type="range" className="form-range my-auto" name={variable.name + "-max"}
                           defaultValue={100}/>
                <FormInput type="number" className="form-control w-25 ms-2" name={variable.name + "-max"}
                           defaultValue={100}/>
            </div>
        </div>);
    }

    if (variable.type === 3) {
        return (<div className="mb-3">
            <label htmlFor="category-select" className="form-label h5"><b>{variable.name}</b></label>
            <div className="form-check form-switch">
                <CheckFormInput role="switch" name={variable.name + "-indeterminate"} defaultValue={true}/>
                <label className="form-check-label" htmlFor={variable.name + "-indeterminate"}>
                    Include empty values (indeterminate)
                </label>
            </div>
            <div className="form-check">
                <CheckFormInput name={variable.name + "-" + "Value A"} defaultValue={true}/>
                <label className="form-check-label" htmlFor={variable.name + "-" + "Value A"}>
                    Value A
                </label>
            </div>
            <div className="form-check">
                <CheckFormInput name={variable.name + "-" + "Value B"} defaultValue={true}/>
                <label className="form-check-label" htmlFor={variable.name + "-" + "Value B"}>
                    Value B
                </label>
            </div>
            <div className="form-check">
                <CheckFormInput name={variable.name + "-" + "Value C"} defaultValue={true}/>
                <label className="form-check-label" htmlFor={variable.name + "-" + "Value C"}>
                    Value C
                </label>
            </div>
            <div className="form-check">
                <CheckFormInput name={variable.name + "-" + "Value D"} defaultValue={true}/>
                <label className="form-check-label" htmlFor={variable.name + "-" + "Value D"}>
                    Value D
                </label>
            </div>
            <div className="form-check">
                <CheckFormInput name={variable.name + "-" + "Value E"} defaultValue={true}/>
                <label className="form-check-label" htmlFor={variable.name + "-" + "Value E"}>
                    Value E
                </label>
            </div>
        </div>);
    }

    return <></>;
}

function FilterVariables({categorySelector}) {
    if (categorySelector.categorySelected === "null") {
        return <>
            <h3>No category selected</h3>
            <p>
                You are currently not filtering on a category.
                Filtering on variables requires you to also filter on a category.
            </p>
        </>;
    }

    if (categorySelector.variableData.hasData()) {
        if (categorySelector.variableData.response().variables.length === 0) {
            return <>
                <h3>No additional variables</h3>
                <p>
                    This category does not have any additional variables you can filter on.
                </p>
            </>;
        }

        return categorySelector.variableData.response().variables.map(showFilter);
    }

    if (categorySelector.variableData.hasFailed()) {
        return <>
            <h3>No additional variables</h3>
            <p className="text-danger-emphasis">
                Failed to load the variables. Refresh the page and try again.
            </p>
        </>;
    }

    return <>
        <h3>Loading variables</h3>
        <p>
            The variables are still loading. This may take a minute.
        </p>
    </>;
}

FilterVariables.propTypes = {
    categorySelector: PropTypes.instanceOf(CategorySelector).isRequired
}

export default FilterVariables;