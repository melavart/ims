import {useState} from "react";
import Login from "./Login.jsx";
import OneTimeLogin from "./OneTimeLogin.jsx";
import Signup from "./Signup.jsx";
import ResetPassword from "./ResetPassword.jsx";
import SendOneTimePassword from "./SendOneTimePassword.jsx";
import SetNewPassword from "./SetNewPassword.jsx"

function LoginCombined() {
    const [menu, setMenu] = useState("login");
    const [email, setEmail] = useState("");

    const change = (nextMenu, emailParam = null) => {
        if (emailParam) {
            setEmail(emailParam);
        }
        setMenu(nextMenu);
    };

    if (menu === "reset") {
        return <ResetPassword change={change}/>
    } else if (menu === "resetPassword") {
        return <SetNewPassword change={change}/>
    } else if (menu === "signup") {
        return <Signup change={change}/>
    } else if (menu === "getonetimepassword") {
        return <SendOneTimePassword change={change}/>
    } else if (menu === "onetimelogin") {
        return <OneTimeLogin change={change} email={email}/>
    } else {
        return <Login change={change}/>
    }
}

export default LoginCombined;