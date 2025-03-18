import {Outlet} from "react-router-dom";
import {createContext, useRef, useState} from "react";
import Account from "./Account";
import Navbar from "../components/Navbar";
import {Alert, AlertContext} from "../components/Alert.jsx";
import Bag from "../utils/bag.jsx";

const GlobalContext = createContext(null);

const Layout = () => {
    const [alert, setAlert] = useState(null);
    const alertRef = useRef(null);

    return (
        <AlertContext.Provider value={{alert, setAlert, alertRef}}>
            <GlobalContext.Provider value={{bag: new Bag()}}>
                <div className="toast-container position-fixed bottom-0 end-0 p-3">
                    <Alert alertRef={alertRef} alert={alert}/>
                </div>
                <Navbar/>
                <Account/>
                <Outlet/>
            </GlobalContext.Provider>
        </AlertContext.Provider>
    )
};

export {
    Layout, GlobalContext
};