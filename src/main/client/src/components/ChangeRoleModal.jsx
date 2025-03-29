
import PropTypes from "prop-types";
import useChangeRole from "../hooks/queries/useChangeRole";
import { useState } from "react";


ChangeRoleModal.propTypes = {
    name: PropTypes.string.isRequired,
    userId: PropTypes.number.isRequired,
    currentRoleId: PropTypes.number.isRequired
};

function ChangeRoleModal({name, userId, currentRoleId}) {
    console.log(`here id is ${userId}`)

    const [roleChanged, setRoleChanged] = useState(false);
    const {changedRole, setNewRole} = useChangeRole(userId, currentRoleId);

    const currentRole = currentRoleId == 1 ? "Employee" : "Guest";
    const otherRoleOption = currentRoleId == 1 ? "Guest" : "Employee";

    const handleRoleChange = () => {
        if (!roleChanged) {
            setNewRole();
            setRoleChanged(true);
        }
        console.log('here is', changedRole)
    }

    return(
        <div>
        <div className="modal fade" id="changeRoleModal" tabIndex="-1" 
        aria-labelledby="changeRoleModalLabel" aria-hidden="true">
            <div className="modal-dialog modal-dialog-centered modal-dialog-scrollable">
                <div className="modal-content">
                <div className="modal-header">
                    <h1 className="modal-title fs-5" id="exampleModalLabel">{name}</h1>
                    <button type="button" className="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div className="modal-body px-5">
                    <div className="fw-bold">Name Surname</div> {name}           
                    <div className="fw-bold mt-3">Current Role</div> {currentRole}
                    <div className="fw-bold mt-3">
                        <button 
                            type="button" 
                            className="btn btn-outline-primary" 
                                onClick={handleRoleChange}>
                                    Change role to: {otherRoleOption}
                        </button>
                    </div>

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

export default ChangeRoleModal;
