import ApiRequestData from '../../utils/api';
import {setAlert} from "../../utils/alert.jsx";
import PropTypes from "prop-types";


const Signup = ({change}) => {

    const newApiRequest = new ApiRequestData("/api/user/signup".trim(), "POST", true);
    const handleSubmit = async (event) => {

        event.preventDefault();


        const formData = new FormData(event.target);
        const formValues = Object.fromEntries(formData.entries());

        console.log(formValues);

        if (!formValues.email.endsWith("@student.utwente.nl") && !formValues.email.endsWith("@utwente.nl")) {
            setAlert("warning", "Please use an UT issued email address");
            return;
        }

        if (!new RegExp("[smSM][0-9]+").test(formValues.universityId)) {
            setAlert("warning", "Invalid university ID, should be 's' or 'm' followed by a number.");
            return;
        }

        if (formValues.password.length < 8) {
            setAlert("warning", "Invalid password, a password should be at least 8 characters long.");
            return;
        }

        const {success, status, shownError} = await newApiRequest.request(formValues);

        if (success) {
            setAlert("info", "Signup successful!");
            setTimeout(() => change("login"), 2500);
        } else if (!shownError) {
            if (status === 409) {
                setAlert("info", "User already exists.");
            } else {
                setAlert("info", "Signup failed. Please try again.");
            }
        }
    }


    return (
        <div className="d-flex flex-column justify-content-center align-items-center mt-4 px-3 py-2">

            <div className="card p-4 shadow-lg">
                <div className="text-center mb-3">
                    <img className="img-fluid" src="/logo_text.png" style={{width: "300px"}} alt="logo"/>
                    <h5 className="fw-bold ">Create New Account</h5>
                </div>
                <form onSubmit={handleSubmit}>
                    <div className="mb-3">
                        <input type="text" className="form-control" name="firstName"
                               placeholder="Name" required/>
                    </div>
                    <div className="mb-3">
                        <input type="text" className="form-control" name="lastName"
                               placeholder="Surname" required/>
                    </div>
                    <div className="mb-3">
                        <input type="email" className="form-control" name="email" aria-describedby="emailHelp"
                               placeholder="Email address" required/>
                    </div>
                    <div className="mb-3">
                        <input type="text" className="form-control" name="universityId"
                               placeholder="University ID" required/>
                    </div>
                    <div className="mb-3">
                        <input type="password" className="form-control" name="password"
                               placeholder="Password" required/>
                    </div>
                    <div className="d-flex justify-content-center">
                        <button type="submit" className="btn btn-primary px-5">Submit</button>
                    </div>
                </form>
                <div className="text-center mt-3">
                    Already have an <a href="#" onClick={() => change("login")} className="text-decoration-underline">
                    account
                </a>?
                </div>
            </div>
        </div>
    );
};

Signup.propTypes = {
    change: PropTypes.func.isRequired
}

export default Signup;
