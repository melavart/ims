import ApiRequestData from "../../utils/api";
import { useEffect, useState } from "react";


function setNewRoleJson(currentRoleId) {
    let roleJson = (currentRoleId == 1) ? 
    {
        "id":2,
        "name":"Employee",
        "permissions":1
    } 
    : 
    {
        "id":1,
        "name":"Guest",
        "permissions":0
    };

    return roleJson;
} 

function useChangeRole(userId, currentRoleId) {

    const [changedRole, setChangedRole] = useState(false);
    const newRole = setNewRoleJson(currentRoleId);
    console.log(newRole);

    // const apiData = new ApiRequestData(`/api/user/${userId}`, `PUT`, false, false);

    // useEffect(() => {
    //     const fetchData = async () => {
    //         const response = await apiData.request(newRole, true);
    //         if (response.success) {
    //             console.log('successfully changed role');
    //             setChangedRole(true);
    //         }
    //     };
    //     fetchData();
    // }, []);
    

    return { changedRole }

}

export default useChangeRole;

