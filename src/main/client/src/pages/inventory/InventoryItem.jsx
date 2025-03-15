import {Link, useParams} from "react-router-dom";
import NoPage from "../NoPage.jsx";
import BorrowModal from "../../components/modals/BorrowModal.jsx";
import ReturnModal from "../../components/modals/ReturnModal.jsx";
import IndividualTable from "../../components/inventory/IndividualItemTable.jsx";
import GroupedTable from "../../components/inventory/GroupedItemTable.jsx";
import countStock from "../../utils/inventory.jsx";
import {inventory} from "../../data/dummy_inventory.jsx";
import {GlobalModalContext, ModalContextProvider} from "../../utils/modal.jsx";
import {GlobalContext} from "../Layout.jsx";
import {Fragment, useContext} from "react";

function createItemTable(items) {
    if (items.stock_type === "Individual") {
        return <IndividualTable items={items}/>;
    }

    if (items.stock_type === "Grouped") {
        return <GroupedTable items={items}/>;
    }

    return <></>;
}

function maxBorrowCount(bag, itemGroup) {
    let stock = countStock(itemGroup.stock_type, itemGroup.stock);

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

function CreateForm({itemGroup}) {
    const {bag} = useContext(GlobalContext);
    const modalContextProvider = useContext(GlobalModalContext);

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
                    items.push({itemId: item.id, itemState: item.state, itemCount: 1});
                    count--;
                }
            } else if (itemGroup.stock_type === "Grouped") {
                let remaining = Math.min(item.available - bag.getCount(item.id), count);
                if (remaining !== 0) {
                    items.push({itemId: item.id, itemState: item.state, itemCount: remaining})
                    count -= remaining;
                }
            } else {
                items.push({itemId: item.id, itemState: item.state, itemCount: count})
                count = 0;
            }

            if (count <= 0) {
                break;
            }
        }

        modalContextProvider.getContext("Borrow.Modal").show({
            itemName: itemGroup.name,
            items: items
        })
    }

    return (<form action={borrowMultiple}>
        <input type="number" min="0" max={maxBorrowCount(bag, itemGroup)}
               defaultValue="0" name="count"
               className="form-control" placeholder="Recipient's username"
               aria-label="Recipient's username with two button addons"/>
        <button type="submit" className="btn btn-outline-primary w-100 mt-2">
            Add to bag
        </button>
    </form>);
}

function InventoryItem() {
    const params = useParams();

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

    return (
        <GlobalModalContext.Provider value={new ModalContextProvider()}>
            <div className="d-flex flex-column text-center contents">
                <BorrowModal/>
                <ReturnModal/>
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
                        <CreateForm itemGroup={itemGroup}/>
                    </div>
                </div>
                {createItemTable(itemGroup)}
            </div>
        </GlobalModalContext.Provider>
    );
}

export default InventoryItem;