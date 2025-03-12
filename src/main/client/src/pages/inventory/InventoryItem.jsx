import {Link, useParams} from "react-router-dom";
import NoPage from "../NoPage.jsx";
import {inventory} from "../../data/dummy_inventory.jsx";
import utils from "../../utils/inventory.jsx";
import ModalHelper from "../../utils/modal.jsx";
import BorrowModal from "../../components/BorrowModal.jsx";
import ReturnModal from "../../components/ReturnModal.jsx";
import {Fragment, useContext} from "react";
import IndividualTable from "../../components/inventory/IndividualItemTable.jsx";
import GroupedTable from "../../components/inventory/GroupedItemTable.jsx";
import {GlobalContext} from "../Layout.jsx";


function createItemTable(references, items) {
    if (items.stock_type === "Individual") {
        return <IndividualTable borrowModal={references.borrowModal} returnModal={references.returnModal}
                                items={items}/>;
    }

    if (items.stock_type === "Grouped") {
        return <GroupedTable borrowModal={references.borrowModal} returnModal={references.returnModal}
                             items={items}/>;
    }

    return <></>;
}

function maxBorrowCount(bag, itemGroup) {
    let stock = utils.countStock(itemGroup.stock_type, itemGroup.stock);

    if (typeof (stock) !== "number") {
        return 100; // Default value, limiting the infinite and unknown counts to 100
    }

    for (const item of itemGroup.stock) {
        stock -= bag.getCount(item.id);
    }

    if (stock < 0) {
        return 0;
    }

    return stock;
}

function InventoryItem() {
    const params = useParams();
    const {bag} = useContext(GlobalContext);

    if (params.id == null) {
        return <NoPage/>
    }

    const id = parseInt(params.id);
    if (isNaN(id)) {
        return <NoPage/>
    }

    const itemGroup = inventory.find(x => x.id === id);
    if (itemGroup == null) {
        return <NoPage/>
    }

    let borrowModal = new ModalHelper({items: []});
    let returnModal = new ModalHelper();
    let references = {
        borrowModal: borrowModal,
        returnModal: returnModal
    }

    function borrowMultiple(data) {
        let count = Number(data.get("count"));

        // Type coercion is needed here to always ignore 0 values
        if (count > maxBorrowCount(bag, itemGroup) || count == 0 || count == null) {
            console.log("Cannot borrow more than is available!");
            return;
        }

        let items = [];
        for (const item of itemGroup.stock) {
            if (itemGroup.stock_type === "Individual") {
                if (bag.getCount(item.id) === 0 && item.state !== "Broken") {
                    items.push({details: item, count: 1});
                    count--;
                }
            } else if (itemGroup.stock_type === "Grouped") {
                let remaining = Math.min(item.available - bag.getCount(item.id), count);
                if (remaining !== 0) {
                    items.push({details: item, count: remaining})
                    count -= remaining;
                }
            } else {
                items.push({details: item, count: count})
                count = 0;
            }

            if (count <= 0) {
                break;
            }
        }

        BorrowModal.showBorrowModal(references.borrowModal, itemGroup.name, items)
    }

    return (
        <div className="d-flex flex-column text-center contents">
            <BorrowModal.BorrowModal modal={borrowModal}/>
            <ReturnModal.ReturnModal modal={returnModal}/>
            <div className="d-flex flex-row">
                <Link className="btn btn-outline-primary align-self-center" to="/inventory">
                    <i className="bi bi-arrow-left-circle me-2"></i>
                    Return
                </Link>
                <h1 className="fw-bold mx-auto">{itemGroup.name}</h1>
            </div>
            <div className="d-flex flex-row text-start justify-content-between">
                <p>
                    {itemGroup.variables.map(variable => {
                        return (<Fragment key={variable.name}>
                            {variable.name}: {variable.value}
                            <br/>
                        </Fragment>);
                    })}
                </p>
                <div>
                    <form action={borrowMultiple}>
                        <input type="number" min="0" max={maxBorrowCount(bag, itemGroup)}
                               defaultValue="0" name="count"
                               className="form-control" placeholder="Recipient's username"
                               aria-label="Recipient's username with two button addons"/>
                        <button type="submit" className="btn btn-outline-primary w-100 mt-2">
                            Add to bag
                        </button>
                    </form>
                </div>
            </div>
            {createItemTable(references, itemGroup)}
        </div>
    );
}

export default InventoryItem;