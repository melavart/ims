import {useContext, useState} from "react";
import {setAlert} from "../../components/Alert";
import {GlobalContext} from "../../pages/Layout.jsx";



const useGetBorrowedItems = () => {
    const {session} = useContext(GlobalContext);
    const [jsonBorrows, setJsonBorrows] = useState([]);
    const [loadingBorrows, setLoadingBorrows] = useState(false);

    const fetchBorrowedItems = async (id) => {

        if (id) {
            setLoadingBorrows(true);
            try {
                const response = await fetch(`http://localhost:8080/api/borrowItems/findByUser`, {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        "Authorization": "Bearer " + session.session.token
                    },
                    body: JSON.stringify(id),
                });

                if (!response.ok) {
                    const errorMessage = await response.text();
                    setAlert(`warning`, `Failed to fetch borrow information. Details: ${response.status} and ${errorMessage}`);
                    setLoadingBorrows(false);
                    return;
                }
                const data = await response.json();
                setJsonBorrows(data);
            } catch (error) {
                setAlert("warning", `An unexpected error occurred. Details: ${error}`);
            } finally {
                setLoadingBorrows(false);
            }
        }
    }


    return {jsonBorrows, fetchBorrowedItems, loadingBorrows}
}

export default useGetBorrowedItems;


const useGetOwnBorrowedItems = () => {
    const {session} = useContext(GlobalContext);
    const [jsonBorrows, setJsonBorrows] = useState([]);
    const [loadingBorrows, setLoadingBorrows] = useState(false);

    const fetchBorrowedItems = async () => {

            setLoadingBorrows(true);
            try {
                const response = await fetch(`http://localhost:8080/api/borrowItems/`, {
                    method: "GET",
                    headers: {
                        "Content-Type": "application/json",
                        "Authorization": "Bearer " + session.session.token
                    }
                });

                if (!response.ok) {
                    const errorMessage = await response.text();
                    setAlert(`warning`, `Failed to fetch borrow information. Details: ${response.status}`);
                    setLoadingBorrows(false);
                    return;
                }
                const data = await response.json();
                setJsonBorrows(data);
            } catch (error) {
                setAlert("warning", `An unexpected error occurred. Details: ${error}`);
            } finally {
                setLoadingBorrows(false);
            }
        
    }


    return {jsonBorrows, fetchBorrowedItems, loadingBorrows}
}

export {useGetOwnBorrowedItems};


const useGetUsersWithBorrowedItems = () => {
    const [jsonBorrowedUsers, setJsonBorrowedUsers] = useState([]);
    const [loadingBorrowedUsers, setLoadingBorrowedUsers] = useState(false);
    const {session} = useContext(GlobalContext);

    const fetchBorrowedUsers = async () => {
  
            setLoadingBorrowedUsers(true);
            try {
                const response = await fetch(`http://localhost:8080/api/user/userWithBorrowedItems`, {
                    method: "GET",
                    headers: {
                        "Content-Type": "application/json",
                        "Authorization": "Bearer " + session.session.token
                    }
                });

                if (!response.ok) {
                    const errorMessage = await response.text();
                    setAlert(`Failed to fetch borrowed users. Details: ${response.status} and ${errorMessage}`);
                    setLoadingBorrowedUsers(false);
                    return;
                }
            const data = await response.json();
            setJsonBorrowedUsers(data);
            } catch (error) {
                setAlert("error", `An unexpected error occurred. Details: ${error}`);
            } finally {
                setLoadingBorrowedUsers(false);
            }
        }
    

    
    return {jsonBorrowedUsers, fetchBorrowedUsers, loadingBorrowedUsers}
}

export { useGetUsersWithBorrowedItems };




