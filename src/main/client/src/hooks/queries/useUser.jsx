import ApiRequestData from "../../utils/api";
import {useEffect, useContext, useState} from "react";
import {setAlert} from "../../utils/alert.jsx";
import { GlobalContext } from "../../pages/Layout.jsx";
import getApiUrl from "../../utils/dev.jsx";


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

    return {jsonUsers}
}

export default useUser;


const changeRole = async (userId, newRole, token) => {
    try {
        const response = await fetch(getApiUrl(`/api/user/${userId}/role`), {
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

};
export {changeRole}

const useRemoveUser = () => {
    const {session} = useContext(GlobalContext);
    const [removing, setRemoving] = useState(false);

    const removeUser = async (userId) => {
        try {
        const response = await fetch(getApiUrl(`/api/user/${userId}`), {
            method: "DELETE",
            headers: {
                "Content-Type": "application/json",
                "Authorization": `Bearer ${session.session.token}`
            }
        });

        if (!response.ok) {
            const errorMessage = await response.text();
            setAlert('Info',`Unable to remove user. Details: ${response.status} and ${errorMessage}`);
        }

        if (response.ok) {
            setAlert("success", "User removed successfully! Please refresh the page");
        }
    } catch (error) {
        setAlert("error", `An unexpected error occurred. Details: ${error}`);
    }finally {
        setRemoving(false);
    }}
    return {removeUser, removing}

};
export {useRemoveUser}

