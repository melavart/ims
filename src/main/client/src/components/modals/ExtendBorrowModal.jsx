import { useContext, useState } from "react";
import { GlobalModalContext } from "../../utils/modal.jsx";
import PropTypes from "prop-types";


function ExtendBorrowModal({ extendBorrowDuration, extending, onUpdate }) {
    const context = useContext(GlobalModalContext).createContext("Extend.Modal", {
        itemName: null,
        itemId: null
    });

    const [extensionDays, setExtensionDays] = useState(1)


    const dayOptions = Array.from({ length: 30 }, (_, i) => i + 1);

    const handleExtend = async () => {
        await extendBorrowDuration(parseInt(extensionDays), context.data.itemId);
        if (onUpdate) {
            onUpdate(); 
          }
    };

    return (
        <div className="modal fade" id="extendModal" tabIndex="-1" aria-labelledby="ExtendModal" aria-hidden="true"
             ref={context.modalRef}>
            <div className="modal-dialog">
                <div className="modal-content">
                    <div className="modal-header">
                        <h1 className="modal-title fs-5" id="ExtendModal">Extend Borrow Duration for {context.data.itemName}</h1>
                        <button type="button" className="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div className="modal-body">
                    <form>
                        <div className="mb-3">
                            <label htmlFor="itemStateInput" className="form-label">Select Number of Extension Days (1-30)</label>
                            <select className="form-select" value={extensionDays}
                                    onChange={event => setExtensionDays(event.target.value)}
                                    id="extension">
                                {dayOptions.map((day) => (
                                    <option key={day} value={day}>{day} days</option>
                                ))}
                            </select>
                        </div>
                        </form>

                    </div>
                    <div className="modal-footer">
                        <button type="button" className="btn btn-outline-secondary" data-bs-dismiss="modal">
                            Close
                        </button>
                        <button type="button" className="btn btn-outline-primary" 
                        onClick={handleExtend}
                            data-bs-dismiss="modal">
                            {extending ? <div className="spinner-border spinner-border-sm ms-2" role="status" /> : "Extend"}
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default ExtendBorrowModal;


ExtendBorrowModal.propTypes = {
    extendBorrowDuration: PropTypes.func,
    extending: PropTypes.bool,
    onUpdate: PropTypes.func
};