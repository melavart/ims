import { useState, useEffect } from "react";
import {Link} from 'react-router-dom';

const Account = () => {

    const [data, setData] = useState([]);
    const [canEdit, setCanEdit] = useState(false);
    const [finalPsw, setFinalPsw] = useState("");

    useEffect(() => {
        async function fetchData() {
          try {
                //to be replaced with real data
                const res = await fetch("/dummy_accountinfo.json");
                if (!res.ok) {
                    console.log(`handle http response`);
                }
                const jsonData = await res.json();
                setData(jsonData); 
            } catch (err) {
                console.error("error fetching JSON data", err);
            }
        }
        fetchData();
      }, []);


    function setPassword(newPsw) {
        //handle the real change later
        console.log(newPsw);
        setFinalPsw(newPsw);
        setCanEdit(false);
    }

    return (
    <div>

        <div className="modal fade" id="staticBackdrop" data-bs-backdrop="static" data-bs-keyboard="false" 
            tabIndex="-1" aria-labelledby="staticBackdropLabel" aria-hidden="true">
            <div className="modal-dialog modal-dialog-centered">
                <div className="modal-content">
                    <div className="modal-header">
                        <h1 className="modal-title fs-5 fw-bold" id="staticBackdropLabel">Account Details</h1>
                        <Link>
                            <i title="Edit" className={`bi bi-pencil-square mx-2`} style={{fontSize: "1.6vw"}}
                            onClick={() => setCanEdit(true)}/>                        
                        </Link>
                        <button type="button" className="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div className="modal-body">

                    <form>
                        <fieldset>
                            <legend>Personal Information</legend>

                            <div className="mb-4">
                                <label htmlFor="disabledMail" className="form-label">Email Address</label>
                                <input type="text" id="disabledMail" className="form-control" 
                                value={data.length > 0 ? data[0].email : "Loading..."} disabled />
                            </div>

                            <div className="mb-4">
                                <label htmlFor="disabledID" className="form-label">User ID</label>
                                <input type="text" id="disabledID" className="form-control" 
                                value={data.length > 0 ? data[0].id : "Loading..."} disabled />
                                </div>

                            <div className="mb-4">
                                <label htmlFor="disabledPsw" className="form-label">Password</label>
                                <input type="password" id="disabledPsw" className="form-control" 
                                onChange={(event) => setFinalPsw(event.target.value)} disabled={!canEdit}/>
                            </div>
                        </fieldset>
                    </form>

                        
                    </div>
                    <div className="modal-footer">
                    <button type="button" className="btn btn-primary px-4" data-bs-dismiss="modal"
                    onClick={() =>setPassword(finalPsw)}>Save Changes</button>
                    <button type="button" className="btn btn-secondary px-4" data-bs-dismiss="modal"
                    onClick={() => setCanEdit(false)}>Cancel</button>
                    </div>
                </div>

            </div>
        </div>
        
    </div>
);

};

export default Account;