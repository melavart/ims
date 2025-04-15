import {useState, useEffect} from "react";
import {useContext} from "react";
import {GlobalContext} from "./Layout.jsx";


const Account = () => {
    const [isDataLoading, setIsDataLoading] = useState(false);

    const {session} = useContext(GlobalContext);

    const jsonAccountInfo = session.session.account;

    useEffect(() => {
        if (!jsonAccountInfo) {
            setIsDataLoading(true);
        } else {
            setIsDataLoading(false);
        }
    }, [jsonAccountInfo]);


    return (
        <div>

            <div className="modal fade" id="staticBackdrop" data-bs-backdrop="static" data-bs-keyboard="false"
                 tabIndex="-1" aria-labelledby="staticBackdropLabel" aria-hidden="true">
                <div className="modal-dialog modal-dialog-centered">
                    <div className="modal-content">
                        <div className="modal-header">
                            <h1 className="modal-title fs-5 fw-bold" id="staticBackdropLabel">Account Details</h1>
                            <button type="button" className="btn-close" data-bs-dismiss="modal"
                                    aria-label="Close"></button>
                        </div>
                        <div className="modal-body">

                            <form>
                                <fieldset>
                                    <legend>Personal Information</legend>
                                    {!isDataLoading && jsonAccountInfo ?
                                        (<>
                                                <div className="mb-4">
                                                    <label htmlFor="disabledName" className="form-label">Name
                                                        Surname</label>
                                                    <input type="text" id="disabledName"
                                                           className="form-control text-light"
                                                           value={jsonAccountInfo ? `${jsonAccountInfo.firstName} ${jsonAccountInfo.lastName}` : "Loading..."}
                                                           disabled/>
                                                </div>

                                                <div className="mb-4">
                                                    <label htmlFor="disabledMail" className="form-label">Email
                                                        Address</label>
                                                    <input type="text" id="disabledMail"
                                                           className="form-control text-light"
                                                           value={jsonAccountInfo ? jsonAccountInfo.email : "Loading..."}
                                                           disabled/>
                                                </div>

                                                <div className="mb-4">
                                                    <label htmlFor="disabledRole" className="form-label">Role</label>
                                                    <input type="text" id="disabledRole"
                                                           className="form-control text-light"
                                                           value={jsonAccountInfo ? (jsonAccountInfo.role == 0 ? "Guest" : "Employee") : "Loading..."}
                                                           disabled/>
                                                </div>

                                                <div className="mb-4">
                                                    <label htmlFor="disabledID" className="form-label">University
                                                        ID</label>
                                                    <input type="text" id="disabledID"
                                                           className="form-control text-light"
                                                           value={jsonAccountInfo ? jsonAccountInfo.universityId : "Loading..."}
                                                           disabled/>
                                                </div>
                                            </>
                                        ) :
                                        <div className="d-flex justify-content-center">
                                            <div className="spinner-border text-primary" role="status">
                                                <span className="visually-hidden">Loading...</span>
                                            </div>
                                        </div>

                                    }

                                </fieldset>
                            </form>


                        </div>
                        <div className="modal-footer">
                            <button type="button" className="btn btn-secondary px-4" data-bs-dismiss="modal">
                                Cancel
                            </button>
                        </div>
                    </div>

                </div>
            </div>

        </div>
    );

};

export default Account;