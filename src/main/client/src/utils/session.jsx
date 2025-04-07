import {useState} from "react";

/**
 * Represents the current session the user has opened.
 * Will keep in sync with local storage to ensure the session works as long as it's valid.
 */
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

    /**
     * Update the session information.
     * @param contents new session information
     * @private
     */
    _updateSession(contents) {
        localStorage.setItem('session', JSON.stringify(contents));
        this.setSession(contents);
    }

    /**
     * Check whether the user has a valid session. A session is considered valid if the expiration time hasn't passed yet.
     * @returns {boolean} Whether the user has a valid session
     */
    hasSession() {
        return this.session.expiration != null && this.session.expiration > Date.now();
    }

    /**
     * Whether the current is user is logged in as an employee or admin (has employee permissions).
     * Will default to false if the session is not valid.
     * @returns {boolean} Whether the user has employee permissions
     */
    isEmployee() {
        return this.hasSession() && (this.session.role === "employee" || this.session.role === "admin");
    }

    /**
     * Whether the current is user is logged in as an admin.
     * Will default to false if the session is not valid.
     * @returns {boolean} Whether the user has admin permissions
     */
    isAdmin() {
        return this.hasSession() && this.session.role === "admin";
    }

    /**
     * Create a new session with the given information.
     * @param account The account information of the user
     * @param token The session token
     * @param expiration The expiration time
     * @param role The role the user has ("guest"|"employee"|"admin")
     */
    createSession(account, token, expiration, role) {
        this._updateSession({account, token, expiration, role});
    }

    /**
     * Clear the session information. Will immediately log the user out on the front-end.
     */
    destroySession() {
        this._updateSession({});
    }
}

export default Session;