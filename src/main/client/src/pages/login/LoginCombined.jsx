import {useState} from "react";
import Login from "./Login.jsx";
import OneTimeLogin from "./OneTimeLogin.jsx";
import Signup from "./Signup.jsx";
import ResetPassword from "./ResetPassword.jsx";
import SendOneTimePassword from "./SendOneTimePassword.jsx";

function LoginCombined() {
    const [menu, setMenu] = useState("login");

    if (menu === "reset") {
        return <ResetPassword change={setMenu}/>
    } else if (menu === "signup") {
        return <Signup change={setMenu}/>
    } else if (menu === "getonetimepassword") {
        return <SendOneTimePassword change={setMenu}/>
    } else if (menu === "onetimelogin") {
        return <OneTimeLogin change={setMenu}/>
    } else {
        return <Login change={setMenu}/>
    }
}

export default LoginCombined;