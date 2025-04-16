import HomeButton from "../components/HomeButton.jsx";
import {ModalContextProvider, GlobalModalContext} from "../utils/modal.jsx";
import ReturnModal from "../components/modals/ReturnModal.jsx";
import {useGetOwnBorrowedItems} from "../hooks/queries/useGetBorrowedItems.jsx";
import {useContext, useEffect} from "react";
import {UnixToString} from "../utils/date.jsx";
import { GlobalContext } from "./Layout.jsx";
import { useReturnBorrowedItem } from "../hooks/queries/useGetBorrowedItems.jsx";

const Home = () => {
    const {session} = useContext(GlobalContext);
    const {jsonBorrows, fetchBorrowedItems, loadingBorrows} = useGetOwnBorrowedItems();
    const {returnBorrowedItem, returning} = useReturnBorrowedItem();

    useEffect(() => {
        fetchBorrowedItems(session.session.account.id);
    }, []);

    function GeneratedTable( {returnBorrowedItem} ) {
        const modalContextProvider = useContext(GlobalModalContext);
        const context = modalContextProvider.getContext("Return.Modal");

        return (<table className="table table-hover table-transparent table-body-secondary mx-auto"
                       style={{width: "90%"}}>
            <thead>
            <tr>
                <th scope="col">Item ID</th>
                <th scope="col">Name</th>
                <th scope="col">Quantity</th>
                <th scope="col">Until</th>
                <th></th>
            </tr>
            </thead>
            <tbody>
            {loadingBorrows ? (
                    <tr>
                        <td colSpan="7" className="text-center">
                            Loading borrowed items...
                        </td>
                    </tr>
                ) :
                jsonBorrows && jsonBorrows.length > 0 ? (
                        jsonBorrows.map((item, index) => {
                            return (
                            <tr key={index}>
                                <td>{item.itemId}</td>
                                <td>{item.itemName}</td>
                                <td>{item.quantity}</td>
                                <td>{UnixToString(item.borrowedUntil)}</td>
                                <td>
                                    <button className="btn btn-outline-primary" type="button"
                                            onClick={() => {
                                                context.show({
                                                    itemName: item.itemName,
                                                    itemId: item.itemId,
                                                    itemCount: item.quantity,
                                                    borrowItem: item
                                                });
                                            }}>
                                        Return
                                    </button>
                                </td>
                            </tr>
                        )})
                    ) :
                    (
                        <tr>
                            <td colSpan="7" className="text-center">
                                No borrowed items were found.
                            </td>
                        </tr>
                    )}
            </tbody>
        </table>);
    }

    return (
        <GlobalModalContext.Provider value={new ModalContextProvider()}>
            <ReturnModal returnBorrowedItem={returnBorrowedItem} returning={returning}/>

            {/*first half of page with navigation */}
            <div className="d-flex flex-column justify-content-center align-items-center body-primary"
                 style={{minHeight: "40vh"}}>
                <h2 className="fw-bold mt-5">Pervasive Systems</h2>
                <h3 className="fw-semibold">Inventory Management</h3>
                <div className="container mb-5">
                    <div className="row gap-5 justify-content-center">
                        <div className="col-sm-3" style={{maxWidth: "50%"}}>
                            <HomeButton text={"Borrowed items"} icon={"bi-receipt"}
                                        handleClick={"#borrowed-items"}/>
                        </div>
                        <div className="col-sm-3" style={{maxWidth: "50%"}}>
                            <HomeButton text={"View inventory"} icon={"bi-inboxes-fill"}
                                        handleClick={"/inventory"}/>
                        </div>
                    </div>
                </div>
            </div>

            {/*borrowed items */}
            <div className="d-flex flex-column justify-content-center body-secondary"
                 style={{minHeight: "60vh"}}>
                <h2 className="mt-0 fw-bold text-center" id="borrowed-items">Borrowed Items</h2>
                <GeneratedTable returnBorrowedItem={returnBorrowedItem}/>
            </div>
        </GlobalModalContext.Provider>
    );
}

export default Home;