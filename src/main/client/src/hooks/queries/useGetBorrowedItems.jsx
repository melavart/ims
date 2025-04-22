import {useContext, useState} from "react";
import {GlobalContext} from "../../pages/Layout.jsx";
import {setAlert} from "../../utils/alert.jsx";
import getApiUrl from "../../utils/dev.jsx";
import ApiRequestData from "../../utils/api";
import {DateToUnix} from "../../utils/date.jsx";


//returns the items that are borrowed by a given user
const useGetBorrowedItems = () => {
    const {session} = useContext(GlobalContext);
    const [jsonBorrows, setJsonBorrows] = useState([]);
    const [loadingBorrows, setLoadingBorrows] = useState(false);

    const fetchBorrowedItems = async (id) => {

        if (id) {
            setLoadingBorrows(true);
            try {
                const response = await fetch(getApiUrl(`/api/borrowItems/findByUser`), {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        "Authorization": "Bearer " + session.session.token
                    },
                    body: JSON.stringify(id),
                });

                if (!response.ok) {
                    const errorMessage = await response.text();
                    setAlert(`warning`, `Failed to fetch borrow information. Details: ${response.status} and ${errorMessage}`);
                    setLoadingBorrows(false);
                    return;
                }
                const data = await response.json();
                setJsonBorrows(data);
            } catch (error) {
                setAlert("warning", `An unexpected error occurred. Details: ${error}`);
            } finally {
                setLoadingBorrows(false);
            }
        }
    }


    return {jsonBorrows, fetchBorrowedItems, loadingBorrows}
}

export default useGetBorrowedItems;


//returns the items returned by the given user
const useGetReturnedItems = () => {
    const {session} = useContext(GlobalContext);
    const [jsonReturns, setJsonReturns] = useState([]);
    const [loadingReturns, setLoadingReturns] = useState(false);

    const fetchReturnedItems = async (id) => {

        if (id) {
            setLoadingReturns(true);
            try {
                const response = await fetch(getApiUrl(`/api/borrowItems/findByUser/returned`), {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        "Authorization": "Bearer " + session.session.token
                    },
                    body: JSON.stringify(id),
                });

                if (!response.ok) {
                    const errorMessage = await response.text();
                    setAlert(`warning`, `Failed to fetch borrow information. Details: ${response.status} and ${errorMessage}`);
                    setLoadingReturns(false);
                    return;
                }
                const data = await response.json();
                setJsonReturns(data);
            } catch (error) {
                setAlert("warning", `An unexpected error occurred. Details: ${error}`);
            } finally {
                setLoadingReturns(false);
            }
        }
    }


    return {jsonReturns, fetchReturnedItems, loadingReturns}
}

export {useGetReturnedItems};

//returns only the items borrowed by the logged in user
const useGetOwnBorrowedItems = () => {
    const {session} = useContext(GlobalContext);
    const [jsonBorrows, setJsonBorrows] = useState([]);
    const [loadingBorrows, setLoadingBorrows] = useState(false);

    const fetchBorrowedItems = async () => {

        setLoadingBorrows(true);
        try {
            const response = await fetch(getApiUrl(`/api/borrowItems/`), {
                method: "GET",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": "Bearer " + session.session.token
                }
            });

            if (!response.ok) {
                setAlert(`warning`, `Failed to fetch borrow information. Details: ${response.status}`);
                setLoadingBorrows(false);
                return;
            }
            const data = await response.json();
            setJsonBorrows(data);
        } catch (error) {
            setAlert("warning", `An unexpected error occurred. Details: ${error}`);
        } finally {
            setLoadingBorrows(false);
        }

    }


    return {jsonBorrows, fetchBorrowedItems, loadingBorrows}
}

export {useGetOwnBorrowedItems};

//returns all the users that have currently borrowed items
const useGetUsersWithBorrowedItems = () => {
    const [jsonBorrowedUsers, setJsonBorrowedUsers] = useState([]);
    const [loadingBorrowedUsers, setLoadingBorrowedUsers] = useState(false);
    const {session} = useContext(GlobalContext);

    const fetchBorrowedUsers = async () => {

        setLoadingBorrowedUsers(true);
        try {
            const response = await fetch(getApiUrl(`/api/user/userWithBorrowedItems`), {
                method: "GET",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": "Bearer " + session.session.token
                }
            });

            if (!response.ok) {
                const errorMessage = await response.text();
                setAlert(`Failed to fetch borrowed users. Details: ${response.status} and ${errorMessage}`);
                setLoadingBorrowedUsers(false);
                return;
            }
            const data = await response.json();
            setJsonBorrowedUsers(data);
        } catch (error) {
            setAlert("error", `An unexpected error occurred. Details: ${error}`);
        } finally {
            setLoadingBorrowedUsers(false);
        }
    }


    return {jsonBorrowedUsers, fetchBorrowedUsers, loadingBorrowedUsers}
}

export {useGetUsersWithBorrowedItems};

// used to return a borrowed item
const useReturnBorrowedItem = () => {
    const {session} = useContext(GlobalContext);
    const [returning, setReturning] = useState(false);

    const returnBorrowedItem = async (borrowItem) => {
        if (!borrowItem) {
            setAlert("info", "Item is already returned. Please refresh the page.");
            return;
        }

        setReturning(true);
        try {
            const requestBody = {
                id: borrowItem.borrowItem.id,
                userId: borrowItem.borrowItem.userId,
                itemCollectionId: borrowItem.borrowItem.itemCollectionId,
                itemId: borrowItem.borrowItem.itemId,
                itemName: borrowItem.borrowItem.itemName,
                requestId: borrowItem.borrowItem.requestId || null,
                quantity: borrowItem.borrowItem.quantity,
                borrowDate: borrowItem.borrowItem.borrowDate || null,
                borrowedUntil: borrowItem.borrowItem.borrowedUntil || null,
                returnDate: Date.now(),
            };

            const response = await fetch(getApiUrl(`/api/borrowItems/return`), {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": "Bearer " + session.session.token
                },
                body: JSON.stringify([requestBody]),
            });

            if (!response.ok) {
                setAlert("warning", `Failed to return item. Details: ${response.status}`);
                return;
            }

            setAlert("success", "Item successfully returned.");
        } catch (error) {
            setAlert("error", `An unexpected error occurred. Details: ${error}`);
        } finally {
            setReturning(false);
        }
    };

    return {returnBorrowedItem, returning};
};

export {useReturnBorrowedItem};

//report an item as damaged
const useReportDamagedItem = () => {
    const {session} = useContext(GlobalContext);
    const [reporting, setReporting] = useState(false);

    const reportDamagedItem = async (damageDescription, itemState, quantity, borrowItemId) => {

        setReporting(true);
        try {


            const response = await fetch(getApiUrl(`/api/borrowItems/borrowedItem?borrowedItemId=${borrowItemId}`), {
                method: "GET",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": "Bearer " + session.session.token
                }
            });

            if (!response.ok) {
                setAlert("warning", `Failed to report damage. Details: ${response.status}`);
                return;
            }

            const data = await response.json();
            const requestBody = {
                description: damageDescription,
                damageCondition: itemState,
                reportedDate: DateToUnix(new Date()),
                quantity: quantity,
                borrowId: data.id
            };


            const damageResponse = await fetch(getApiUrl(`/api/damage/`), {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": "Bearer " + session.session.token
                },
                body: JSON.stringify(requestBody),
            });

            if (!damageResponse.ok) {
                setAlert("warning", `Failed to report damage. Details: ${damageResponse.status}`);
                return;
            }
            setAlert("success", "Item successfully reported as damaged.");
        } catch (error) {
            setAlert("error", `An unexpected error occurred. Details: ${error}`);
        } finally {
            setReporting(false);
        }

    };

    return {reportDamagedItem, reporting};
};

export {useReportDamagedItem};


//extend borrow duration of an item
const useExtendBorrowDuration = () => {
    const {session} = useContext(GlobalContext);
    const [extending, setExtending] = useState(false);

    const extendBorrowDuration = async (extensionDays, itemId) => {

        setExtending(true);
        try {
            //get borrowItemId using itemId
            const response = await fetch(getApiUrl(`/api/borrowItems/borrowedItem?borrowedItemId=${itemId}`), {
                method: "GET",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": "Bearer " + session.session.token
                }
            });

            if (!response.ok) {
                setAlert("warning", `Failed to extend the borrow duration. Details: ${response.status}`);
                return;
            }

            const data = await response.json();

            const damageResponse = await fetch(getApiUrl(`/api/borrowItems/${data.id}/extend?days=${extensionDays}`), {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": "Bearer " + session.session.token
                }
            });

            if (!damageResponse.ok) {
                setAlert("warning", `You have reached the maximum day limit of borrow extension. Details: ${damageResponse.status}`);
                return;
            }
            setAlert("success", "Succesfully extended the borrow duration.");
        } catch (error) {
            setAlert("error", `An unexpected error occurred. Details: ${error}`);
        } finally {
            setExtending(false);
        }

    };

    return {extendBorrowDuration, extending};
};

export {useExtendBorrowDuration};

