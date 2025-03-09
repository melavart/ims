import { Link } from "react-router-dom";

const ResetPassword = () => {
    return (
        <div className="d-flex flex-column justify-content-center align-items-center mt-4">

            <div className="card p-4 shadow-lg mt-3">
                <div className="text-center mb-3">
                    <img className="img-fluid" src="/logo_text.png" style={{ maxWidth: "300px"}} alt="logo"/>
                    <h4 className="fw-bold ">Inventory System</h4>
                    <h5 className="fw-semibold">Forgot password</h5>
                </div>
                <form >
                    <div className="mb-2">
                        <input type="email" className="form-control" id="inputEmail1" aria-describedby="emailHelp" 
                        placeholder="Email address"/>
                        <div id="emailHelp" className="form-text">Please enter your email to reset your password.</div>
                    </div>
                    <div className="d-flex justify-content-center">
                        <Link type="submit" to="/" className="btn btn-primary px-5">Send</Link>
                    </div>
                </form>
                <div className="text-center mt-3">
                     Or <Link href="#" to="/" className="text-decoration-underline">Login</Link>
                </div>
            </div>
        </div>
    );
};

export default ResetPassword;
