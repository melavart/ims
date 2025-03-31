import ApiRequestData from "../../utils/api";
import { useEffect } from "react";


function useGetBorrowedItems(id) {

    console.log(`id is ${id}`)


    const apiData = new ApiRequestData(`/api/borrowedItems/?userId=${id}`, `GET`, false, false);
    useEffect(() => {
        const fetchData = async () => {
            const response = await apiData.request(null, true);
            if (response.success) {
                console.log('success');
            }
        };
        if (id) {
        fetchData();
        }
    }, []);
    
    if (!apiData.hasData()) {
        console.log("no data found");
    }
    const jsonBorrows = apiData.response();

    return { jsonBorrows }

}

export default useGetBorrowedItems;