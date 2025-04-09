import {useState} from "react";
import Login from "./Login.jsx";
import Signup from "./Signup.jsx";
import ResetPassword from "./ResetPassword.jsx";

function LoginCombined() {
    const [menu, setMenu] = useState("login");

    if (menu === "reset") {
        return <ResetPassword change={setMenu}/>
    } else if (menu === "signup") {
        return <Signup change={setMenu}/>
    } else {
        return <Login change={setMenu}/>
    }
}

export default LoginCombined;