import {Link} from 'react-router-dom';

const Signup = () => {
    return (
        <div className="d-flex flex-column justify-content-center align-items-center mt-4">

            <div className="card p-4 shadow-lg">
                <div className="text-center mb-3">
                    <img className="img-fluid" src="/logo_text.png" style={{ maxWidth: "300px"}} alt="logo"/>
                    <h4 className="fw-bold ">Inventory System</h4>
                    <h5 className="fw-semibold">New account</h5>
                </div>
                <form >
                    <div className="mb-3">
                        <input type="text" className="form-control" id="inputName1"
                        placeholder="Name Surname"/>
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
                    <div className="mb-3 form-check">
                        <input type="checkbox" className="form-check-input" id="check1" />
                        <label className="form-check-label" htmlFor="check1">Confirm values</label>
                    </div>
                    <div className="d-flex justify-content-center">
                        <Link type="submit" to="/" className="btn btn-primary px-5">Submit</Link>
                    </div>
                </form>
                <div className="text-center mt-3">
                        Already have an <Link href="#" to="/" className="text-decoration-underline">account</Link>?
                </div>
            </div>
        </div>
    );
};

export default Signup;


//handle layout if we still have a valid session token 
//if so directly move into the home page, otherwise the login page
