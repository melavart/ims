import {useContext} from "react";
import {GlobalModalContext} from "../../utils/modal.jsx";

function ShowModalButton({text, modalId, data = null, classes = "btn btn-outline-primary", type = "button"}) {
    const modalContextProvider = useContext(GlobalModalContext);

    return (<button className={classes} type="button"
                    onClick={() => modalContextProvider.getContext(modalId).show(data)}>
        {text}
    </button>);
}

export default ShowModalButton;