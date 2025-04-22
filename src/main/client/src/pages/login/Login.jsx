import PropTypes from "prop-types";
import ApiRequestData from "../../utils/api";
import {useContext} from "react";
import {GlobalContext} from "../Layout.jsx";
import {setAlert} from "../../utils/alert.jsx";

const Login = ({change}) => {
    const {session} = useContext(GlobalContext);
    const loginRequest = new ApiRequestData("/api/user/login", "POST", true);

    function handleSubmit(event) {
        event.preventDefault();
        const loginData = new FormData(event.target);
        const loginValues = Object.fromEntries(loginData.entries());

        loginRequest.request(loginValues, null, true).then(response => {

            if (response.success) {
                const user = response.data.user
                const role = (user.role === 2) ? "admin" : (user.role === 1) ? "employee" : "guest";
                session.createSession(user, response.data.token, Date.now() + 3 * 60 * 60 * 1000, role);
               
            } else if (response.status === 0 || response.status === 401 || response.status === 404) {
                setAlert("warning", "Invalid credentials.")
            } else if (response.status === 500) {
                setAlert("warning", "Internal server error.")
            } else if (response.status === -1) {
                setAlert("warning", "Please ensure the server is available.")
            } else {
                setAlert("info", "Authentication failed. Please try again later.")
            }
        }
        );

    }

    return (
        <div className="d-flex flex-column justify-content-center align-items-center mt-4 px-3 py-2">

            <div className="card p-4 shadow-lg">
                <div className="text-center mb-3">
                    <img className="img-fluid" src="/logo_text.png" style={{width: "300px"}} alt="logo"/>
                    <h4 className="fw-bold ">Inventory System</h4>
                    <h5 className="fw-semibold">Please log in</h5>
                </div>
                <form onSubmit={handleSubmit}>
                    <div className="mb-2">
                        <input type="email" className="form-control" id="email" name="email"
                               aria-describedby="emailHelp" placeholder="Email address" required/>
                    </div>
                    <div className="mb-3">
                        <input type="password" className="form-control" id="password" name="password"
                               placeholder="Password" required/>
                    </div>
                    <br/>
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
                    Request a <a href="#" onClick={() => change("getonetimepassword")}
                                   className="text-decoration-underline">one time password</a>
                    <br/>
                    Or, create a <a href="#" onClick={() => change("signup")} className="text-decoration-underline">
                    new account
                </a>
                </div>
            </div>
        </div>
    );
};

Login.propTypes = {
    change: PropTypes.func.isRequired
}

export default Login;
