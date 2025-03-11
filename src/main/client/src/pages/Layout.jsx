import {Outlet} from "react-router-dom";
import {createContext} from "react";
import Account from "./Account";
import Navbar from "../components/Navbar";
import Alerts from "../components/Alert.jsx";
import Bag from "../utils/bag.jsx";
import AlertsHelper from "../utils/alert.jsx";

const GlobalContext = createContext(null);

const Layout = () => {
    return (
        <GlobalContext.Provider value={{alerts: new AlertsHelper(), bag: new Bag()}}>
            <Alerts/>
            <Navbar/>
            <Account/>
            <Outlet/>
        </GlobalContext.Provider>
    )
};

export {Layout, GlobalContext};