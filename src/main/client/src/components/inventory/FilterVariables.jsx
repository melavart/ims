import PropTypes from "prop-types";
import CategorySelector from "../../utils/category.jsx";
import CheckFormInput from "../form/CheckFormInput.jsx";
import FormInput from "../form/FormInput.jsx";
import RadioFormInput from "../form/RadioFormInput.jsx";

function showFilter(variable) {
    if (variable.type === 0) {
        return (<div className="mb-3">
            <label htmlFor="category-select" className="form-label h5"><b>{variable.name}</b></label>
            <div className="form-check form-switch">
                <CheckFormInput role="switch" name={variable.name + "-enabled"} defaultValue={false}/>
                <label className="form-check-label" htmlFor={variable.name + "-enabled"}>
                    Enable filter
                </label>
            </div>
            <div className="form-check">
                <RadioFormInput name={variable.name + "-value"} id={variable.name + "-value-true"}
                                value={true} onChange={(val, context) => {
                    context.setValue(variable.name + "-enabled", true);
                }}/>
                <label className="form-check-label" htmlFor={variable.name + "-value-true"}>
                    True
                </label>
            </div>
            <div className="form-check">
                <RadioFormInput type="radio" name={variable.name + "-value"} id={variable.name + "-value-false"}
                                value={false} onChange={(val, context) => {
                    context.setValue(variable.name + "-enabled", true);
                }}/>
                <label className="form-check-label" htmlFor={variable.name + "-value-false"}>
                    False
                </label>
            </div>
        </div>);
    }

    if (variable.type === 1) {
        return (<div className="mb-3">
            <label htmlFor="category-select" className="form-label h5"><b>{variable.name}</b></label>
            <div className="form-check form-switch">
                <CheckFormInput role="switch" name={variable.name + "-enabled"} defaultValue={false}/>
                <label className="form-check-label" htmlFor={variable.name + "-enabled"}>
                    Enable filter
                </label>
            </div>
            <label className="form-label mt-1">Exact value</label>
            <div className="d-flex">
                <FormInput type="range" className="form-range my-auto" name={variable.name + "-value"}
                           defaultValue={0} step={variable.type === 1 ? 1 : "any"} onChange={(val, context) => {
                    if (val === "") {
                        context.setValue(variable.name + "-enabled", false);
                    } else {
                        context.setValue(variable.name + "-enabled", true);
                    }
                }}/>
                <FormInput type="number" className="form-control w-25 ms-2" name={variable.name + "-value"}
                           defaultValue={0} step={variable.type === 1 ? 1 : "any"} onChange={(val, context) => {
                    if (val === "") {
                        context.setValue(variable.name + "-enabled", false);
                    } else {
                        context.setValue(variable.name + "-enabled", true);
                    }
                }}/>
            </div>
        </div>);
    }

    if (variable.type === 2) {
        return (<div className="mb-3">
            <label htmlFor="category-select" className="form-label h5"><b>{variable.name}</b></label>
            <div className="form-check form-switch">
                <CheckFormInput role="switch" name={variable.name + "-enabled"} defaultValue={false}/>
                <label className="form-check-label" htmlFor={variable.name + "-enabled"}>
                    Enable filter
                </label>
            </div>
            <label className="form-label mt-1">Exact value</label>
            <div className="d-flex">
                <FormInput type="number" className="form-control w-100" name={variable.name + "-value"}
                           defaultValue={0} step={variable.type === 1 ? 1 : "any"} onChange={(val, context) => {
                    if (val === "") {
                        context.setValue(variable.name + "-enabled", false);
                    } else {
                        context.setValue(variable.name + "-enabled", true);
                    }
                }}/>
            </div>
        </div>);
    }

    if (variable.type === 3) {
        return (<div className="mb-3">
            <label htmlFor="category-select" className="form-label h5"><b>{variable.name}</b></label>
            <div className="form-check form-switch">
                <CheckFormInput role="switch" name={variable.name + "-enabled"} defaultValue={false}/>
                <label className="form-check-label" htmlFor={variable.name + "-enabled"}>
                    Enable filter
                </label>
            </div>
            <div>
                <label className="form-check-label" htmlFor={variable.name + "-value"}>
                    Search
                </label>
                <FormInput type="text" name={variable.name + "-value"} onChange={(val, context) => {
                    if (val === "") {
                        context.setValue(variable.name + "-enabled", false);
                    } else {
                        context.setValue(variable.name + "-enabled", true);
                    }
                }}/>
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