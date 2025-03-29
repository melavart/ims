import {Link} from 'react-router-dom';
import ApiRequestData from '../../utils/api';


const Signup = () => {
    
    // const token = localStorage.getItem("jwt");
    const newApiRequest = new ApiRequestData("/api/user/signup".trim(), "POST", true);
    // const newApiRequest = new ApiRequestData("/api/user/signup".trim(), "POST", true, {
    //     Authorization: `Bearer ${token}`
    // });

    const handleSubmit = async (event) => {

        event.preventDefault();


        const formData = new FormData(event.target);
        const formValues = Object.fromEntries(formData.entries());
    
        console.log(formValues);

        const {success, status} = await newApiRequest.request(formValues);

        if (success) {
            alert("Signup successful!");
        } else {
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
                    <img className="img-fluid" src="/logo_text.png" style={{ maxWidth: "300px"}} alt="logo"/>
                    <h5 className="fw-bold ">Create New Account</h5>
                </div>
                <form onSubmit={handleSubmit}>
                {/* <form> */}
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
                        Already have an <Link href="#" to="/" className="text-decoration-underline">account</Link>?
                </div>
            </div>
        </div>
    );
};

export default Signup;


//handle layout if we still have a valid session token 
//if so directly move into the home page, otherwise the login page
