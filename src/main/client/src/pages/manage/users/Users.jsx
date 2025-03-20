import PropTypes from "prop-types";
import UserModal from "../.././../components/UserModal";
import {useState, useEffect, useContext} from "react";
import {GlobalContext} from "../../Layout.jsx";
import ErrorPage from "../../ErrorPage.jsx";

const users = [
    {
        name: "Maria Terzi",
        id: "m1234567",
        mail: "researcher1@utwente.nl"
    },
    {
        name: "George Walker",
        id: "s7869817",
        mail: "student@utwente.nl"
    },
    {
        name: "Elen Taylor",
        id: "m8291820",
        mail: "researcher2@utwente.nl"
    },
    {
        name: "Yiyang Wang",
        id: "s9891827",
        mail: "student2@utwente.nl"
    },
    {
        name: "William Smith",
        id: "m1928192",
        mail: "employee@utwente.nl"
    },
    {
        name: "George Reader",
        id: "m8298086",
        mail: "researcher3@utwente.nl"
    },
    {
        name: "Lisa Bakker",
        id: "s9899810",
        mail: "student3@utwente.nl"
    },
    {
        name: "Eloise May",
        id: "m9273927",
        mail: "employee1@utwente.nl"
    }
]


function UserInfo({id, index, name, mail, setModalUserInfo}) {
    return (
        <tr key={id}>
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
                            <option value="2">Guest</option>
                            <option value="3">Employee</option>
                        </select>
                        <button className="btn btn-primary" type="button">Confirm new role</button>
                    </div>
                </form>
            </td>
        </tr>
    );
}

UserInfo.propTypes = {
    index: PropTypes.number.isRequired,
    name: PropTypes.string.isRequired,
    id: PropTypes.string.isRequired,
    mail: PropTypes.string.isRequired,
    setModalUserInfo: PropTypes.func.isRequired
};

function Users() {
    const session = useContext(GlobalContext).session;
    const [modalUserInfo, setModalUserInfo] = useState({name: "", userID: "", mail: ""});
    const [searchName, setSearchName] = useState("");
    const [searchedUsers, setSearchedUsers] = useState(users);
    const [showOnlyBorrowed, setShowOnlyBorrowed] = useState(false);

    if (!session.isAdmin()) {
        return <ErrorPage status={403}/>
    }

    //temporary list, to be raplaced
    //hardcoded the expected behaviour
    const borrowedUsers = ["s9899810", "m1928192", "m8291820", "s9891827"];

    useEffect(() => {
        setSearchedUsers(users.filter(user =>
            user.name.toLowerCase().includes(searchName.toLocaleLowerCase()) &&
            (!showOnlyBorrowed || borrowedUsers.includes(user.id))
        ));
    }, [searchName, showOnlyBorrowed]);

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
                {searchedUsers.length > 0 ? (
                    searchedUsers.map((user, index) => (
                        <UserInfo key={user.id} index={index} name={user.name}
                                  id={user.id} mail={user.mail} setModalUserInfo={setModalUserInfo}
                        />
                    ))
                ) : (
                    <tr>
                        <td colSpan="6" className="text-center">
                            No results were found by the given name
                        </td>
                    </tr>
                )}
                </tbody>
            </table>
            <UserModal name={modalUserInfo.name} userID={modalUserInfo.userID} mail={modalUserInfo.mail}/>
        </div>
    );
}

export default Users;