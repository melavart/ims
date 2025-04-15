import {Outlet} from "react-router-dom";
import {createContext, useRef, useState} from "react";
import Account from "./Account";
import Navbar from "../components/Navbar";
import Bag from "../utils/bag.jsx";
import Session from "../utils/session.jsx";
import LoginCombined from "./login/LoginCombined.jsx";
import {AlertContext} from "../utils/alert.jsx";
import Alert from "../components/Alert.jsx";

const GlobalContext = createContext(null);

const Layout = () => {
    const [alert, setAlert] = useState(null);
    const alertRef = useRef(null);
    const session = new Session();

    return (
        <AlertContext.Provider value={{alert, setAlert, alertRef}}>
            <GlobalContext.Provider value={{bag: new Bag(), session}}>
                <div className="toast-container position-fixed bottom-0 end-0 p-3">
                    <Alert alertRef={alertRef} alert={alert}/>
                </div>
                <Navbar/>
                <Account/>
                {session.hasSession() ? <Outlet/> : <LoginCombined/>}
            </GlobalContext.Provider>
        </AlertContext.Provider>
    )
};

export {
    Layout, GlobalContext
};