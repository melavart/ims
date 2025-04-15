import ApiRequestData from "../../utils/api";
import { useEffect } from "react";
import { setAlert } from "../../components/Alert";


function useUser() {


    const apiData = new ApiRequestData("/api/user/", "GET", false, false);
    useEffect(() => {
        const fetchData = async () => {
            const response = await apiData.request(null, null, true);
            if (response.success) {
                console.log('success');
            }
        };
        fetchData();
    }, []);
    
    if (!apiData.hasData()) {
        console.log("no data found");
    }
    const jsonUsers = apiData.response();

    return { jsonUsers }

}

export default useUser;


const changeRole = async (userId, newRole, token) => {
    try {
        const response = await fetch(`http://localhost:8080/api/user/${userId}/role`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json",
                "Authorization": `Bearer ${token}`
            },
            body: newRole,
        });

        if (!response.ok) {
            const errorMessage = await response.text();
            setAlert('Info',`Update role failed. Details: ${response.status} and ${errorMessage}`);
        }

        if (response.ok) {
            setAlert("success", "User role updated successfully!");
        }
    } catch (error) {
        setAlert("error", `An unexpected error occurred. Details: ${error}`);
    }

}; export {changeRole}

