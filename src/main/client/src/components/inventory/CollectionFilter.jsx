import StateForm from "../form/StateForm.jsx";
import FilterVariables from "./FilterVariables.jsx";
import CategorySelector from "../../utils/category.jsx";

function CollectionFilter() {
    const categorySelector = new CategorySelector();

    return <StateForm>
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
                <button className="btn btn-primary w-75 mt-auto mx-auto" type="button"
                        data-bs-dismiss="offcanvas">
                    Apply filters
                </button>
            </div>
        </div>
    </StateForm>
}

export default CollectionFilter;