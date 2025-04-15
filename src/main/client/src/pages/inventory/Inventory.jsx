import ApiRequestData from "../../utils/api.jsx";
import {useContext, useState} from "react";
import {GlobalContext} from "../Layout.jsx";
import getApiUrl from "../../utils/dev.jsx";
import {setAlert} from "../../utils/alert.jsx";
import CollectionsList from "../../components/inventory/CollectionsList.jsx";
import CollectionFilter from "../../components/inventory/CollectionFilter.jsx";

function Inventory() {
    const {session} = useContext(GlobalContext);
    const apiData = new ApiRequestData("/api/collections/", "GET", false, false);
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

    makeRequest()

    return (
        <div className="contents">
            <CollectionFilter/>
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
                {<CollectionsList apiData={apiData} search={search} stocks={loadedStock.data}/>}
            </ul>
        </div>
    );
}

export default Inventory;