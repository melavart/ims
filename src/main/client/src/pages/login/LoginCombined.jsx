import {useState} from "react";
import Login from "./Login.jsx";
import OneTimeLogin from "./OneTimeLogin.jsx";
import Signup from "./Signup.jsx";
import ResetPassword from "./ResetPassword.jsx";
import SendOneTimePassword from "./SendOneTimePassword.jsx";
import SetNewPassword from "./SetNewPassword.jsx";
import {useSearchParams} from "react-router-dom";



function LoginCombined() {

    const [menu, setMenu] = useState("login");
    const [email, setEmail] = useState("");

    const change = (nextMenu, emailParam = null) => {
        if (emailParam) {
            setEmail(emailParam);
        }
        setMenu(nextMenu);
    };

    const [newPsw, setNewPsw] = useState(true);
    const [searchParams] = useSearchParams();
    const token = searchParams.get("token");
    const mail = searchParams.get("email");
    console.log('mail is ', email)
    if (mail && token) {
        console.log("arrived here")
        return <SetNewPassword/>;
    }

    if (menu === "reset") {
        return <ResetPassword change={change}/>
    }  else if (menu === "signup") {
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