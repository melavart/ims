import {Outlet} from "react-router-dom";
import Navbar from "../components/Navbar";

const Layout = ({bag}) => {
    return (
        <div>
            <Navbar bag={bag}/>
            <Outlet/>
        </div>
    )
};

export default Layout;