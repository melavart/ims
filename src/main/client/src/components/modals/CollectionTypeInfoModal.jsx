import {useContext} from "react";
import {GlobalModalContext} from "../../utils/modal.jsx";

function CollectionTypeInfoModal() {
    const typeInfoContext = useContext(GlobalModalContext).createContext("CollectionType.Info.Modal", null);

    return (
        <div className="modal fade" id="typeInfo" tabIndex="-1" aria-labelledby="typeInfo" aria-hidden="true"
             ref={typeInfoContext.modalRef}>
            <div className="modal-dialog">
                <div className="modal-content">
                    <div className="modal-header">
                        <h1 className="modal-title fs-5"
                            id="typeInfo">Collection type info</h1>
                        <button type="button" className="btn-close" data-bs-dismiss="modal"
                                aria-label="Close"></button>
                    </div>
                    <div className="modal-body">
                        <p>
                            In a &apos;unique collection&apos; each item will get their own item ID and their own condition
                            tracked.
                            <br/>
                            <br/>
                            In a &apos;bulk collection&apos; all items will be pooled and shown as a single counter.
                            <br/>
                            <br/>
                            In a &apos;infinite collection&apos; there is no item count tracked at all. The assumption is made
                            there is always stock.
                        </p>
                    </div>
                    <div className="modal-footer">
                        <button type="button" className="btn btn-outline-secondary" data-bs-dismiss="modal">
                            Dismiss
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default CollectionTypeInfoModal;