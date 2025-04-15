import ApiRequestData from "../../utils/api";
import {useContext} from "react";
import {GlobalContext} from "../Layout.jsx";
import PropTypes from "prop-types";
import Login from "./Login.jsx";

const OneTimeLogin = ({change}) => {
    const context = useContext(GlobalContext);
    const loginRequest = new ApiRequestData("/api/user/login", "POST", true);

    function handleSubmit(loginData) {
        const loginValues = Object.fromEntries(loginData);
        console.log(loginValues);

        loginRequest.request(loginValues, null, true).then(response =>
            console.log(response)
        );

        context.session.createSession({}, "TOKEN", Date.now() + 60 * 60 * 1000, "admin");
    }

    return (
        <div className="d-flex flex-column justify-content-center align-items-center mt-4">

            <div className="card p-4 shadow-lg">
                <div className="text-center mb-3">
                    <img className="img-fluid" src="/logo_text.png" style={{maxWidth: "300px"}} alt="logo"/>
                    <h4 className="fw-bold ">Inventory System</h4>
                    <h5 className="fw-semibold">Please enter your one time password</h5>
                </div>
                <form action={handleSubmit}>
                    <div className="mb-2">
                        <input type="email" className="form-control" id="email" name="email"
                               aria-describedby="emailHelp" placeholder="Email address" required/>
                    </div>
                    <div className="mb-3">
                        <input type="password" className="form-control" id="password" name="password"
                               placeholder="Password" required/>
                    </div>
                    <div className="mb-3 form-check">
                        <input type="checkbox" className="form-check-input" id="check" name="remember"/>
                        <label className="form-check-label" htmlFor="check">Remember me</label>
                    </div>
                    <div className="d-flex justify-content-center">
                        <button type="submit" className="btn btn-primary px-5" onSubmit={ev => ev.preventDefault()}>
                            Log in
                        </button>
                    </div>
                </form>
                <div className="text-center mt-3">
                    Forgot your <a href="#" onClick={() => change("reset")}
                                   className="text-decoration-underline">password</a>?
                    <br/>
                    Or, create a <a href="#" onClick={() => change("signup")} className="text-decoration-underline">
                    new account
                </a>
                </div>
            </div>
        </div>
    );
};

OneTimeLogin.propTypes = {
    change: PropTypes.func.isRequired
}

export default OneTimeLogin;
