
import PropTypes from "prop-types";
import UserModal from "../../../components/UserModal";
import { useState } from "react";

const users = [
    {
        name: "Maria Terzi",
        id: "e1234567",
        mail: "researcher1@utwente.nl"
    },
    {
        name: "George Walker",
        id: "s7869817",
        mail: "student@utwente.nl"
    },
    {
        name: "Elen Taylor",
        id: "e8291820",
        mail: "researcher2@utwente.nl"
    },
    {
        name: "Yiyang Wang",
        id: "s9891827",
        mail: "student2@utwente.nl"
    },
    {
        name: "William Smith",
        id: "e1928192",
        mail: "employee@utwente.nl"
    }
]


function UserInfo({id, index, name, mail, setModalUserInfo}) {
    return(
        <tr key={id}>
            <th scope="row">{index}</th>
            <td>{name}</td>
            <td>{id}</td>
            <td>{mail}</td>
            <td>
                <button type="button" className="btn btn-outline-primary" 
                data-bs-toggle="modal" data-bs-target="#userModal"
                        onClick={() => setModalUserInfo([name,id,mail])}>
                            Borrower Information
                </button>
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
    const [modalUserInfo, setModalUserInfo] = useState([]);

    return(
        <div>
            <table className="table table-striped table-hover body-secondary mx-auto"
            style={{width: "80%"}}>
                <thead>
                <tr>
                    <th scope = "col">#</th>
                    <th scope="col">Name</th>
                    <th scope="col">University ID</th>
                    <th scope="col">User Email</th>
                    <th scope="col">Borrower Information</th>
                    <th/>
                </tr>
                </thead>
                <tbody>
                    {users.map((user, index) => (
                    <UserInfo key={user.id} index={index} name={user.name} 
                    id={user.id} mail={user.mail} setModalUserInfo={setModalUserInfo}/>
                    ))}
                </tbody>
            </table>
            <UserModal name={modalUserInfo[0]} userID={modalUserInfo[1]} mail={modalUserInfo[2]}/>
        </div>
    );
}

export default Users;