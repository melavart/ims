import { useContext } from "react";
import { GlobalContext } from "../../pages/Layout";

function useAccountInfo() {

    const context = useContext(GlobalContext);
    const user = context.session.user;
    console.log("sending the user", user)

    return { user }

}

export default useAccountInfo;