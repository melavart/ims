const Signup = ({change}) => {
    return (
        <div className="d-flex flex-column justify-content-center align-items-center mt-4">

            <div className="card p-4 shadow-lg">
                <div className="text-center mb-3">
                    <img className="img-fluid" src="/logo_text.png" style={{maxWidth: "300px"}} alt="logo"/>
                    <h5 className="fw-bold ">Create New Account</h5>
                </div>
                <form>
                    <div className="mb-3">
                        <input type="text" className="form-control" id="inputName1"
                               placeholder="Name"/>
                    </div>
                    <div className="mb-3">
                        <input type="text" className="form-control" id="inputName1"
                               placeholder="Surname"/>
                    </div>
                    <div className="mb-3">
                        <input type="email" className="form-control" id="inputEmail1" aria-describedby="emailHelp"
                               placeholder="Email address"/>
                    </div>
                    <div className="mb-3">
                        <input type="text" className="form-control" id="uniNumber"
                               placeholder="University ID"/>
                    </div>
                    <div className="mb-3">
                        <input type="password" className="form-control" id="inputPassword1"
                               placeholder="Password"/>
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

export default Signup;


//handle layout if we still have a valid session token 
//if so directly move into the home page, otherwise the login page
