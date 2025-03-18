
import PropTypes from "prop-types";

UserModal.propTypes = {
    name: PropTypes.string.isRequired,
    userID: PropTypes.string.isRequired,
    mail: PropTypes.string.isRequired
};

function UserModal({name="", userID="", mail=""}) {


    //fetch the borrower data 


    return(
        <div>
        <div className="modal fade" id="userModal" tabIndex="-1" aria-labelledby="exampleModalLabel" aria-hidden="true">
            <div className="modal-dialog modal-xl modal-dialog-centered modal-dialog-scrollable">
                <div className="modal-content">
                <div className="modal-header">
                    <h1 className="modal-title fs-5" id="exampleModalLabel">{name}</h1>
                    <button type="button" className="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div className="modal-body px-5">
                    <div className="fw-bold">University ID</div> {userID}
                    <div className="fw-bold mt-3">User Mail</div> {mail}
                    <div className="fw-bold mt-3">Borrowed Items</div>                
                    <table className="table table-hover table-transparent mx-auto"
                       style={{width: "90%"}}>
                        <thead>
                            <tr>
                                <th scope="col">Item ID</th>
                                <th scope="col">Name</th>
                                <th scope="col">Borrowed</th>
                                <th scope="col">Until</th>
                                <th></th>
                            </tr>
                        </thead>
                        <tbody className="small">
                            <tr>
                                <td>0623254147</td>
                                <td>HC-SR04 ULTRASONIC SONAR DISTANCE SENSOR</td>
                                <td>4</td>
                                <td>28/02/2025 (2 days)</td>     
                            </tr>
                            <tr>
                                <td>0623254147</td>
                                <td>HC-SR04 ULTRASONIC SONAR DISTANCE SENSOR</td>
                                <td>4</td>
                                <td>28/02/2025 (2 days)</td>
                            </tr>
                            <tr>
                                <td>0623254147</td>
                                <td>HC-SR04 ULTRASONIC SONAR DISTANCE SENSOR</td>
                                <td>4</td>
                                <td>28/02/2025 (2 days)</td>
                            </tr>                            
                            <tr>
                                <td>0623254147</td>
                                <td>HC-SR04 ULTRASONIC SONAR DISTANCE SENSOR</td>
                                <td>4</td>
                                <td>28/02/2025 (2 days)</td>
                            </tr>                            
                            <tr>
                                <td>0623254147</td>
                                <td>HC-SR04 ULTRASONIC SONAR DISTANCE SENSOR</td>
                                <td>4</td>
                                <td>28/02/2025 (2 days)</td>
                            </tr>                            
                            <tr>
                                <td>0623254147</td>
                                <td>HC-SR04 ULTRASONIC SONAR DISTANCE SENSOR</td>
                                <td>4</td>
                                <td>28/02/2025 (2 days)</td>
                            </tr>                            
                            <tr>
                                <td>0623254147</td>
                                <td>HC-SR04 ULTRASONIC SONAR DISTANCE SENSOR</td>
                                <td>4</td>
                                <td>28/02/2025 (2 days)</td>
                            </tr>                            
                            <tr>
                                <td>0623254147</td>
                                <td>HC-SR04 ULTRASONIC SONAR DISTANCE SENSOR</td>
                                <td>4</td>
                                <td>28/02/2025 (2 days)</td>
                            </tr>                            
                            <tr>
                                <td>0623254147</td>
                                <td>HC-SR04 ULTRASONIC SONAR DISTANCE SENSOR</td>
                                <td>4</td>
                                <td>28/02/2025 (2 days)</td>
                            </tr>                            
                            <tr>
                                <td>0623254147</td>
                                <td>HC-SR04 ULTRASONIC SONAR DISTANCE SENSOR</td>
                                <td>4</td>
                                <td>28/02/2025 (2 days)</td>
                            </tr>                            
                            <tr>
                                <td>0623254147</td>
                                <td>HC-SR04 ULTRASONIC SONAR DISTANCE SENSOR</td>
                                <td>4</td>
                                <td>28/02/2025 (2 days)</td>
                            </tr>
                        </tbody>
                </table>

                </div>
                <div className="modal-footer">
                    <button type="button" className="btn btn-secondary px-3" data-bs-dismiss="modal">Close</button>
                </div>
                </div>
            </div>
        </div>
        </div>
    );

};

export default UserModal;
