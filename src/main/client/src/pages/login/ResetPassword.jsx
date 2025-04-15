import PropTypes from "prop-types";
import Login from "./Login.jsx";

const ResetPassword = ({change}) => {
    return (
        <div className="d-flex flex-column justify-content-center align-items-center mt-4">

            <div className="card p-4 shadow-lg">
                <div className="text-center mb-3">
                    <img className="img-fluid" src="/logo_text.png" style={{width: "300px"}} alt="logo"/>
                    <h4 className="fw-bold ">Inventory System</h4>
                    <h5 className="fw-semibold">Forgot password</h5>
                </div>
                <form>
                    <div className="mb-2">
                        <input type="email" className="form-control" id="inputEmail1" aria-describedby="emailHelp"
                               placeholder="Email address"/>
                        <div id="emailHelp" className="form-text">Please enter your email to reset your password.</div>
                    </div>
                    <div className="d-flex justify-content-center">
                        <button type="submit" className="btn btn-primary px-5">Send</button>
                    </div>
                </form>
                <div className="text-center mt-3">
                    Or <a href="#" onClick={() => change("login")} className="text-decoration-underline">
                        Login
                    </a>
                </div>
            </div>
        </div>
    );
};

ResetPassword.propTypes = {
    change: PropTypes.func.isRequired
}

export default ResetPassword;
