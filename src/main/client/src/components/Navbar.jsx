import {Link, useLocation} from "react-router-dom";
import {pages} from "../data/pages";
import logo from "/logo.png";
import DarkModeToggle from "./DarkModeToggle.jsx";

function RemoveEmpty(list) {
    let i = 0;
    let result = [];
    while (i < list.length) {
        if (list[i] !== "") {
            result.push(list[i]);
        }

        i++;
    }

    return result;
}

function LocationsMatch(location, currentPath) {
    if (!currentPath.startsWith("/")) {
        currentPath = "/" + currentPath;
    }

    const splitLocation = RemoveEmpty(location.split("/"));
    const splitPath = RemoveEmpty(currentPath.split("/"));

    if (splitLocation.length !== splitPath.length) {
        return false;
    }

    for (let i = 0; i < splitLocation.length; i++) {
        if (splitLocation[i] === "*") {
            continue;
        }

        if (splitLocation[i] !== splitPath[i]) {
            return false;
        }
    }

    return true;
}

function LocationSelected(element, path) {
    if (element.url != null && LocationsMatch(element.url, path)) {
        return true;
    }

    if (element.subPages != null) {
        for (const subPage of element.subPages) {
            if (LocationSelected(subPage, path)) {
                return true;
            }
        }
    }

    for (const url of element.additional) {
        if (LocationsMatch(url, path)) {
            return true;
        }
    }
}

function createNavigation(element, path) {
    let classes;

    if (LocationSelected(element, path)) {
        classes = "nav-link active"
    } else {
        classes = "nav-link"
    }

    if (element.url == null) {
        return (
            <li className="nav-item dropdown" key={element.text}>
                <a className={classes + " dropdown-toggle"} href="#" role="button" data-bs-toggle="dropdown"
                   aria-expanded="false">
                    {element.text}
                </a>
                <ul className="dropdown-menu">
                    {element.subPages.map(subElement => {
                        return (<li key={subElement.url}>
                            <Link className="dropdown-item" to={subElement.url}>{subElement.text}</Link>
                        </li>)
                    })}
                </ul>
            </li>
        );
    }

    return (
        <li className="nav-item" key={element.url}>
            <Link className={classes} to={element.url}>{element.text}</Link>
        </li>
    );
}

function Navbar() {
    const path = useLocation().pathname;

    return (
        <nav className="navbar navbar-expand-lg bg-primary">
            <div className="container-fluid">
                <a className="navbar-brand fw-semibold" href="#">
                    <img src={logo} width="35" height="35" className="mx-2" alt=""/>
                    Inventory System
                </a>
                <button className="navbar-toggler" type="button" data-bs-toggle="collapse"
                        data-bs-target="#navbarSupportedContent" aria-controls="navbarSupportedContent"
                        aria-expanded="false" aria-label="Toggle navigation">
                    <span className="navbar-toggler-icon"></span>
                </button>
                <div className="collapse navbar-collapse" id="navbarSupportedContent">
                    <ul className="navbar-nav nav-underline me-auto mb-2 mb-lg-0">
                        {pages.map(element => createNavigation(element, path))}
                    </ul>
                    <div className="d-flex justify-content-center">
                        <button type="button" className="btn btn-outline-dark position-relative me-3">
                            <i className="bi bi-bag-fill"></i>
                            <span className="position-absolute top-0 start-100 translate-middle badge rounded-pill
                                bg-dark">
                                0
                                <span className="visually-hidden">Bag contents</span>
                            </span>
                        </button>
                        <div className="dropdown">
                            <button className="btn btn-outline-dark dropdown-toggle" type="button"
                                    data-bs-toggle="dropdown" aria-expanded="false">
                                mXXXXXXX
                            </button>
                            <ul className="dropdown-menu dropdown-menu-end">
                                <li>    <a className="dropdown-item" href="#" data-bs-toggle="modal" data-bs-target="#staticBackdrop">
                                            Account
                                        </a></li>
                                <li>
                                    <DarkModeToggle styleClasses={"dropdown-item"}/>
                                </li>
                                <li>
                                    <hr className="dropdown-divider"/>
                                </li>
                                <li>
                                    <Link className="dropdown-item" to={"/logout"}>Logout</Link>
                                </li>
                            </ul>
                        </div>
                    </div>
                </div>
            </div>
        </nav>
    );
}

export default Navbar;