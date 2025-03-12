import {useState} from "react";
import {setAlert} from "../components/Alert.jsx";

class ApiRequestData {
    constructor(url, method, allowMultiple = false, showDefaultErrors = true) {
        const [data, setData] = useState({
            loaded: false,
            requested: false,
            failed: false,
            response: null
        })

        this.data = data;
        this.setData = setData;

        if (!url.startsWith("/")) {
            url = "/" + url;
        }

        if (import.meta.env.DEV) {
            this.url = `http://localhost:8080${url}`;
        } else {
            this.url = url;
        }

        this.method = method;
        this.allowMultiple = allowMultiple;
        this.showDefaultErrors = showDefaultErrors;
    }

    async request(requestData = null, expectData = false) {
        if (this.data.requested) {
            if (this.showDefaultErrors) {
                setAlert("warning", "Already attempting this action. Please wait until it is finished!");
            }
            return {success: false, status: -2}; // If we are still awaiting a request response, don't allow anything.
        }

        if ((this.data.loaded || this.data.failed) && !this.allowMultiple) {
            if (this.showDefaultErrors) {
                setAlert("warning", "Action is already finished.");
            }
            return {success: false, status: -3}; // If we don't allow multiple, and already got a response, don't make a request again.
        }

        if (import.meta.env.DEV) {
            console.log("Creating request to: " + this.url);
        }

        let requestInfo = {
            method: this.method
        }

        if (requestData != null) {
            requestInfo.headers = {
                "Content-Type": "application/json",
            }
            requestInfo.body = JSON.stringify(requestData);
        }

        // Indicate that we are making a request.
        this.setRequesting()

        let response;
        try {
            response = await fetch(this.url, requestInfo);
        } catch {
            this.setFailed();
            if (this.showDefaultErrors) {
                setAlert("error", "Failed to connect to the server. Refresh the page and try again.");
            }
            return {success: false, status: -1}; // Failed to create request
        }

        if (response.ok) {
            if (!expectData) {
                this.setLoaded(null);
                return {success: true, status: response.status};
            }

            try {
                this.setLoaded(await response.json());
                return {success: true, status: response.status};
            } catch {
                this.setFailed()
                return {success: false, status: response.status}; // Failed to read the expected data
            }
        }

        this.setFailed();
        return {success: false, status: response.status}; // Did not get an ok response
    }

    hasData() {
        return this.data.loaded;
    }

    hasFailed() {
        return this.data.failed;
    }

    isRequesting() {
        return this.data.requested;
    }

    response() {
        if (this.hasData()) {
            return this.data.response;
        }

        return null;
    }

    setRequesting() {
        this.setData({loaded: false, requested: true, failed: false, response: null})
    }

    setLoaded(json) {
        this.setData({loaded: true, requested: false, failed: false, response: json});
    }

    setFailed() {
        this.setData({loaded: false, requested: false, failed: true, response: null});
    }

    clear() {
        this.setData({
            loaded: false,
            requested: false,
            response: null
        });
    }
}

export default ApiRequestData;