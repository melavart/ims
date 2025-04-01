import PropTypes from "prop-types";
import UserModal from "../.././../components/UserModal";
import {useState, useEffect, useContext} from "react";
import useUser from "../../../hooks/queries/useUser";
import ChangeRoleModal from "../../../components/ChangeRoleModal";
import ApiRequestData from "../../../utils/api";

import { setAlert } from "../.././../components/Alert.jsx";
import {GlobalContext} from "../../Layout.jsx";

const changeRole = async (userId) => {
    const newRole = {
        id: 1,
        name: "Employee",
    };

    try {
        console.log(`Attempting to change role for user ID: ${userId}`);

        const response = await fetch(`http://localhost:8080/api/user/${userId}/role`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json",
            },
            body: JSON.stringify(newRole),
        });

        if (response.ok) {
            setAlert("success", "Role change successful!");
        } else if (response.status === 409) {
            setAlert("warning", "User already has this role.");
        } else {
            setAlert("error", "Role change failed. Please try again.");
        }
    } catch (error) {
        console.error("Error changing role:", error);
        setAlert("error", "Failed to connect to the server. Please try again.");
    }
};





function UserInfo({userId, id, index, name, mail, currentRoleId, setModalUserInfo, setModalChangeRole}) {
    console.log(`user id is ${userId}`)
    const opt1 = currentRoleId == 0 ? "Guest" : "Employee";
    const opt2 = currentRoleId == 0 ? "Employee" : "Guest";

    return(
        <tr key={userId}>
            <th scope="row">{index}</th>
            <td>{name}</td>
            <td>{id}</td>
            <td>{mail}</td>
            <td>
                <button type="button" className="btn btn-outline-primary"
                        data-bs-toggle="modal" data-bs-target="#userModal"
                        onClick={() => setModalUserInfo({name, userID: id, mail})}>
                    Borrower Information
                </button>
            </td>
            <td colSpan="2">
                <form>
                    <div className="input-group mb-2">
                        <select className="form-select" id="inputGroupSelect03" aria-label="change role">
                            <option value="2">{opt1}</option>
                            <option value="3">{opt2}</option>
                        </select>
                        <button className="btn btn-primary" type="button"
                            // data-bs-toggle="modal" data-bs-target="#changeRoleModal"
                        onClick={() =>
                            // setModalChangeRole({name, userId: userId, currentRoleId: currentRoleId})}}>
                            changeRole(userId)}>
                            Edit</button>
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
    setModalUserInfo: PropTypes.func.isRequired,
    setModalChangeRole: PropTypes.func.isRequired
};

function Users() {
    const session = useContext(GlobalContext).session;
    const {jsonUsers} = useUser();
    const [modalUserInfo, setModalUserInfo] = useState({ name: "", userID: "", mail: "" });
    const [modalChangeRole, setModalChangeRole] = useState({name: "", userId: "", currentRoleId: ""})
    const [searchName, setSearchName] = useState("");
    const [searchedUsers, setSearchedUsers] = useState([]);
    const [showOnlyBorrowed, setShowOnlyBorrowed] = useState(false);
    const [loadingUsers, setLoadingUsers] = useState(true);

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



    return (
        <div>
            <div className="mt-4 mb-3 d-flex justify-content-center">
                <div className="input-group px-2" style={{width: "30%"}}> 
                    <span className="input-group-text">
                        <i className="bi bi-funnel"/>
                    </span>
                    <input type="text" placeholder="Filter by name.." className="form-control"
                           value={searchName} onChange={(event) => setSearchName(event.target.value)}/>
                </div>
                <div className="input-group" style={{width: "30%"}}>
                    <div className="dropdown">
                        <button className="btn btn-primary dropdown-toggle" type="button"
                                data-bs-toggle="dropdown" aria-expanded="false" style={{minWidth: "280px"}}>
                            {!showOnlyBorrowed ? "Show all users" : "Only users with borrowed items"}
                        </button>
                        <ul className="dropdown-menu">
                            <li><a className="dropdown-item" href="#"
                                   onClick={() => setShowOnlyBorrowed(false)}>
                                Show all users</a></li>
                            <li><a className="dropdown-item" href="#"
                                   onClick={() => setShowOnlyBorrowed(true)}>
                                Only users with borrowed items</a></li>
                        </ul>
                    </div>
                </div>
            </div>
            <table className="table table-striped table-hover body-secondary mx-auto"
                   style={{width: "85%"}}>
                <thead>
                <tr>
                    <th scope="col">#</th>
                    <th scope="col">Name</th>
                    <th scope="col">University ID</th>
                    <th scope="col">User Email</th>
                    <th scope="col">Borrower Information</th>
                    <th scope="col">Role</th>
                    <th/>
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
                                setModalChangeRole={setModalChangeRole}
                            />
                            ))
                        ) : (
                            <tr>
                            <td colSpan="7" className="text-center">
                                No users were found by the given name
                            </td>
                            </tr>
                        )) :
                        <tr>
                        <td colSpan="7" className="text-center">
                            No users were found
                        </td>
                        </tr>
                        }
                </tbody>
            </table>
            <UserModal name={modalUserInfo.name} userID={modalUserInfo.userID} mail={modalUserInfo.mail}/>
            {/* <ChangeRoleModal name={modalChangeRole.name} userId={modalChangeRole.userId}
            currentRoleId={modalChangeRole.currentRoleId}/> */}
        </div>
    );
}

export default Users;