
import PropTypes from "prop-types";
import UserModal from "../.././../components/UserModal";
import { useState, useEffect } from "react";
import useUser from "../../../hooks/queries/useUser";
import useChangeRole from "../../../hooks/queries/useChangeRole";



function UserInfo({userId, id, index, name, mail, currentRoleId, setModalUserInfo}) {

    const changeRole = useChangeRole();

    const handleRoleChange = () => {
        changeRole.mutate({ userId, currentRoleId})
    }

    return(
        <tr key={userId}>
            <th scope="row">{index}</th>
            <td>{name}</td>
            <td>{id}</td>
            <td>{mail}</td>
            <td>
                <button type="button" className="btn btn-outline-primary" 
                data-bs-toggle="modal" data-bs-target="#userModal"
                        onClick={() => setModalUserInfo({name,userID: id,mail})}>
                            Borrower Information
                </button>
            </td>
            <td colSpan="2">
                <form>
                    <div className="input-group mb-2">
                        <select className="form-select" id="inputGroupSelect03" aria-label="change role">
                            <option value="2">Guest</option>
                            <option value="3">Employee</option>
                        </select>
                        <button className="btn btn-primary" type="button" onClick={() => handleRoleChange()}>
                            Confirm new role</button>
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
    const {jsonUsers} = useUser();
    const [modalUserInfo, setModalUserInfo] = useState({ name: "", userID: "", mail: "" });
    const [searchName, setSearchName] = useState("");
    const [searchedUsers, setSearchedUsers] = useState();
    const [showOnlyBorrowed, setShowOnlyBorrowed] = useState(false);
    const [loadingUsers, setLoadingUsers] = useState(true);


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
            if (jsonUsers) {
                setSearchedUsers(jsonUsers.filter(user =>
                `${user.firstName} ${user.lastName}`.toLowerCase().includes(searchName.toLocaleLowerCase())
        ));}
    }, [searchName, jsonUsers])



    return(
        <div>
            <div className="mt-4 mb-3 d-flex justify-content-center">
                <div className="input-group px-2" style={{width: "30%"}}> 
                    <span className="input-group-text">
                        <i className="bi bi-funnel"/>
                    </span>
                        <input type="text" placeholder="Filter by name.." className="form-control"
                        value={searchName} onChange={(event) => setSearchName(event.target.value)} />
                </div>                              
                <div className="input-group" style={{width: "30%"}}> 
                    <div className="dropdown">
                        <button className="btn btn-primary dropdown-toggle" type="button"
                         data-bs-toggle="dropdown" aria-expanded="false" style={{minWidth:"280px"}}>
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
                    <th scope ="col">#</th>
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
                            console.log(`id is ${user.role.id}`),
                            <UserInfo userId={user.id} index={index} name={user.firstName + " " + user.lastName}
                                id={user.universityId} mail={user.email} 
                                currentRoleId={user.role.id} setModalUserInfo={setModalUserInfo}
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
        </div>
    );
}

export default Users;