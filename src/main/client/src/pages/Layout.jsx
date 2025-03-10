import {Outlet} from "react-router-dom";
import Navbar from "../components/Navbar";
import Account from "./Account";

const Layout = () => {
    return (
        <div>
            <Navbar/>
            <Account/>
            <Outlet/>
        </div>
    )
};

export default Layout;