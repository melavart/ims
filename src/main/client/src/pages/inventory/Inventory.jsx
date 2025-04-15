import ApiRequestData from "../../utils/api.jsx";
import {useContext, useState} from "react";
import {GlobalContext} from "../Layout.jsx";
import getApiUrl from "../../utils/dev.jsx";
import CollectionsList from "../../components/inventory/CollectionsList.jsx";
import CollectionFilter from "../../components/inventory/CollectionFilter.jsx";

function Inventory() {
    const {session} = useContext(GlobalContext);
    const apiData = new ApiRequestData("/api/collections/", "GET", false, false);
    const variableApiData = new ApiRequestData("/api/collections/filter/variables", "POST", false, false);
    const categoryApiData = new ApiRequestData("/api/collections/filter/", "GET", false, false);
    const [loadedStock, setLoadedStock] = useState({update: 0, data: {}});
    const [search, setSearch] = useState("");

    function requestStock(item) {
        if (item.type !== 0) {
            return;
        }

        fetch(getApiUrl("/api/collections/" + item.id + "/item"), {headers: {"Authorization": `Bearer ${session.session.token}`}}).then(result => {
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

    function submitSearch(data) {
        const newSearch = data.get("search");

        if (newSearch == null || newSearch === "") {
            setSearch("");
        } else {
            setSearch(newSearch.toLowerCase());
        }
    }

    let dataToUse = apiData;
    if (categoryApiData.hasData()) {
        dataToUse = categoryApiData;
    }

    if (variableApiData.hasData()) {
        dataToUse = variableApiData;
    }

    return (
        <div className="contents">
            <CollectionFilter apiData={apiData} variableApiData={variableApiData} categoryApiData={categoryApiData}
                              requestStock={requestStock}/>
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
                {<CollectionsList apiData={dataToUse} search={search} stocks={loadedStock.data}/>}
            </ul>
        </div>
    );
}

export default Inventory;