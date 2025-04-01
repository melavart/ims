import ApiRequestData from "../../utils/api";
import { useState } from "react";


function setNewRoleJson(currentRoleId) {
    let roleJson = (currentRoleId == 0) ? 
    {
        id:1,
        name:"Employee",
    } 
    : 
    {
        id:0,
        name:"Guest",
    };

    return roleJson;
} 

function useChangeRole(userId, currentRoleId) {

    const [changedRole, setChangedRole] = useState(false);

        const newRole = setNewRoleJson(currentRoleId);

        const setNewRole = async () => {

        if (changedRole) {return};
    
        const apiData = new ApiRequestData(`/api/user/${userId}/role`, `PUT`, true);
        const {success, status} = await apiData.request(newRole);

        if (success) {
            alert("Signup successful!");
        } else {
            if (status === 409) {
                alert("User already exists.");
            } else {
                alert("Signup failed. Please try again.");
            }
        }
  


        
    //     const fetchData = async () => {
    //         const response = await apiData.request(newRole, true);
    //         if (response.success) {
    //             console.log('successfully changed role');
    //             setChangedRole(true);
    //         } else {
    //             console.log(`no change in role`)
    //         }
    //     };
        
    //     if (userId) {
    //         fetchData();
    //     }
    // }, [userId, currentRoleId]);
    

}
return { changedRole, setNewRole }

}

export default useChangeRole;

