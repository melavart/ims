import {Link} from "react-router-dom";
import {useContext, useState} from "react";
import {GlobalContext} from "./Layout.jsx";
import getApiUrl from "../utils/dev.jsx";
import ToolTip from "../components/ToolTip.jsx";
import StateForm from "../components/form/StateForm.jsx";
import FormSubmitButton from "../components/FormSubmitButton.jsx";
import ApiRequestData from "../utils/api.jsx";
import FormInput from "../components/form/FormInput.jsx";
import FormSelect from "../components/form/FormSelect.jsx";
import {DateToUnix} from "../utils/date.jsx";
import {Supervisors} from "../utils/supervisors.jsx";
import {setAlert} from "../utils/alert.jsx";
import PropTypes from "prop-types";
import {ItemDTO} from "../propTypes/Collection.jsx";
import Bag from "../utils/bag.jsx";

function CheckoutTable({bag, itemData}) {
    function checkoutRowIndividual(bag, item) {
        let error = <></>;

        if (itemData.items[item.collectionId] == null) {
            error = <div className="spinner-border text-primary ms-2" role="status">
                <span className="visually-hidden">Loading...</span>
            </div>;
        } else {
            let itemIndex = itemData.items[item.collectionId].findIndex(x => x.id === item.itemId);

            if (itemIndex === -1) {
                error = <ToolTip title="Failed to load item state. You may not be able to borrow it."
                                 id={`Checkout-LoadFailure-${item.collectionId}-${item.itemId}`}>
                    <i className="bi bi-exclamation-circle text-danger-emphasis ms-2"></i>
                </ToolTip>;
            } else {
                let individualItem = itemData.items[item.collectionId][itemIndex];

                if (individualItem.status !== 0) {
                    error = <ToolTip title="The item is already borrowed. You will NOT be able to borrow it!"
                                     id={`Checkout-AlreadyBorrowed-${item.collectionId}-${item.itemId}`}>
                        <i className="bi bi-exclamation-circle text-danger-emphasis ms-2"></i>
                    </ToolTip>;
                } else if (individualItem.condition === 2) {
                    error = <ToolTip title="This item is broken. You will still be able to borrow it."
                                     id={`Checkout-BrokenItem-${item.collectionId}-${item.itemId}`}>
                        <i className="bi bi-exclamation-circle text-danger-emphasis ms-2"></i>
                    </ToolTip>;
                }
            }
        }

        return (<tr key={item.collectionId + "|" + item.itemId}>
            <td>
                <Link onClick={() => context.hide()}
                      to={"/inventory/" + item.collectionId + "?itemId=" + item.itemId}>
                    {item.itemName} ({item.itemId})
                </Link>
            </td>
            <td>{item.count}{error}</td>
            <td>
                <button type="button" className="btn btn-sm btn-outline-danger text-danger-emphasis"
                        onClick={() => bag.removeItem(item.type, item.itemId)}>
                    <i className="bi bi-trash"></i>
                </button>
            </td>
        </tr>);
    }

    function checkoutRowBulk(bag, item) {
        let error = <></>;

        if (itemData.collections[item.collectionId] == null) {
            error = <div className="spinner-border text-primary ms-2" role="status">
                <span className="visually-hidden">Loading...</span>
            </div>;
        } else {
            let available = itemData.collections[item.collectionId];
            if (available < item.count) {
                error = <ToolTip title={`There are only ${available} available. Modify the count to borrow this item.`}
                                 className="my-auto" id={`Checkout-Availability-${item.collectionId}-${item.itemId}`}>
                    <i className="bi bi-exclamation-circle text-danger-emphasis ms-2 my-auto"></i>
                </ToolTip>;
            }
        }

        return (<tr key={item.collectionId + "|" + item.itemId}>
            <td>
                <Link to={"/inventory/" + item.collectionId}
                      onClick={() => context.hide()}>
                    {item.itemName}
                </Link>
            </td>
            <td className="d-flex">
                {
                    itemData.collections[item.collectionId] == null ?
                        <input className="form-control" type="number" value={item.count} disabled/> :
                        <FormInput type="number" defaultValue={item.count} min={1}
                                   max={itemData.collections[item.collectionId]} name={item.itemName}
                                   onChange={x => bag.setItems(item.type, item.collectionId, x)}/>
                }
                {error}
            </td>
            <td>
                <button type="button" className="btn btn-sm btn-outline-danger text-danger-emphasis"
                        onClick={() => bag.removeItem(item.type, item.itemId)}>
                    <i className="bi bi-trash"></i>
                </button>
            </td>
        </tr>);
    }

    function checkoutRowInfinite(bag, item) {
        return (<tr key={item.collectionId + "|" + item.itemId}>
            <td>
                <Link to={"/inventory/" + item.collectionId}
                      onClick={() => context.hide()}>
                    {item.itemName}
                </Link>
            </td>
            <td>
                <FormInput type="number" defaultValue={item.count} min={1} max={100}
                           name={item.itemName} onChange={x => bag.setItems(item.type, item.collectionId, x)}/>
            </td>
            <td>
                <button type="button" className="btn btn-sm btn-outline-danger text-danger-emphasis"
                        onClick={() => bag.removeItem(item.type, item.itemId)}>
                    <i className="bi bi-trash"></i>
                </button>
            </td>
        </tr>);
    }

    function checkoutRow(bag, item) {
        if (item.type === 0) {
            return checkoutRowIndividual(bag, item);
        }

        if (item.type === 1) {
            return checkoutRowBulk(bag, item);
        }

        if (item.type === 2) {
            return checkoutRowInfinite(bag, item);
        }

        return <></>;
    }

    if (bag.bagCount() === 0) {
        return (<>
            <h3>Your bag is currently empty</h3>
            <p>
                Add items from the <Link to="/inventory">inventory page</Link> or <Link to="/scan">scan an item</Link>.
            </p>
        </>);
    }

    return (<table className="table table-hover text-start table-transparent table-body">
        <thead>
        <tr>
            <th scope="col">Name</th>
            <th scope="col">Count</th>
            <th></th>
        </tr>
        </thead>
        <tbody>
        {bag.list().map(item => checkoutRow(bag, item))}
        </tbody>
    </table>);
}

CheckoutTable.propTypes = {
    bag: PropTypes.instanceOf(Bag).isRequired,
    itemData: PropTypes.arrayOf(PropTypes.shape(ItemDTO)).isRequired
}

function Checkout() {
    const {bag, session} = useContext(GlobalContext);
    const borrowRequest = new ApiRequestData("/api/", "POST", true);
    const supervisors = new Supervisors(true);
    const [itemData, setItemData] = new useState({update: 0, collections: {}, items: {}, requested: false})

    function loadItemInfo(collectionId) {
        fetch(getApiUrl(`/api/collections/${collectionId}/item`), {headers: {"Authorization": `Bearer ${session.session.token}`}}).then(response => {
            if (response.ok) {
                response.json().then(data => {
                    itemData.items[collectionId] = data;

                    setItemData({
                        update: itemData.update + 1,
                        collections: itemData.collections,
                        items: itemData.items,
                        requested: true
                    });
                });
            }
        });
    }

    function loadCollectionInfo(collectionId) {
        fetch(getApiUrl(`/api/collections/${collectionId}`), {headers: {"Authorization": `Bearer ${session.session.token}`}}).then(response => {
            if (response.ok) {
                response.json().then(data => {
                    itemData.collections[collectionId] = data.availableQuantity;

                    setItemData({
                        update: itemData.update + 1,
                        collections: itemData.collections,
                        items: itemData.items,
                        requested: true
                    });
                });
            }
        });
    }

    async function borrowItems({data}) {
        const formDate = new Date(data.get("endDate"));

        if (formDate == null || Number.isNaN(formDate.valueOf())) { // Do a check on the end date
            setAlert("warning", "An end date is required!");
            return false;
        }

        const currentDate = new Date();
        if (currentDate > formDate) {
            setAlert("warning", "End date cannot be today or in the past. Please select a date in the future.");
            return false;
        }

        const maxDate = new Date(currentDate.setDate(currentDate.getDate() + (session.isEmployee() ? 186 : 93)));
        if (maxDate < formDate) {
            setAlert("warning", `You cannot borrow items for more than ${session.isEmployee() ? "6" : "3"} months. The latest you can borrow until is ${maxDate.toDateString()}.`);
            return false;
        }

        const endDate = DateToUnix(formDate);
        let items = []; // Collect all items in an array
        for (const item of bag.list()) {
            items.push({
                itemCollectionId: item.collectionId,
                itemId: item.type === 0 ? item.itemId : null,
                quantity: item.count,
                borrowedUntil: endDate
            });
        }

        if (items.length === 0) {
            setAlert("warning", "You don't have any items in your bag.");
            return false;
        }

        if (session.isEmployee()) {
            return await borrowItemsEmployee(items);
        } else {
            return await borrowItemsGuest(items, data.get("supervisor"));
        }
    }

    function handleError(response) {
        if (!response.shownError) {
            if (response.status === 400) {
                setAlert("error", "Something went wrong, make sure all items are still available!");
                setItemData({update: 0, collections: itemData.collections, items: itemData.items, requested: false})
            } else {
                setAlert("error", `Something unexpected went wrong (${response.status})`);
                setItemData({update: 0, collections: itemData.collections, items: itemData.items, requested: false})
            }
        }
    }

    async function borrowItemsEmployee(items) {
        const response = await borrowRequest.request(items, "borrowItems/");

        if (response.success) {
            setAlert("success", "Borrowed all items");
            bag.clear();
            return true;
        }

        handleError(response);
        return false;
    }

    async function borrowItemsGuest(items, supervisor) {
        if (supervisor === "null") {
            setAlert("warning", "Please select a supervisor in order to create your request!");
            return false;
        }

        const request = {
            borrowRequest: {employeeId: supervisor},
            borrowedItems: items
        };

        const response = await borrowRequest.request(request, "borrowRequest/");

        if (response.success) {
            setAlert("success", "Borrow request has been made.");
            bag.clear();
            return true;
        }

        handleError(response);
        return false;
    }

    if (!itemData.requested) {
        let requestedCollections = []

        for (const item of bag.list()) {
            if (item.type === 0) {
                if (item.collectionId in requestedCollections) {
                    continue;
                }

                loadItemInfo(item.collectionId);
                requestedCollections.push(item.collectionId);
            } else if (item.type === 1) {
                loadCollectionInfo(item.collectionId);
            }
        }

        setItemData({
            update: 0,
            collections: itemData.collections,
            items: itemData.items,
            requested: true
        });
    }

    return (<div className="d-flex flex-column contents">
        <StateForm asyncAction={borrowItems}>
            <h1 className="fw-bold text-center">Borrow items</h1>
            <div className="d-flex justify-content-center flex-column flex-md-row py-4">
                <div className="col-10 col-md-5 mx-3 mb-3">
                    <CheckoutTable bag={bag} itemData={itemData}/>
                </div>
                <div className="vr d-none d-md-block"></div>
                <div className="col-10 col-md-3 mx-3 mb-3">
                    <h2 className="mb-5">Borrow {bag.bagCount()} item(s)</h2>
                    <div className="form-floating mb-3">
                        <FormInput required={true} type="date" name="endDate"/>
                        <label className="form-label">Borrow until</label>
                    </div>
                    {
                        session.isEmployee() ?
                            <></> :
                            <div className="mb-3">
                                <label className="form-label">Supervisor</label>
                                <FormSelect required={true} name="supervisor">
                                    {
                                        supervisors.supervisorsRequest.hasData() ?
                                            <>
                                                <option value="null">Select your supervisor</option>
                                                {
                                                    supervisors.supervisorsRequest.response().map(x => {
                                                        if (x.status !== 1) {
                                                            return <></>;
                                                        }

                                                        return <option value={supervisors.getId(x)}
                                                                       key={supervisors.getId(x)}>
                                                            {supervisors.getEmail(x)}
                                                        </option>;
                                                    })
                                                }
                                            </> :
                                            <option value="null">Loading supervisors...</option>
                                    }
                                </FormSelect>
                            </div>
                    }
                    <FormSubmitButton classes="btn btn-outline-primary w-100" apiRequest={borrowRequest}>
                        {session.isEmployee() ? "Borrow all items" : "Create borrow request"}
                    </FormSubmitButton>
                    <button type="button" className="btn btn-outline-primary w-100 mt-2"
                            onClick={() => setItemData({
                                update: 0,
                                collections: [],
                                items: [],
                                requested: false
                            })}>
                        Refresh item info
                    </button>
                </div>
            </div>
        </StateForm>
    </div>);
}

export default Checkout;