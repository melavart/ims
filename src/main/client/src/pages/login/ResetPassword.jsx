import PropTypes from "prop-types";
import { setAlert } from "../../components/Alert";
import ApiRequestData from "../../utils/api";

const ResetPassword = ({change}) => {

    const newApiRequest = new ApiRequestData("/api/user/forgotPassword", "POST", true);

    const handleSubmit = async (event) => {

    event.preventDefault();


    const formData = new FormData(event.target);
    const formValues = Object.fromEntries(formData.entries());

    console.log(formValues);

    const {success, shownError} = await newApiRequest.request(formValues);

    if (success) {
        setAlert("Info", "Reset instructions are sent to your email.");
        console.log('the sent email is ', formValues.email)
    } else if (!shownError) {
            setAlert("Warning", "Reset request failed. Please try again.");
        
    }
}



    return (
        <div className="d-flex flex-column justify-content-center align-items-center mt-4 px-3 py-2">

            <div className="card p-4 shadow-lg">
                <div className="text-center mb-3">
                    <img className="img-fluid" src="/logo_text.png" style={{width: "300px"}} alt="logo"/>
                    <h4 className="fw-bold ">Inventory System</h4>
                    <h5 className="fw-semibold">Forgot password</h5>
                </div>
                <form onSubmit={handleSubmit}>
                    <div className="mb-2">
                        <input type="email" className="form-control" id="inputEmail1" aria-describedby="emailHelp"
                               name="email" placeholder="Email address"/>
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

export default ResetPassword;


ResetPassword.propTypes = {
    change: PropTypes.func.isRequired,
};