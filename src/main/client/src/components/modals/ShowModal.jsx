import {useContext} from "react";
import {GlobalModalContext} from "../../utils/modal.jsx";
import PropTypes from "prop-types";

function ShowModalButton({
                             children,
                             modalId,
                             data = null,
                             classes = "btn btn-outline-primary",
                             onClick = null,
                             useLink = false
                         }) {
    const modalContextProvider = useContext(GlobalModalContext);

    if (useLink) {
        return (<a className={classes} type="button"
                        onClick={() => {
                            modalContextProvider.getContext(modalId).show(data);
                            if (onClick != null) {
                                onClick();
                            }
                        }}>
            {children}
        </a>);
    }

    return (<button className={classes} type="button"
                    onClick={() => {
                        modalContextProvider.getContext(modalId).show(data);
                        if (onClick != null) {
                            onClick();
                        }
                    }}>
        {children}
    </button>);
}

ShowModalButton.propTypes = {
    children: PropTypes.element.isRequired,
    modalId: PropTypes.string.isRequired,
    data: PropTypes.any,
    classes: PropTypes.string,
    onClick: PropTypes.func,
    useLink: PropTypes.bool
}

export default ShowModalButton;