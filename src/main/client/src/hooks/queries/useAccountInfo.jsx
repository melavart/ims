import ApiRequestData from "../../utils/api";
import { useEffect } from "react";


function useAccountInfo() {


    //to be replaced to use the id of the logged in user
    const apiData = new ApiRequestData("/api/user/2", "GET", false, false);
    useEffect(() => {
        const fetchData = async () => {
            const response = await apiData.request(null, true);
            if (response.success) {
                console.log('success');
            }
        };
        fetchData();
    }, []);
    
    if (!apiData.hasData()) {
        console.log("no data found");
    }
    const jsonAccountInfo = apiData.response();

    console.log(jsonAccountInfo)
    return { jsonAccountInfo }

}

export default useAccountInfo;