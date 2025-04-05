import {useState} from "react";

class Session {
    constructor() {
        let initial;

        try {
            initial = JSON.parse(localStorage.getItem("session"));
        } catch {
            initial = {};
        }

        if (initial == null) {
            initial = {};
        }

        const [session, setSession] = useState(initial);
        this.session = session;
        this.setSession = setSession;
    }

    updateSession(contents) {
        localStorage.setItem('session', JSON.stringify(contents));
        this.setSession(contents);
    }

    hasSession() {
        return this.session.expiration != null && this.session.expiration > Date.now();
    }

    isEmployee() {
        return this.hasSession() && (this.session.role === "employee" || this.session.role === "admin");
    }

    isAdmin() {
        return this.hasSession() && this.session.role === "admin";
    }

    createSession(account, token, expiration, role) {
        this.updateSession({account, token, expiration, role});
    }

    destroySession() {
        this.updateSession({});
    }
}

export default Session;