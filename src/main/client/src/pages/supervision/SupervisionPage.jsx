import {useContext, useState} from "react";
import {GlobalContext} from "../Layout.jsx";
import CreateRequests from "./CreateRequests.jsx";
import ApiRequestData from "../../utils/api.jsx";
import {setAlert} from "../../components/Alert.jsx";
import ConfirmationModal from "../../components/modals/ConfirmationModal.jsx";
import SupervisorRequestList from "../../components/supervision/SupervisorRequestList.jsx";
import SupervisorList from "../../components/supervision/SupervisorList.jsx";
import getApiUrl from "../../utils/dev.jsx";
import * as PropTypes from "prop-types";
import GuestRequestList from "../../components/supervision/GuestRequestList.jsx";

function SupervisionPage() {
    const session = useContext(GlobalContext).session;
    let supervisorsRequest;
    let openBorrowRequests; // TODO

    const [userData, setUserData] = new useState({update: 0, users: {}})

    if (session.isEmployee()) {
        supervisorsRequest = new ApiRequestData("/api/supervisor/employee", "GET", false, false);
    } else {
        supervisorsRequest = new ApiRequestData("/api/supervisor/user", "GET", false, false);
    }

    function loadUserInfo(userId) {
        fetch(getApiUrl(`/api/user/${userId}`), {headers: {"Authorization": `Bearer ${session.session.token}`}}).then(response => {
            if (response.ok) {
                response.json().then(data => {
                    userData.users[userId] = data;

                    setUserData({
                        update: userData.update + 1,
                        users: userData.users
                    });
                });
            }
        });
    }

    function loadData(force = false) {
        supervisorsRequest.request(null, null, true, force).then(response => {
            if (response.success) {
                let requested = [];
                for (const request of response.data) {
                    if (!(request.guestId in requested)) {
                        loadUserInfo(request.guestId);
                        requested.push(request.guestId);
                    }

                    if (!(request.employeeId in requested)) {
                        loadUserInfo(request.employeeId);
                        requested.push(request.employeeId);
                    }
                }

                return;
            }

            if (!response.success && response.status >= 0 && !response.shownError) {
                setAlert("danger", `Failed to load supervisors list (${response.status})`);
            }
        });
    }

    loadData();

    return (<div className="contents">
        <div className="d-flex justify-content-center py-4">
            {
                session.isEmployee() ?
                    <></> :
                    <CreateRequests onComplete={() => loadData(true)} users={userData.users}/>
            }

            <div className="col-6 mx-3 mb-3">
                {supervisorsRequest.hasFailed() ? <><h3>Something when wrong while loading the page information</h3>
                    <p>Refresh the page to try again</p></> : <></>}
                {session.isEmployee() ? <h2>Supervising</h2> : <h2>Your supervisors</h2>}
                <SupervisorList isEmployee={session.isEmployee()} request={supervisorsRequest} users={userData.users}
                                reload={() => loadData(true)}/>
                <h2>Open requests</h2>
                {
                    session.isEmployee() ?
                        <SupervisorRequestList request={supervisorsRequest} reload={() => loadData(true)}
                                               users={userData.users}/> :
                        <GuestRequestList request={supervisorsRequest} reload={() => loadData(true)}
                                          users={userData.users}/>
                }
            </div>
        </div>
    </div>);
}

export default SupervisionPage;