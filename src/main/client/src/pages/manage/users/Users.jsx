import PropTypes from "prop-types";
import UserModal from "../.././../components/UserModal";
import {useState, useEffect, useContext} from "react";
import useUser from "../../../hooks/queries/useUser";
import { setAlert } from "../../../utils/alert.jsx";
import useGetBorrowedItems, {useGetUsersWithBorrowedItems} from "../../../hooks/queries/useGetBorrowedItems.jsx";
import {GlobalContext} from "../../Layout.jsx";
import { changeRole } from "../../../hooks/queries/useUser";
import ErrorPage from "../../ErrorPage.jsx";


function UserInfo({userId, id, index, name, mail, currentRoleId, setModalUserInfo}) {
    const [roleId, setRoleId] = useState(currentRoleId);
    const opt1 = currentRoleId == 2 ? "Admin" : currentRoleId == 1 ? "Employee" : "Guest";
    const opt1Value = currentRoleId == 2 ? {"id":2,"name":"Admin"} : currentRoleId == {"id":1,"name":"Employee"} ? 1 : {"id":0,"name":"Guest"};
    const opt2 = currentRoleId == 2 ? "Employee" : currentRoleId == 1 ? "Guest" : "Employee";
    const opt2Value = currentRoleId == 2 ? {"id":1,"name":"Employee"} : currentRoleId == 1 ? {"id":0,"name":"Guest"} : {"id":1,"name":"Employee"};
    const opt3 = currentRoleId == 2 ? "Guest" : "Admin";
    const opt3Value = currentRoleId == 2 ? {"id":0,"name":"Guest"} : {"id":2,"name":"Admin"};
    const {fetchBorrowedItems} = useGetBorrowedItems();
    const session = useContext(GlobalContext).session;



    return(
        <tr key={userId}>
            <th scope="row">{index}</th>
            <td>{name}</td>
            <td className="d-none d-lg-table-cell d-md-table-cell">{id}</td>
            <td className="d-none d-lg-table-cell">{mail}</td>
            <td colSpan={1} className="d-none d-lg-table-cell" >
                <button type="button" className="btn btn-outline-primary"
                data-bs-toggle="modal" data-bs-target="#userModal" 
                        onClick={() => {
                            setModalUserInfo({name,userID: id,mail, id: userId})
                            fetchBorrowedItems(userId);}}>
                            Borrower Information
                </button>
            </td>
            <td colSpan={2} className="d-lg-none" >
                <button type="button" className="btn btn-outline-primary"
                data-bs-toggle="modal" data-bs-target="#userModal" 
                        onClick={() => {
                            setModalUserInfo({name,userID: id,mail, id: userId})
                            fetchBorrowedItems(userId);}}>
                            Borrower Information
                </button>
            </td>
            <td className="d-none d-lg-table-cell" colSpan="2">
                <form>
                    <div className="input-group flex-column flex-md-row">
                        <select className="form-select mb-2 mb-md-0" id={`role-select-${userId}`} aria-label="change role">
                            <option value={JSON.stringify(opt1Value)}>{opt1}</option>
                            <option value={JSON.stringify(opt2Value)}>{opt2}</option>
                            <option value={JSON.stringify(opt3Value)}>{opt3}</option>
                        </select>
                        <button className="btn btn-primary" type="button"
                        onClick={() => {
                            const selectedElement = document.getElementById(`role-select-${userId}`);
                            const newRole = selectedElement.value;
                            const newRoleId = JSON.parse(newRole).id;
                            if (roleId != newRoleId) {
                                changeRole(userId, newRole, session.session.token)
                                setRoleId(newRoleId);}
                            else {
                                setAlert("Info", "User already has the selected role.");
                            }
                            }}>
                            Change</button>
                    </div>
                </form>
            </td>
        </tr>
    );
}

UserInfo.propTypes = {
    userId: PropTypes.number.isRequired,
    index: PropTypes.number.isRequired,
    name: PropTypes.string.isRequired,
    id: PropTypes.string.isRequired,
    mail: PropTypes.string.isRequired,
    currentRoleId: PropTypes.number.isRequired,
    setModalUserInfo: PropTypes.func.isRequired
};

function Users() {
    const session = useContext(GlobalContext).session;
    const {jsonUsers} = useUser();
    const [modalUserInfo, setModalUserInfo] = useState({ name: "", userID: "", mail: "" });
    const [searchName, setSearchName] = useState("");
    const [searchedUsers, setSearchedUsers] = useState([]);
    const [showOnlyBorrowed, setShowOnlyBorrowed] = useState(false);
    const [loadingUsers, setLoadingUsers] = useState(true);
    const {jsonBorrowedUsers, fetchBorrowedUsers} = useGetUsersWithBorrowedItems();


    if (!session.isAdmin()) {
        return <ErrorPage status={403}/>
    }

    useEffect(() =>
        {
            if (!jsonUsers) {
                setLoadingUsers(true);
            } else {
                setLoadingUsers(false);
                setSearchedUsers(jsonUsers);

            }
        }, [jsonUsers]);





    useEffect(() => {
        if (!jsonUsers) return;
            setSearchedUsers(searchName ? jsonUsers.filter(user =>
                `${user.firstName} ${user.lastName}`.toLowerCase().includes(searchName.toLowerCase())
        ) : jsonUsers);
    }, [searchName, jsonUsers])

    useEffect(() => {
        fetchBorrowedUsers();
        if (!jsonUsers) return;
            if (showOnlyBorrowed) {
                setSearchedUsers(jsonBorrowedUsers && jsonBorrowedUsers.length > 0 ?
                     jsonUsers.filter(user => {
                    const hasBorrowed = jsonBorrowedUsers.some(borrowedUser =>{
                    return borrowedUser.id === user.id})
            return hasBorrowed}) : []);
            }
            else {
                setSearchedUsers(jsonUsers);
            }
    }, [showOnlyBorrowed, jsonUsers])



    return (
        <div className="contents">
            <div className="mt-4 mb-3 d-flex justify-content-center">
            <div className="row mx-2 mx-md-4">
                    <div className="col-12 col-md-6 mb-2">
                        <div className="input-group">
                            <span className="input-group-text">
                                <i className="bi bi-funnel"/>
                            </span>
                            <input type="text" placeholder="Filter by name.." className="form-control"
                                value={searchName} onChange={(event) => setSearchName(event.target.value)}/>
                        </div>
                    </div>
                    <div className="col-12 col-md-6 mb-2">
                        <div className="dropdown">
                            <button className="btn btn-primary dropdown-toggle w-100" type="button"
                                    data-bs-toggle="dropdown" aria-expanded="false" style={{ minWidth: "280px" }}>
                                {!showOnlyBorrowed ? "Show all users" : "Only users with borrowed items"}
                            </button>
                            <ul className="dropdown-menu">
                                <li><a className="dropdown-item" href="#"
                                    onClick={() => setShowOnlyBorrowed(false)}>
                                    Show all users</a></li>
                                <li><a className="dropdown-item" href="#"
                                    onClick={() => {setShowOnlyBorrowed(true)
                                        fetchBorrowedUsers();}
                                    }>
                                    Only users with borrowed items</a></li>
                            </ul>
                        </div>
                    </div>
                </div>
            </div>
            <div className="table-responsive">
            <table className="table table-striped table-hover body-secondary mx-auto px-2"
                   style={{width: "85%"}}>
                <thead>
                <tr>
                    <th scope="col">#</th>
                    <th scope="col">Name</th>
                    <th scope="col" className="d-none d-lg-table-cell d-md-table-cell">University ID</th>
                    <th scope="col" className="d-none d-lg-table-cell">User Email</th>
                    <th scope="col" >Borrower Information</th>
                    <th scope="col" className="d-none d-lg-table-cell">Role</th>
                    <th className="d-none d-sm-table-cell"/>
                </tr>
                </thead>
                <tbody>
                { !loadingUsers && jsonUsers ? (
                    searchedUsers.length > 0 ? (
                            searchedUsers.map((user, index) => (
                            <UserInfo key={user.id} userId={user.id} index={index}
                            name={user.firstName + " " + user.lastName}
                                id={user.universityId} mail={user.email}
                                currentRoleId={user.role} setModalUserInfo={setModalUserInfo}
                            />
                            ))
                        ) :
                        (
                            <tr>
                            <td colSpan="100" className="text-center">
                            {showOnlyBorrowed ?
                                "Currently there are no users with borrowed items" :
                                "No users were found by the given name"
                            }
                            </td>
                            </tr>
                        )) : (
                        <tr>
                        <td colSpan="100" className="text-center">
                            Loading users...
                        </td>
                        </tr>
                        )}
                </tbody>
            </table>
            </div>
            <UserModal name={modalUserInfo.name} userID={modalUserInfo.userID} mail={modalUserInfo.mail} id={modalUserInfo.id}/>
        </div>
    );
}

export default Users;