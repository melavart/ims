import {Link} from "react-router-dom";
import countStock from "../../utils/inventory.jsx";
import ApiRequestData from "../../utils/api.jsx";
import {setAlert} from "../../components/Alert.jsx";
import {useContext, useState} from "react";
import {GlobalContext} from "../Layout.jsx";
import CategorySelector from "../../utils/category.jsx";
import FormInput from "../../components/form/FormInput.jsx";
import {StateForm} from "../../components/form/StateForm.jsx";
import CheckFormInput from "../../components/form/CheckFormInput.jsx";
import getApiUrl from "../../utils/dev.jsx";

function showFilter(variable) {
    // TODO: add all constraints

    if (variable.type === 0) {
        return (<div className="mb-3">
            <label htmlFor="category-select" className="form-label h5"><b>{variable.name}</b></label>
            <div className="form-check form-switch">
                <CheckFormInput className="form-check-input" type="checkbox" role="switch"
                                id={variable.name + "-indeterminate"} defaultValue={true}/>
                <label className="form-check-label" htmlFor={variable.name + "-indeterminate"}>
                    Include empty values (indeterminate)
                </label>
            </div>
            <div className="form-check">
                <CheckFormInput className="form-check-input" type="checkbox" id={variable.name + "-true"}
                                defaultValue={false}/>
                <label className="form-check-label" htmlFor={variable.name + "-true"}>
                    True
                </label>
            </div>
            <div className="form-check">
                <CheckFormInput className="form-check-input" type="checkbox" id={variable.name + "-false"}
                                defaultValue={false}/>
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
                <CheckFormInput className="form-check-input" type="checkbox" role="switch"
                                id={variable.name + "-indeterminate"} defaultValue={true}/>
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
                <CheckFormInput className="form-check-input" type="checkbox" role="switch"
                                id={variable.name + "-indeterminate"} defaultValue={true}/>
                <label className="form-check-label" htmlFor={variable.name + "-indeterminate"}>
                    Include empty values (indeterminate)
                </label>
            </div>
            <div className="form-check form-switch">
                <CheckFormInput className="form-check-input" type="checkbox" role="switch"
                                id={variable.name + "-" + "Value A"} defaultValue={true}/>
                <label className="form-check-label" htmlFor={variable.name + "-" + "Value A"}>
                    Value A
                </label>
            </div>
            <div className="form-check form-switch">
                <CheckFormInput className="form-check-input" type="checkbox" role="switch"
                                id={variable.name + "-" + "Value B"} defaultValue={true}/>
                <label className="form-check-label" htmlFor={variable.name + "-" + "Value B"}>
                    Value B
                </label>
            </div>
            <div className="form-check form-switch">
                <CheckFormInput className="form-check-input" type="checkbox" role="switch"
                                id={variable.name + "-" + "Value C"} defaultValue={true}/>
                <label className="form-check-label" htmlFor={variable.name + "-" + "Value C"}>
                    Value C
                </label>
            </div>
            <div className="form-check form-switch">
                <CheckFormInput className="form-check-input" type="checkbox" role="switch"
                                id={variable.name + "-" + "Value D"} defaultValue={true}/>
                <label className="form-check-label" htmlFor={variable.name + "-" + "Value D"}>
                    Value D
                </label>
            </div>
            <div className="form-check form-switch">
                <CheckFormInput className="form-check-input" type="checkbox" role="switch"
                                id={variable.name + "-" + "Value E"} defaultValue={true}/>
                <label className="form-check-label" htmlFor={variable.name + "-" + "Value E"}>
                    Value E
                </label>
            </div>
        </div>);
    }

    return <></>;
}


function showItem(itemGroup, stock) {
    const targetUrl = "/inventory/" + itemGroup.id;
    return (
        <li className="list-group-item d-flex justify-content-between align-items-start" key={itemGroup.id}>
            <div className="ms-2 me-auto">
                <div className="fw-bold">{itemGroup.name}</div>
                Room: {itemGroup.room ? itemGroup.room : "Unknown room"}
            </div>
            <div className="d-flex justify-content-end flex-column">
                <span className="badge text-bg-primary text-light rounded-pill mb-2">
                   Available: {countStock(itemGroup, stock)}
                </span>
                <Link className="badge text-bg-primary text-light rounded-pill" to={targetUrl}>
                    View
                </Link>
            </div>
        </li>);
}

function Collections({apiData, search, stocks}) {
    const session = useContext(GlobalContext).session;

    if (apiData.isRequesting() && !apiData.hasData()) {
        return (<il>
            <div className="spinner-border text-primary" role="status">
                <span className="visually-hidden">Loading...</span>
            </div>
        </il>);
    }

    if (apiData.hasData()) {
        let data = apiData.response();

        if (search !== "") {
            let filtered = [];
            for (const item of data) {
                if (item.name.toLowerCase().includes(search)) {
                    filtered.push(item);
                }
            }

            data = filtered;
        }

        if (data.length === 0) {
            return (<il className="text-center">
                <h3>No items found</h3>
                <p>
                    {
                        session.isAdmin() ?
                            <>Try checking your search query or <Link to="/manage/create-item">create a new
                                item</Link>.</> :
                            <>Try checking your search query.</>
                    }
                </p>
            </il>);
        }

        return data.map(x => showItem(x, stocks[x.id]));
    }

    return (<il className="text-center">
        <h3>Failed to load</h3>
        <p>
            Failed to load the page information, refresh the page to try again.
        </p>
    </il>);
}


function Inventory() {
    const {session} = useContext(GlobalContext);
    const apiData = new ApiRequestData("/api/collections/", "GET", false, false);
    const categorySelector = new CategorySelector();
    const [loadedStock, setLoadedStock] = useState({update: 0, data: {}});
    const [search, setSearch] = useState("");

    function requestStock(item) {
        if (item.type !== 0) {
            return;
        }

        fetch(getApiUrl("/api/collections/" + item.id + "/item"), {headers: {"Authentication": session.session.token}}).then(result => {
            if (result.ok) {
                result.json().then(json => { // Update the loaded info, causing a refresh
                    let data = loadedStock.data;
                    data[item.id] = json;
                    setLoadedStock({
                        update: loadedStock.update + 1,
                        data: data
                    })
                })
            }
        })
    }

    function makeRequest(force = false) {
        apiData.request(null, null, true, force).then(
            response => {
                if (response.success) {
                    for (const item of response.data) {
                        requestStock(item);
                    }
                } else if (response.status >= -1 && !response.shownError) {
                    setAlert("error", `Failed to load the page information (${response.status}). 
                Refresh the page to try again.`);
                }
            }
        );
    }

    function submitSearch(data) {
        const newSearch = data.get("search");

        if (newSearch == null || newSearch === "") {
            setSearch("");
        } else {
            setSearch(newSearch.toLowerCase());
        }
    }

    function showVariables() {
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


    makeRequest()

    return (
        <div className="contents">
            <StateForm>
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
                        {showVariables()}
                        <button className="btn btn-primary w-75 mt-auto mx-auto" type="button"
                                data-bs-dismiss="offcanvas">
                            Apply filters
                        </button>
                    </div>
                </div>
            </StateForm>
            {/*Desktop form for searching and filter button*/}
            <form className="d-none d-sm-flex mt-2 mx-2" action={submitSearch}>
                <div className="input-group mb-3">
                    <input type="text" className="form-control" placeholder="Search" name="search"/>
                    <button className="btn btn-outline-primary px-4" type="submit">
                        <i className="bi bi-search me-2"></i>
                        Search
                    </button>
                    <button className="btn btn-outline-primary px-4" type="button"
                            data-bs-toggle="offcanvas" data-bs-target="#filterCanvas"
                            aria-controls="filterCanvas">
                        <i className="bi bi-funnel me-2"></i>
                        Filter
                    </button>
                </div>
            </form>
            {/*Phone form for searching and filter button*/}
            <form className="d-sm-none mt-2 mx-2" action={submitSearch}>
                <div className="mb-3">
                    <input type="text" className="form-control mb-2" placeholder="Search" name="search"/>
                    <div className="d-flex justify-c ontent-around gap-2">
                        <button className="btn btn-outline-primary px-4 flex-grow-1" type="submit">
                            <i className="bi bi-search me-2"></i>
                            Search
                        </button>
                        <button className="btn btn-outline-primary px-4 flex-grow-1" type="button"
                                data-bs-toggle="offcanvas" data-bs-target="#filterCanvas"
                                aria-controls="filterCanvas">
                            <i className="bi bi-funnel me-2"></i>
                            Filter
                        </button>
                    </div>
                </div>
            </form>
            <ul className="list-group list-group-flush">
                {<Collections apiData={apiData} search={search} stocks={loadedStock.data}/>}
            </ul>
        </div>
    );
}

export default Inventory;