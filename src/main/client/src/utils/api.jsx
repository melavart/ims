import {useContext, useState} from "react";
import getApiUrl from "./dev.jsx";
import {GlobalContext} from "../pages/Layout.jsx";
import {setAlert} from "./alert.jsx";

/**
 * Helper class to help with API calls. Makes sure the API doesn't get repeatedly called when re-rendering the page
 * and allows for easier data extraction.
 */
class ApiRequestData {

    /**
     * Create a new instance, keeping track of an api call.
     * Each instance will only be able to have 1 open api call.
     * @param url The base URL of the api that needs to be used (can later be extended)
     * @param method The request method that should be used
     * @param allowMultiple Whether the request can be called multiple times without forcing it. (setting it to false will prevent calling the API on each rerender)
     * @param showDefaultErrors Whether the default errors should be shown
     */
    constructor(url, method, allowMultiple = false, showDefaultErrors = true) {
        const {session} = useContext(GlobalContext);
        const [data, setData] = useState({
            loaded: false,
            requested: false,
            failed: false,
            status: 0,
            response: null
        })

        this.data = data;
        this.setData = setData;

        if (!url.startsWith("/")) {
            url = "/" + url;
        }

        this.url = getApiUrl(url);
        this.session = session;

        this.method = method;
        this.allowMultiple = allowMultiple;
        this.showDefaultErrors = showDefaultErrors;
    }

    /**
     * Create a new API request.
     *
     * Can return a few special status codes:
     *  - (-1) -> Failed to create request. Most likely a server connection failure, see the console for more details.
     *  - (-2) -> There is still an active request running.
     *  - (-3) -> This request was already executed and does not allow multiple. To prevent this use `force = true`, or `clear()` before the request.
     *
     * @param requestData The data to be attached to the body
     * @param pathExtension The extension that should be placed on the url (`null` will not place anything)
     * @param expectData Whether to expect data to be in the response body. If set to true, will fail the request if no body is given.
     * @param force Whether to force the request, when set to true this will ignore whether the request has already been executed before.
     * @returns {Promise<{data: any, success: boolean, status: number, shownError: boolean}>} Promise with the received body, whether the request succeeded, status code gotten from the server, and whether an error has already been displayed to the user.
     */
    async request(requestData = null, pathExtension = null, expectData = false, force = false) {
        if (this.data.requested) {
            if (this.showDefaultErrors) {
                setAlert("warning", "Already attempting this action. Please wait until it is finished!");
            }
            return {success: false, status: -2, shownError: this.showDefaultErrors}; // If we are still awaiting a request response, don't allow anything.
        }

        if ((this.data.loaded || this.data.failed) && !this.allowMultiple && !force) {
            if (this.showDefaultErrors) {
                setAlert("warning", "Action is already finished.");
            }
            return {success: false, status: -3, shownError: this.showDefaultErrors}; // If we don't allow multiple, and already got a response, don't make a request again.
        }

        let url = this.url;
        if (pathExtension != null) {
            url += pathExtension;
        }

        if (import.meta.env.DEV) {
            console.log("Creating request to: " + url);
        }

        let requestInfo = {
            method: this.method
        }

        requestInfo.headers = {};
        if (requestData != null) {
            requestInfo.headers["Content-Type"] = "application/json";
            requestInfo.body = JSON.stringify(requestData);
        }

        if (this.session.hasSession()) {
            requestInfo.headers["Authorization"] = `Bearer ${this.session.session.token}`;
        }

        // Indicate that we are making a request.
        this._setRequesting()

        let response;
        try {
            response = await fetch(url, requestInfo);
        } catch (e) {
            this._setFailed(-1, null);
            if (this.showDefaultErrors) {
                setAlert("error", "Failed to connect to the server. Refresh the page and try again.");
            }
            console.error(e);
            return {success: false, status: -1, shownError: this.showDefaultErrors}; // Failed to create request
        }

        if (response.ok) {
            if (!expectData) {
                let json = null;
                try {
                    json = await response.json()
                } catch {
                    // Ignore any errors
                }

                this._setLoaded(json);
                return {success: true, status: response.status, data: json, shownError: false};
            }

            try {
                let json = await response.json()
                this._setLoaded(json);
                return {success: true, status: response.status, data: json, shownError: false};
            } catch {
                const shown = this._setFailed(-4, null);
                return {success: false, status: -4, shownError: shown}; // Failed to read the expected data
            }
        }

        let json = null;
        try {
            json = await response.json();
        } catch {
            //Ignore
        }

        const shown = this._setFailed(response.status, json);
        return {success: false, status: response.status, data: json, shownError: shown}; // Did not get an ok response
    }

    /**
     * Check whether this instance has already received data.
     * Will only count data as received if the response was ok (`200`) and there was JSON data found.
     * @returns {boolean} Whether data has been received
     */
    hasData() {
        return this.data.loaded && this.data.response != null;
    }

    /**
     * Check whether the request has failed. Will be true if the last request got any code except an ok (`200`) code.
     * @returns {boolean} Whether the request failed
     */
    hasFailed() {
        return this.data.failed;
    }

    /**
     * Check whether this instance is currently awaiting a request.
     * @returns {boolean} Whether there is still a request running
     */
    isRequesting() {
        return this.data.requested;
    }

    /**
     * Return the last received status code.
     * If this instance is currently requesting, the status code will always be 0, regardless of the last finished request.
     * @returns {number} Last received status code
     */
    status() {
        return this.data.status;
    }

    /**
     * Get the data received. If `hasData()` is false, it will return null.
     * @returns {any} The received data or null
     */
    response() {
        if (this.hasData()) {
            return this.data.response;
        }

        return null;
    }

    /**
     * Indicate the instance started a request. Keeping all data from previous requests.
     * @private
     */
    _setRequesting() {
        this.setData({
            loaded: this.data.loaded,
            requested: true,
            failed: false,
            status: 0,
            response: this.data.response
        })
    }

    /**
     * Indicate that this instance has successfully completed the request.
     * @param json JSON data that was received or null
     * @private
     */
    _setLoaded(json) {
        this.setData({loaded: true, requested: false, failed: false, status: 200, response: json});
    }

    /**
     * Indicate that this instance has failed the request it attempted.
     *
     * This is also what shows the error alerts for error codes above 0.
     * @param status Status received from the request
     * @param json JSON data that was received or null
     * @private
     */
    _setFailed(status, json) {
        this.setData({loaded: false, requested: false, failed: true, status: status, response: json});

        if (status === 401) {
            this.session.destroySession(); // Clear the session info as it is not valid anymore
            setAlert("danger", "You are currently not logged in. Please login to continue.");
            return true;
        } else if (status === 403) {
            setAlert("danger", "You do not have enough permissions. Check whether you are logged in to the correct account.");
            return true;
        }

        if (this.showDefaultErrors) {
            if (status === -4) {
                setAlert("danger", "Failed to read the JSON data from the server.");
                return true;
            }
        }

        return false;
    }

    /**
     * Clear all information in this instance.
     * Will do a full reset.
     */
    clear() {
        this.setData({
            loaded: false,
            requested: false,
            failed: false,
            status: 0,
            response: null
        });
    }
}

export default ApiRequestData;