import {Link} from "react-router-dom";
import ApiRequestData from "../../utils/api.jsx";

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

function Categories({apiData}) {
    if (apiData.hasData()) {
        return apiData.response().map(showCategory);
    }

    return (<tr>
        <td><span className="placeholder col-4"></span></td>
        <td><span className="placeholder col-4"></span></td>
        <td><span className="placeholder col-4"></span></td>
    </tr>);
}

function Category() {
    const apiData = new ApiRequestData("/api/category/", "GET");
    apiData.request();

    return (<div className="contents">
        <form>
            <div className="input-group mb-3">
                <input type="text" className="form-control" placeholder="Search" id="searchInput"/>
                <button className="btn btn-outline-primary px-4" type="submit">
                    <i className="bi bi-search me-2"></i>
                    Search
                </button>
            </div>
        </form>
        <table className="table table-hover">
            <thead>
            <tr>
                <th scope="col">Category id</th>
                <th scope="col">Category</th>
                <th scope="col"></th>
            </tr>
            </thead>
            <tbody>
            <Categories apiData={apiData}/>
            </tbody>
        </table>
    </div>);
}

export default Category;