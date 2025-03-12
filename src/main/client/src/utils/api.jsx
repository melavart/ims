import {useState} from "react";

class ApiRequestData {
    constructor(url, method, allowMultiple = false) {
        const [data, setData] = useState({
            loaded: false,
            requested: false,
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
    }

    clear() {
        this.setData({
            loaded: false,
            requested: false,
            response: null
        });
    }

    async request(requestData = null, expectData = false) {
        if ((this.data.loaded === false && this.data.requested === false) || this.allowMultiple) {
            let requestInfo = {
                method: this.method
            }

            if (requestData != null) {
                requestInfo.headers = {
                    "Content-Type": "application/json",
                }
                requestInfo.body = JSON.stringify(requestData);
            }

            this.setData({loaded: false, requested: true, response: null})

            let response;
            try {
                response = await fetch(this.url, requestInfo);
            } catch {
                return {success: false, status: -1}; // Failed to create request
            }

            if (response.ok) {
                if (!expectData) {
                    this.setData({loaded: true, requested: false, response: null});
                    return {success: true, status: response.status};
                }

                try {
                    let json = await response.json();
                    this.setData({loaded: true, requested: false, response: json});
                } catch {
                    return {success: false, status: response.status}; // Failed to read the expected data
                }

                return {success: true, status: response.status};
            }

            return {success: false, status: response.status}; // Did not get an ok response
        }

        return {success: false, status: -1}; // Could not create request
    }

    hasData() {
        return this.data.loaded
    }

    response() {
        if (this.hasData()) {
            return this.data.response;
        }

        return null;
    }
}

export default ApiRequestData;