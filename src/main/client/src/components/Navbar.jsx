import {Link} from "react-router-dom";
import logo from "/logo.png"

function Navbar() {

    return (
        <nav className="navbar navbar-expand-lg bg-body-tertiary sticky-top py-0">
        <div className="container-fluid" style={{ backgroundColor: "#51C0A9", height:"10vh"}}>
            <a className="navbar-brand text-white fw-semibold" href="#">
            <img src={logo} width="35" height="35" className="ps-logo mx-2"/>
                Inventory System</a>
            <button className="navbar-toggler" type="button" data-bs-toggle="collapse"
                    data-bs-target="#navbarSupportedContent" aria-controls="navbarSupportedContent"
                    aria-expanded="false" aria-label="Toggle navigation">
                <span className="navbar-toggler-icon"></span>
            </button>
            <div className="collapse navbar-collapse" id="navbarSupportedContent">
                <ul className="navbar-nav me-auto mb-2 mb-lg-0">
                    <li className="nav-item">
                        <Link className="nav-link text-white" to="/">Home</Link>
                    </li>
                    <li className="nav-item">
                        <Link className="nav-link text-white" to="/inventory">Inventory</Link>
                    </li>
                    <li className="nav-item">
                        <Link className="nav-link text-white" to="/orders">Orders</Link>
                    </li>
                    <li className="nav-item">
                        <Link className="nav-link text-white" to="/manage">Manage</Link>
                    </li>
                </ul>
                <div>
                    <Link className="nav-link text-white" to="/account">mXXXXXXX</Link>
                </div>
            </div>
        </div>
    </nav>
    );
}
export default Navbar;