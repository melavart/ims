import PropTypes from "prop-types";
import ApiRequestData from '../../utils/api';
import { setAlert } from "../../utils/alert";

const SendOneTimePassword = ({change}) => {

    const newApiRequest = new ApiRequestData("/api/user/otp/request", "POST", true);

        const handleSubmit = async (event) => {

        event.preventDefault();
        setAlert("Info", "Received OTP request.");

        const formData = new FormData(event.target);
        const formValues = Object.fromEntries(formData.entries());


        const {success, shownError} = await newApiRequest.request(formValues);

        if (success) {
            setAlert("Info", "OTP is sent to your email.");
            change("onetimelogin", formValues.email)

        } else if (!shownError) {
                setAlert("Warning", "OTP request failed. Please try again.");
            
        }
    }


    return (
        <div className="d-flex flex-column justify-content-center align-items-center mt-4 px-3 py-2">

            <div className="card p-4 shadow-lg">
                <div className="text-center mb-3">
                    <img className="img-fluid" src="/logo_text.png" style={{maxWidth: "300px"}} alt="logo"/>
                    <h4 className="fw-bold ">Inventory System</h4>
                    <h5 className="fw-semibold">Request one time password</h5>
                </div>
                <form onSubmit={handleSubmit}>
                    <div className="mb-2">
                        <input type="email" className="form-control" name="email" aria-describedby="emailHelp"
                               placeholder="Email address"/>
                        <div id="emailHelp" className="form-text">
                        </div>
                    </div>
                    <div className="mb-5 d-flex justify-content-center">
                        <button type="submit" className="btn btn-primary px-5 mt-4">Send</button>
                    </div>
                </form>
                <div className="text-center">
                    Or <a href="#" onClick={() => change("login")} className="text-decoration-underline">
                       login without OTP.
                    </a>
                </div>
            </div>
        </div>
    );
};

export default SendOneTimePassword;


SendOneTimePassword.propTypes = {
    change: PropTypes.func.isRequired,
};