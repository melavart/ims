import {useContext, useState} from "react";
import ApiRequestData from "./api.jsx";
import {GlobalContext} from "../pages/Layout.jsx";
import getApiUrl from "./dev.jsx";
import {setAlert} from "./alert.jsx";

class Supervisors {
    constructor(onlyGuests = false) {
        const session = useContext(GlobalContext).session;
        const [userData, setUserData] = new useState({update: 0, users: {}})

        if (session.isEmployee()) {
            this.supervisorsRequest = new ApiRequestData("/api/supervisor/employee", "GET", false, false);
        } else {
            this.supervisorsRequest = new ApiRequestData("/api/supervisor/user", "GET", false, false);
        }

        this.active = !onlyGuests || !session.isEmployee();
        this.employee = session.isEmployee();
        this.token = session.session.token;
        this.userData = userData;
        this.setUserData = setUserData;
        this.request();
    }

    request(force = false) {
        if (!this.active) {
            return;
        }

        this.supervisorsRequest.request(null, null, true, force).then(response => {
            if (response.success) {
                let requested = [];
                for (const request of response.data) {
                    if (!(request.guestId in requested)) {
                        this.loadUserInfo(request.guestId);
                        requested.push(request.guestId);
                    }

                    if (!(request.employeeId in requested)) {
                        this.loadUserInfo(request.employeeId);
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

    loadUserInfo(userId) {
        fetch(getApiUrl(`/api/user/${userId}`), {headers: {"Authorization": `Bearer ${this.token}`}}).then(response => {
            if (response.ok) {
                response.json().then(data => {
                    this.userData.users[userId] = data;

                    this.setUserData({
                        update: this.userData.update + 1,
                        users: this.userData.users
                    });
                });
            }
        });
    }

    getId(request) {
        return this.employee ? request.guestId : request.employeeId;
    }

    getEmail(request) {
        const data = this.userData.users[this.getId(request)];

        if (data == null) {
            return <div className="spinner-border text-primary" role="status">
                <span className="visually-hidden">Loading...</span>
            </div>
        }

        return data.email;
    }
}

function loadAllSupervisors() {
    const allEmployees = new ApiRequestData("/api/user/role/1", "GET", false, false);
    const allAdmins = new ApiRequestData("/api/user/role/2", "GET", false, false);

    let supervisors = []

    function requestInfo(api) {
        api.request(null, null, true).then(response => {
            if (!response.success && response.status >= 0 && !response.shownError) {
                setAlert("danger", `Could not load a list of available supervisors (${response.status})`);
            }
        })

        if (api.hasData()) {
            supervisors.push(...api.response());
        }
    }

    requestInfo(allEmployees);
    requestInfo(allAdmins);

    supervisors.sort(x => x.email);

    return supervisors;
}

export {Supervisors, loadAllSupervisors};