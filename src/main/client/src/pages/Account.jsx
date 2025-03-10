import { useState, useEffect } from "react";
import {Link} from 'react-router-dom';

const Account = () => {

    const [data, setData] = useState([]);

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


    return (
    <div>

        <div className="modal fade" id="staticBackdrop" data-bs-backdrop="static" data-bs-keyboard="false" 
            tabIndex="-1" aria-labelledby="staticBackdropLabel" aria-hidden="true">
            <div className="modal-dialog modal-dialog-centered">
                <div className="modal-content">
                    <div className="modal-header">
                        <h1 className="modal-title fs-5 fw-bold" id="staticBackdropLabel">Account Details</h1>
                        <button type="button" className="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div className="modal-body">

                    <form>
                        <fieldset disabled>
                            <legend>Disabled fieldset example</legend>

                            <div className="mb-4">
                                <label htmlFor="disabledMail" className="form-label">Email Address</label>
                                    <Link>
                                        <i className={`bi bi-pencil-square mx-2`} style={{fontSize: "1.5vw"}}/>                        
                                    </Link>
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
                                    <Link>
                                        <i className={`bi bi-pencil-square mx-2`} style={{fontSize: "1.5vw"}}/>                        
                                    </Link>
                                <input type="password" id="disabledPsw" className="form-control" 
                                value={data.length > 0 ? data[0].password : "Loading..."} disabled />
                            </div>
                        </fieldset>
                    </form>

                        
                    </div>
                    <div className="modal-footer">
                        <button type="button" className="btn btn-secondary px-4" data-bs-dismiss="modal">Close</button>
                    </div>
                </div>

            </div>
        </div>
        
    </div>
);

};

export default Account;