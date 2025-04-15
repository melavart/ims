import ApiRequestData from "./api.jsx";
import {useState} from "react";
import {setAlert} from "./alert.jsx";

/**
 * Selector for categories. Loads the variable data for the selected category after selecting it.
 *
 * TODO: Cache the information in local storage or in memory?
 */
class CategorySelector {
    constructor() {
        const [categorySelected, setCategorySelected] = useState("null");

        this.categoryData = new ApiRequestData("/api/category/", "GET", false, false);
        this.variableData = new ApiRequestData("/api/category/", "GET", true);
        this.categorySelected = categorySelected;
        this.setCategorySelected = setCategorySelected;

        this.categoryData.request(null, null, true).then(
            response => {
                if (!response.success && response.status >= -1 && !response.shownError) {
                    setAlert("error", `Failed to load the page information (${response.status}). 
                Refresh the page to try again.`);
                }
            }
        );
    }

    /**
     * Should be called on the `onChange` event of the selector.
     * Will change the selected item and create the request for the new selection.
     * @param ev `onChange` event
     */
    _selectCategory(ev) {
        this.selectCategory(ev.target.value);
    }

    /**
     * Change the selected category and the associated information.
     * @param value The new selected category
     */
    selectCategory(value) {
        if (value === "null") { // When deselecting, just remove the data
            this.setCategorySelected("null");
            this.variableData.clear();
            return;
        }

        // Request the data for this category
        this.variableData.request(null, value, true).then(response => {
            if (!response.success && response.status > 0 && !response.shownError) {
                if (!this.categoryData.hasData()) {
                    setAlert("error", `Failed to load information for the category (${response.status})`)
                } else {
                    const selected = this.categoryData.response().find(x => x.id.toString() === ev.target.value);

                    if (selected == null) {
                        setAlert("error", `Failed to load information for unknown category (${response.status})`)
                    } else {
                        setAlert("error", `Failed to load information for category ${selected.name} (${response.status})`)
                    }
                }
            }
        });

        this.setCategorySelected(value)
    }

    /**
     * Show the selector dropdown.
     * @returns {any} Selector dropdown
     */
    selectorDropdown() {
        if (this.categoryData.hasData()) {
            return (<select className="form-select" value={this.categorySelected}
                            onChange={ev => this._selectCategory(ev)} required>
                <>
                    <option value="null">No category</option>
                    {this.categoryData.response().map(x => <option value={x.id}
                                                                   key={x.id}>{x.name}</option>)}
                </>
            </select>);
        }

        return (<select className="form-select" value={this.categorySelected} required>
            <option value="null">Not loaded yet</option>
        </select>);
    }
}

export default CategorySelector;