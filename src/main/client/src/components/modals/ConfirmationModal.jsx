import {GlobalModalContext, ModalContextProvider} from "../../utils/modal.jsx";
import ShowModalButton from "./ShowModal.jsx";
import {useContext} from "react";
import ApiButton from "../ApiButton.jsx";
import PropTypes from "prop-types";
import ApiRequestData from "../../utils/api.jsx";

function Modal({children, confirm, apiHelper, requestData, pathExtension, onCompleted}) {
    const context = useContext(GlobalModalContext).createContext("Confirmation.Modal");

    return (<div className="modal fade" id="borrowModal" tabIndex="-1" aria-labelledby="BorrowModal" aria-hidden="true"
                 ref={context.modalRef}>
        <div className="modal-dialog">
            <div className="modal-content">
                <div className="modal-header">
                    <h1 className="modal-title fs-5" id="BorrowModal">Confirm action</h1>
                    <button type="button" className="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div className="modal-body">
                    {children}
                </div>
                <div className="modal-footer">
                    <button type="button" className="btn btn-outline-secondary" data-bs-dismiss="modal">
                        Cancel
                    </button>
                    {apiHelper == null ?
                        (<button type="button" className="btn btn-outline-primary" data-bs-dismiss="modal"
                                 onClick={() => {
                                     confirm();
                                     onCompleted(true);
                                 }}>
                            Confirm
                        </button>) :
                        (<ApiButton apiRequest={apiHelper} requestData={requestData}
                                    pathExtension={pathExtension} onCompleted={response => {
                            context.hide();
                            onCompleted(response.success);
                        }}>
                            Confirm
                        </ApiButton>)
                    }
                </div>
            </div>
        </div>
    </div>);
}

Modal.propTypes = {
    children: PropTypes.element.isRequired,
    confirm: PropTypes.func.isRequired,
    apiHelper: PropTypes.instanceOf(ApiRequestData),
    requestData: PropTypes.any,
    pathExtension: PropTypes.string,
    onCompleted: PropTypes.func.isRequired
}

function ConfirmationModal({
                               buttonText,
                               confirm = () => {
                               },
                               buttonClasses = "btn btn-outline-primary",
                               linkButton = false,
                               apiHelper,
                               requestData,
                               pathExtension,
                               onCompleted = () => {
                               },
                               opened,
                               children
                           }) {
    return (<GlobalModalContext.Provider value={new ModalContextProvider()}>
        <Modal confirm={confirm} apiHelper={apiHelper} requestData={requestData}
               pathExtension={pathExtension} onCompleted={onCompleted}>
            {children}
        </Modal>
        <ShowModalButton modalId="Confirmation.Modal" classes={buttonClasses} onClick={opened} useLink={linkButton}>
            {buttonText}
        </ShowModalButton>
    </GlobalModalContext.Provider>);
}

ConfirmationModal.propTypes = {
    buttonText: PropTypes.element.isRequired,
    confirm: PropTypes.func,
    buttonClasses: PropTypes.string,
    linkButton: PropTypes.bool,
    apiHelper: PropTypes.instanceOf(ApiRequestData),
    requestData: PropTypes.any,
    pathExtension: PropTypes.string,
    onCompleted: PropTypes.func,
    opened: PropTypes.func,
    children: PropTypes.element.isRequired
}

export default ConfirmationModal;