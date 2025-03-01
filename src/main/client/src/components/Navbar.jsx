import {Link, useLocation} from "react-router-dom";
import {pages} from "../data/pages";
import logo from "/logo.png";
import DarkModeToggle from "./DarkModeToggle.jsx";

function LocationsMatch(currentLocation, storedLocation) {
    if (currentLocation.endsWith("/") && currentLocation !== "/") {
        return currentLocation === storedLocation + "/"
    }

    return currentLocation === storedLocation;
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
                    <ul className="navbar-nav me-auto mb-2 mb-lg-0">
                        {pages.map(({text, url}) => {
                            let classes;
                            if (LocationsMatch(path, url)) {
                                classes = "nav-link active"
                            } else {
                                classes = "nav-link"
                            }

                            return (<li className="nav-item" key={url}>
                                <Link className={classes} to={url}>{text}</Link>
                            </li>);
                        })}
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
                                <li><Link className="dropdown-item" to="/account">Account</Link></li>
                                <li>
                                    <DarkModeToggle styleClasses={"dropdown-item"}/>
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