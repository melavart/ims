import {useContext, useState} from "react";
import {GlobalContext} from "../Layout.jsx";
import ApiRequestData from "../../utils/api.jsx";
import ErrorPage from "../ErrorPage.jsx";
import {GlobalModalContext, ModalContextProvider} from "../../utils/modal.jsx";
import ShowModal from "../../components/modals/ShowModal.jsx";
import {Link} from "react-router-dom";
import CreateProjectModal from "../../components/modals/CreateProjectModal.jsx";
import {UnixToString} from "../../utils/date.jsx";
import {setAlert} from "../../utils/alert.jsx";
import PropTypes from "prop-types";
import ConfirmationModal from "../../components/modals/ConfirmationModal.jsx";

function showProject(project, deletionRequest, refresh) {
    const targetUrl = "/manage/projects/" + project.id;
    return (
        <tr key={project.id}>
            <th scope="row">{project.name}</th>
            <td>{UnixToString(project.startDate)}</td>
            <td>{UnixToString(project.endDate)}</td>
            <td>
                <ConfirmationModal buttonText="Delete project" buttonClasses="btn btn-outline-danger"
                                   apiHelper={deletionRequest} onCompleted={refresh} pathExtension={project.id}>
                    Are you sure you want to <b>permanently</b> delete this project.
                    This will unlink <i>all</i> item groups from this project.
                </ConfirmationModal>
            </td>
        </tr>
    )
}

function ProjectsTable({apiData, search, refresh}) {
    const deleteProjectRequest = new ApiRequestData("/api/projects/", "DELETE", true);

    if (apiData.isRequesting() && !apiData.hasData()) {
        return (<></>);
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
            return (<div className="text-center">
                <h3>No projects found</h3>
                <p>
                    Try checking your search query or create a new project.
                </p>
            </div>);
        }

        return <table className="table table-hover">
            <thead>
            <tr>
                <th scope="col">Project name</th>
                <th scope="col">Start date</th>
                <th scope="col">End date</th>
                <th scope="col"></th>
            </tr>
            </thead>
            <tbody>
            {data.map(x => showProject(x, deleteProjectRequest, refresh))}
            </tbody>
        </table>
    }

    return (<div className="text-center">
        <h3>Failed to load</h3>
        <p>
            Failed to load the page information, refresh the page to try again.
        </p>
    </div>);
}

ProjectsTable.propTypes = {
    apiData: PropTypes.instanceOf(ApiRequestData).isRequired,
    search: PropTypes.string
}

function Projects() {
    const session = useContext(GlobalContext).session;
    const apiData = new ApiRequestData("/api/projects/", "GET", false, false);
    const [search, setSearch] = useState("");

    if (!session.isEmployee()) {
        return <ErrorPage status={403}/>
    }

    function makeRequest(force = false) {
        apiData.request(null, null, true, force).then(
            response => {
                if (!response.success && response.status >= -1 && !response.shownError) {
                    setAlert("error", `Failed to load the page information (${response.status}). 
                Refresh the page to try again.`);
                }
            }
        );
    }

    makeRequest();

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
            <CreateProjectModal created={() => makeRequest(true)}/>
            <form action={submitSearch}>
                <div className="input-group mb-3">
                    <input type="text" className="form-control" placeholder="Search" name="search" id="searchInput"
                           defaultValue={search}/>
                    <button className="btn btn-outline-primary px-4" type="submit"
                            onSubmit={event => event.preventDefault()}>
                        <i className="bi bi-search me-2"></i>
                        Search
                    </button>
                    <ShowModal modalId="Create.Project.Modal" classes="btn btn-outline-primary px-4">
                        <i className="bi bi-plus-circle me-2"></i> Create
                    </ShowModal>
                </div>
            </form>
        </GlobalModalContext.Provider>
        <ProjectsTable apiData={apiData} search={search} refresh={() => makeRequest(true)}/>
    </div>);

}

export default Projects;