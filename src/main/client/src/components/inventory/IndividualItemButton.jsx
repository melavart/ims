import BorrowModal from "../BorrowModal.jsx";
import ReturnModal from "../ReturnModal.jsx";
import {useContext} from "react";
import {GlobalContext} from "../../pages/Layout.jsx";

function IndividualButton({borrowModal, returnModal, item, itemName}) {
    const {bag} = useContext(GlobalContext);

    if (bag.getCount(item.id) !== 0) {
        return <button className="btn btn-outline-primary" type="button" disabled>Already added to bag</button>;
    }

    if (item.borrowed === "Available") {
        return (<button className="btn btn-outline-primary" type="button"
                        onClick={() => BorrowModal.showBorrowModal(borrowModal, itemName, [{
                            details: item,
                            count: 1
                        }])}>
            Add to bag
        </button>);
    }

    if (item.borrowed === "Borrowed") {
        return <button className="btn btn-outline-primary" type="button" disabled>Add to bag</button>;
    }

    if (item.borrowed === "SelfBorrowed") {
        return <button className="btn btn-outline-primary" type="button"
                       onClick={() => ReturnModal.showReturnModal(returnModal, itemName, item.id, 1)}>
            Return
        </button>;
    }

    return (<></>);
}

export default IndividualButton;