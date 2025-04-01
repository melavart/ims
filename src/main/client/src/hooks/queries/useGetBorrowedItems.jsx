import { useState } from "react";
import { setAlert } from "../../components/Alert";


const useGetBorrowedItems = () => {
    const [jsonBorrows, setJsonBorrows] = useState([]);
    const [loadingBorrows, setLoadingBorrows] = useState(false);

    const fetchBorrowedItems = async (id) => {
        if (id)
        {   
            setLoadingBorrows(true);
            try {
                const response = await fetch(`http://localhost:8080/api/borrowedItems/?userId=${id}`, {
                    method: "GET",
                    headers: {
                        "Content-Type": "application/json",
                    }
                });

                if (!response.ok) {
                    const errorMessage = await response.text();
                    setAlert(`Failed to fetch borrow information. Details: ${response.status} and ${errorMessage}`);
                    setLoadingBorrows(false);
                    return;
                }
            const data = await response.json();
            setJsonBorrows(data);
            } catch (error) {
                setAlert("error", `An unexpected error occurred. Details: ${error}`);
            } finally {
                setLoadingBorrows(false);
            }
        }
    }

    
    return {jsonBorrows, fetchBorrowedItems, loadingBorrows}
}

export default useGetBorrowedItems;