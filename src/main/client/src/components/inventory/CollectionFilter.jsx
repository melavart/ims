import StateForm from "../form/StateForm.jsx";
import FilterVariables from "./FilterVariables.jsx";
import CategorySelector from "../../utils/category.jsx";
import {useContext, useState} from "react";
import {setAlert} from "../../utils/alert.jsx";
import {StateFormContext} from "../../utils/forms.jsx";
import PropTypes from "prop-types";
import ApiRequestData from "../../utils/api.jsx";

function ClearFormButton({categorySelector}) {
    const context = useContext(StateFormContext);

    return <button className="btn btn-warning w-75 mx-auto" type="submit"
                   data-bs-dismiss="offcanvas" onClick={() => {
        categorySelector.selectCategory("null");
        context.reset()
    }}>
        Clear all filters
    </button>;
}

ClearFormButton.propTypes = {
    categorySelector: PropTypes.instanceOf(CategorySelector).isRequired
}

function CollectionFilter({apiData, variableApiData, categoryApiData, requestStock}) {
    const categorySelector = new CategorySelector();
    const [currentFilter, setCurrentFilter] = useState({enabled: false, vars: [], refresh: true})

    function handleResponse(response) {
        if (response.success) {
            for (const item of response.data) {
                requestStock(item);
            }
        } else if (response.status >= -1 && !response.shownError) {
            setAlert("error", `Failed to load the page information (${response.status}). 
                Refresh the page to try again.`);
        }
    }

    if (currentFilter.refresh) {
        if (currentFilter.enabled) {
            variableApiData.request(currentFilter.vars, null, true, true).then(response => {
                handleResponse(response);
            });
        } else {
            if (categorySelector.categorySelected !== "null") {
                categoryApiData.request(null, categorySelector.categorySelected, true, true).then(response => {
                    handleResponse(response);
                    variableApiData.clear();
                });
            } else {
                apiData.request(null, null, true, true).then(response => {
                    handleResponse(response);
                    variableApiData.clear();
                    categoryApiData.clear();
                });
            }
        }

        setCurrentFilter({enabled: currentFilter.enabled, vars: currentFilter.vars, refresh: false});
    }

    function applyFilter({data}) {
        setAlert("success", "Applying new filters.");
        let currentVars = []

        if (!categorySelector.variableData.hasData()) {
            setCurrentFilter({enabled: false, vars: [], refresh: true});
            return;
        }

        for (const variable of categorySelector.variableData.response().variables) {
            if (!data.get(variable.name + "-enabled")) {
                continue;
            }

            let val = data.get(variable.name + "-value");
            let finalVal = val;
            if (val == null) {
                continue;
            }

            if (variable.type === 0) {
                finalVal = val === "true";
            } else if (variable.type === 1 || variable.type === 2) {
                finalVal = Number.parseInt(val);

                if (Number.isNaN(finalVal)) {
                    continue;
                }
            }

            currentVars.push({
                name: variable.name,
                value: finalVal
            });
        }

        if (currentVars.length === 0) {
            setCurrentFilter({enabled: false, vars: [], refresh: true});
        } else {
            setCurrentFilter({enabled: true, vars: currentVars, refresh: true});
        }

        return false;
    }

    return <StateForm action={applyFilter}>
        <div className="offcanvas offcanvas-end" tabIndex="-1" id="filterCanvas"
             aria-labelledby="filterCanvasLabel">
            <div className="offcanvas-header">
                <h5 className="offcanvas-title" id="filterCanvasLabel">
                    <i className="bi bi-funnel me-2"></i>Filter
                </h5>
                <button type="button" className="btn-close" data-bs-dismiss="offcanvas"
                        aria-label="Close"></button>
            </div>
            <div className="offcanvas-body d-flex flex-column">
                <div className="mb-3">
                    <label htmlFor="category-select" className="form-label">Category</label>
                    {categorySelector.selectorDropdown()}
                </div>
                <FilterVariables categorySelector={categorySelector}/>
                <button className="btn btn-primary w-75 mt-auto mx-auto mb-2" type="submit"
                        data-bs-dismiss="offcanvas">
                    Apply filters
                </button>
                <ClearFormButton categorySelector={categorySelector}/>
            </div>
        </div>
    </StateForm>
}

CollectionFilter.propTypes = {
    apiData: PropTypes.instanceOf(ApiRequestData).isRequired,
    variableApiData: PropTypes.instanceOf(ApiRequestData).isRequired,
    categoryApiData: PropTypes.instanceOf(ApiRequestData).isRequired,
    requestStock: PropTypes.func.isRequired
}

export default CollectionFilter;