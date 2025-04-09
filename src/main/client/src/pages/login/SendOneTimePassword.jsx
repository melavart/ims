import PropTypes from "prop-types";
import ApiRequestData from '../../utils/api';


const SendOneTimePassword = ({change}) => {

    const newApiRequest = new ApiRequestData("/api/user/onetimepassword", "POST", true);

        const handleSubmit = async (event) => {

        event.preventDefault();


        const formData = new FormData(event.target);
        const formValues = Object.fromEntries(formData.entries());

        console.log(formValues);

        const {success, status, shownError} = await newApiRequest.request(formValues);

        if (success) {
            alert("Signup successful!");
        } else if (!shownError) {
            if (status === 409) {
                alert("User already exists.");
            } else {
                alert("Signup failed. Please try again.");
            }
        }
    }


    return (
        <div className="d-flex flex-column justify-content-center align-items-center mt-4">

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
                    <a href="#" onClick={() => change("onetimelogin")} className="text-decoration-underline">
                       One time login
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