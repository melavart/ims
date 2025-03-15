import {Link} from "react-router-dom";
import ApiRequestData from "../../utils/api.jsx";
import {useState} from "react";
import {setAlert} from "../../components/Alert.jsx";
import {GlobalModalContext, ModalContextProvider} from "../../utils/modal.jsx";
import CreateCategoryModal from "../../components/modals/CreateCategoryModal.jsx";
import ShowModal from "../../components/modals/ShowModal.jsx";

function showCategory(category) {
    const targetUrl = "/manage/categories/" + category.id;
    return (
        <tr key={category.id}>
            <th scope="row">{category.id}</th>
            <td>{category.name}</td>
            <td>
                <Link className="btn btn-outline-primary" to={targetUrl}>
                    View
                </Link>
            </td>
        </tr>
    )
}

function Categories({apiData, search}) {
    if (apiData.isRequesting()) {
        return (<tr>
            <td><span className="placeholder col-4"></span></td>
            <td><span className="placeholder col-4"></span></td>
            <td><span className="placeholder col-4"></span></td>
        </tr>);
    }

    if (!apiData.hasData()) {
        return (<></>);
    }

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
        return (<div className="text-center">
            <h3>No categories found</h3>
            <p>
                Try checking your search query or <a href="#" onClick={() => {
            }}>create a new
                category</a>.
            </p>
        </div>);
    }

    return data.map(showCategory);
}

function Category() {
    const apiData = new ApiRequestData("/api/category/", "GET", false, false);
    const [search, setSearch] = useState("");
    apiData.request(null, null, true).then(
        response => {
            if (!response.success && response.status >= -1) {
                setAlert("error", `Failed to load the page information (${response.status}). 
                Refresh the page to try again.`);
            }
        }
    );

    function submitSearch(data) {
        const newSearch = data.get("search");

        if (newSearch == null || newSearch === "") {
            setSearch("");
        } else {
            setSearch(newSearch.toLowerCase());
        }
    }

    return (<div className="contents">
        <GlobalModalContext.Provider value={new ModalContextProvider()}>
            <CreateCategoryModal created={() => apiData.clear()}/>
            <form action={submitSearch}>
                <div className="input-group mb-3">
                    <input type="text" className="form-control" placeholder="Search" name="search" id="searchInput"
                           defaultValue={search}/>
                    <button className="btn btn-outline-primary px-4" type="submit"
                            onSubmit={event => event.preventDefault()}>
                        <i className="bi bi-search me-2"></i>
                        Search
                    </button>
                    <ShowModal text={<><i className="bi bi-plus-circle me-2"></i>Create</>}
                               modalId="Create.Category.Modal" classes="btn btn-outline-primary px-4"/>
                </div>
            </form>
        </GlobalModalContext.Provider>
        <table className="table table-hover">
            <thead>
            <tr>
                <th scope="col">Category id</th>
                <th scope="col">Category</th>
                <th scope="col"></th>
            </tr>
            </thead>
            <tbody>
            <Categories apiData={apiData} search={search}/>
            </tbody>
        </table>
    </div>);
}

export default Category;