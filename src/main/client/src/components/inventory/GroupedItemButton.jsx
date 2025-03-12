import BorrowModal from "../BorrowModal.jsx";
import {useContext} from "react";
import {GlobalContext} from "../../pages/Layout.jsx";

function GroupedButton({borrowModal, returnModal, item, itemName}) {
    const {bag} = useContext(GlobalContext);

    if (item.available === 0) {
        return <button className="btn btn-outline-primary" type="button" disabled>Add to bag</button>;
    }

    if (item.available <= bag.getCount(item.id)) {
        return <button className="btn btn-outline-primary" type="button" disabled>Already added to bag</button>;
    }

    return (<button className="btn btn-outline-primary" type="button"
                    onClick={() => BorrowModal.showBorrowModal(borrowModal, itemName, [{
                        details: item,
                        count: 1
                    }])}>
        Add to bag
    </button>);
}

export default GroupedButton;