import {Outlet} from "react-router-dom";
import Navbar from "../components/Navbar";
import Account from "./Account";

const Layout = ({bag}) => {
    return (
        <div>
            <Navbar bag={bag}/>
            <Account/>
            <Outlet/>
        </div>
    )
};

export default Layout;