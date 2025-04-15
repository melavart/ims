import ApiRequestData from "../../utils/api";
import { setAlert } from "../../components/Alert.jsx";
import { useSearchParams } from "react-router-dom";
import { useEffect } from "react";
//maybe send only the token via email and make it copiable, and the paste it to your input. get the input and guide the user to the page of resetting?
const SetNewPassword = ({change}) => {

    const [searchParams] = useSearchParams();
    const token = searchParams.get("token");
    const email = searchParams.get("email");

    console.log(`the token is ${token}, the email is ${email}`)
    useEffect(() => {
        if (token) {
            console.log('token is ', token)
        }
    }, [token]);

    const loginRequest = new ApiRequestData(`/api/user/resetPassword?token=${token}`, "PUT", true);

    function handleSubmit(event) {
        event.preventDefault();

        const loginData = new FormData(event.target);
        const loginValues = Object.fromEntries(loginData.entries());


        loginRequest.request(loginValues, null, true).then(response => {
            if (response.success) {
                setAlert("Info", "Password change successful")
            } else {
                setAlert("warning", "Something went wrong when changing the password.")
            }
        }
        );

    }

    return (
        <div className="d-flex flex-column justify-content-center align-items-center mt-4 px-3 py-2">

            <div className="card p-4 shadow-lg">
                <div className="text-center mb-3">
                    <img className="img-fluid" src="/logo_text.png" style={{maxWidth: "300px"}} alt="logo"/>
                    <h4 className="fw-bold ">Inventory System</h4>
                    <h5 className="fw-semibold">Please enter a new password.</h5>
                </div>
                <form onSubmit={handleSubmit}>
                    <div className="mb-2">
                        <input type="email" className="form-control" id="email" name="email"
                               aria-describedby="emailHelp" defaultValue={email} required/>
                    </div>
                    <div className="mb-3">
                        <input type="password" className="form-control" id="password" name="password"
                               placeholder="New Password" required/>
                    </div>
                    <div className="d-flex justify-content-center">
                        <button type="submit" className="btn btn-primary px-5">
                            Set new password
                        </button>
                    </div>
                </form>
                <div className="text-center mt-3">
                   <a href="#" onClick={() => change("login")}
                                   className="text-decoration-underline">Login</a>.
                    <br/>
                    Or, create a <a href="#" onClick={() => change("signup")} className="text-decoration-underline">
                    new account
                </a>
                </div>
            </div>
        </div>
    );
};

export default SetNewPassword;

SetNewPassword.propTypes = {
    change: SetNewPassword.func,
};