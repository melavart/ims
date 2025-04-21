import { useContext, useState } from "react";
import { GlobalModalContext } from "../../utils/modal.jsx";
import PropTypes from "prop-types";



function DamageReportModal({ reportDamagedItem, reporting }) {
    const context = useContext(GlobalModalContext).createContext("Report.Modal", {
        itemName: null,
        itemId: null,
        itemCount: null,
        borrowItem: null
    });

    const [state, setState] = useState("Perfect")


    const handleReport = async (damageDescription, itemState, quantity, borrowItemId) => {
        await reportDamagedItem(damageDescription, parseInt(itemState), quantity, borrowItemId);
    };

    return (
        <div className="modal fade" id="reportModal" tabIndex="-1" aria-labelledby="ReportModal" aria-hidden="true"
             ref={context.modalRef}>
            <div className="modal-dialog">
                <div className="modal-content">
                    <div className="modal-header">
                        <h1 className="modal-title fs-5" id="ReportModal">Report Damage {context.data.itemName}</h1>
                        <button type="button" className="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div className="modal-body">
                    <form>
                        <div className="mb-3">
                            <label htmlFor="itemStateInput" className="form-label">Report Item State </label>
                            <select className="form-select" aria-label="Default select example" defaultValue={state}
                                    onChange={event => setState(event.target.value)}
                                    id="itemStateInput">
                                <option value={0}>Minor</option>
                                <option value={1}>Moderate</option>
                                <option value={2}>Severe</option>
                                <option value={3}>Irreparable</option>
                            </select>
                        </div>
                        <div className="mb-3">
                            <label htmlFor="damageInfoInput">Comments</label>
                            <textarea className="form-control" id="damageInfoInput" style={{height: "100px"}}
                                        placeholder="Items with Minor and Moderate damage are still in usable condition."
                                        >
                            </textarea>
                        </div>
                        </form>

                    </div>
                    <div className="modal-footer">
                        <button type="button" className="btn btn-outline-secondary" data-bs-dismiss="modal">
                            Close
                        </button>
                        <button type="button" className="btn btn-outline-primary" 
                        onClick={() => {
                            const selectedElement = document.getElementById("itemStateInput");
                            const itemState = selectedElement.value;
                            const selectedDescription = document.getElementById("damageInfoInput");
                            const damageDescription = selectedDescription.value;

                            handleReport(damageDescription, itemState, context.data.itemCount, context.data.itemId)
                            }}
                            data-bs-dismiss="modal">
                            {reporting ? <div className="spinner-border spinner-border-sm ms-2" role="status" /> : "Report"}
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default DamageReportModal;

DamageReportModal.propTypes = {
    reportDamagedItem: PropTypes.func,
    reporting: PropTypes.bool
};
