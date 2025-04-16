import {Link, useLocation} from "react-router-dom";
import {pages} from "../data/pages";
import logo from "/logo.png";
import LocationSelected from "../utils/navigation.jsx";
import {useContext} from "react";
import {GlobalContext} from "../pages/Layout.jsx";
import DarkModeToggle from "./DarkModeToggle.jsx";

function checkPermissions(element, session) {
    if (element.required === "admin" && !session.isAdmin()) {
        return false;
    }

    return !(element.required === "employee" && !session.isEmployee());
}

function createNavigation(element, path, session) {
    if (!checkPermissions(element, session)) {
        return <></>
    }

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
                        if (!checkPermissions(subElement, session)) {
                            return <></>
                        }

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
    const {bag, session} = useContext(GlobalContext);

    return (
        <nav className="navbar navbar-expand-lg bg-primary">
            <div className="container-fluid">
                <Link className="navbar-brand fw-semibold text-light" to="/">
                    <img src={logo} width="35" height="35" className="mx-2" alt=""/>
                    Inventory System
                </Link>
                <button className="navbar-toggler" type="button" data-bs-toggle="collapse"
                        data-bs-target="#navbarSupportedContent" aria-controls="navbarSupportedContent"
                        aria-expanded="false" aria-label="Toggle navigation">
                    <span className="navbar-toggler-icon"></span>
                </button>
                <div className="collapse navbar-collapse" id="navbarSupportedContent">
                    {
                        session.hasSession() ? <>
                                <ul className="navbar-nav nav-underline me-auto mb-2 mb-lg-0">
                                    {pages.map(element => createNavigation(element, path, session))}
                                </ul>
                                <div className="d-flex justify-content-center">
                                    <Link className="btn btn-outline-dark position-relative me-3" to="/checkout">
                                        <i className="bi bi-bag-fill"></i>
                                        <span className="position-absolute top-0 start-100 translate-middle badge rounded-pill
                                bg-dark">
                                {bag.bagCount()}
                                            <span className="visually-hidden">Bag contents</span>
                            </span>
                                    </Link>
                                    <div className="dropdown">
                                        <button className="btn btn-outline-dark dropdown-toggle" type="button"
                                                data-bs-toggle="dropdown" aria-expanded="false">
                                            {session.session.account.universityId ? session.session.account.universityId : "mXXXXXXX"}
                                        </button>
                                        <ul className="dropdown-menu dropdown-menu-end">
                                            <li><a className="dropdown-item" href="#" data-bs-toggle="modal"
                                                   data-bs-target="#staticBackdrop">
                                                Account
                                            </a></li>
                                            <li>
                                                <DarkModeToggle styleClasses={"dropdown-item"}/>
                                            </li>
                                            <li>
                                                <hr className="dropdown-divider"/>
                                            </li>
                                            <li>
                                                <Link className="dropdown-item" to="/"
                                                      onClick={() => session.destroySession()}>
                                                    Logout
                                                </Link>
                                            </li>
                                        </ul>
                                    </div>
                                </div>
                            </> :
                            <>
                                <DarkModeToggle styleClasses={"btn btn-outline-dark ms-auto me-2"} smallButton={true}/>
                            </>
                    }
                </div>
            </div>
        </nav>
    );
}

export default Navbar;