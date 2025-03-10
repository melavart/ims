import {useState} from "react";

class ApiRequestData {
    constructor(url, method) {
        const [data, setData] = useState({
            loaded: false,
            requested: false,
            response: null
        })

        this.data = data;
        this.setData = setData;

        this.url = url;
        this.method = method;
    }

    request() {
        if (this.data.loaded === false && this.data.requested === false) {
            this.setData({loaded: false, requested: true, response: null})
            console.log("Creating request!")
            fetch(this.url, {method: this.method}).then(response => {
                if (response.ok) {
                    response.json().then(received => this.setData({
                        loaded: true,
                        response: received
                    }))
                }
            })
        }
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