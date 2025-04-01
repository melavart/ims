import ApiRequestData from "../../utils/api";
import { useEffect } from "react";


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