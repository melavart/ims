import {useContext, useState} from "react";
import {GlobalContext} from "../../pages/Layout.jsx";
import {getHtmlState} from "../../utils/enums.jsx";
import {GlobalModalContext} from "../../utils/modal.jsx";
import FormInput from "../form/FormInput.jsx";
import ToolTip from "../ToolTip.jsx";
import {StateFormContext} from "../../utils/forms.jsx";
import StateForm from "../form/StateForm.jsx";

function BorrowModal() {
    const modalContextProvider = useContext(GlobalModalContext);
    const [state, setState] = useState({});
    const borrowModalContext = modalContextProvider.createContext("Borrow.Modal", {
        collection: {
            id: null,
            name: null,
            type: null
        },
        items: [],
        count: 0,
        maxCount: 0,
        opened: new Date(),
        canBorrow: true,
        disabledReason: null
    });
    const {bag} = useContext(GlobalContext);

    function createBorrowRow(item) {
        return (<tr key={item.id}>
            <th scope="row">{item.id}</th>
            <td>{getHtmlState(item.status)}</td>
            <td>1</td>
        </tr>);
    }

    function CreateSharedRow() {
        if (state !== borrowModalContext.data) {
            console.log("Force updating")
            const context = useContext(StateFormContext);
            context.setDirectValue("itemCount", borrowModalContext.data.count)
            setInterval(() => setState(borrowModalContext.data), .1);
        }

        return <tr>
            <th scope="row">{borrowModalContext.data.collection.id}</th>
            <td>{getHtmlState(-1)}</td>
            <td>
                <FormInput type="number" defaultValue={borrowModalContext.data.count} min={1}
                           max={borrowModalContext.data.maxCount} name="itemCount"/>
            </td>
        </tr>;
    }

    function apply({data}) {
        if (borrowModalContext.data.collection.type === 0) {
            bag.addItems(borrowModalContext.data.collection, borrowModalContext.data.items);
        } else {
            bag.addItems(borrowModalContext.data.collection, data.get("itemCount"));
        }
    }

    return (<StateForm action={apply}>
            <div className="modal fade" id="borrowModal" tabIndex="-1" aria-labelledby="BorrowModal" aria-hidden="true"
                 ref={borrowModalContext.modalRef}>
                <div className="modal-dialog">
                    <div className="modal-content">
                        <div className="modal-header">
                            <h1 className="modal-title fs-5"
                                id="BorrowModal">Borrow {borrowModalContext.data.itemName}</h1>
                            <button type="button" className="btn-close" data-bs-dismiss="modal"
                                    aria-label="Close"></button>
                        </div>
                        <div className="modal-body">
                            <table className="table table-hover text-start table-transparent table-body">
                                <thead>
                                <tr>
                                    <th scope="col">Item ID</th>
                                    <th scope="col">State</th>
                                    <th scope="col">Count</th>
                                </tr>
                                </thead>
                                <tbody>
                                {
                                    borrowModalContext.data.collection.type === 0 ?
                                        borrowModalContext.data.items.map(createBorrowRow) :
                                        <CreateSharedRow/>
                                }
                                </tbody>
                            </table>
                        </div>
                        <div className="modal-footer">
                            <button type="button" className="btn btn-outline-secondary" data-bs-dismiss="modal">Close
                            </button>
                            {
                                borrowModalContext.data.canBorrow ?
                                    <button type="submit" className="btn btn-outline-primary" data-bs-dismiss="modal"
                                            onSubmit={ev => ev.preventDefault()}>
                                        Add to bag
                                    </button> :
                                    <ToolTip id="BorrowModal-DisabledReason"
                                        title={borrowModalContext.data.disabledReason}>
                                        <button type="button" className="btn btn-outline-primary" disabled>
                                            Add to bag
                                        </button>
                                    </ToolTip>
                            }
                        </div>
                    </div>
                </div>
            </div>
        </StateForm>
    );
}

export default BorrowModal;