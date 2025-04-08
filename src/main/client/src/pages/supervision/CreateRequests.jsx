import FormSubmitButton from "../../components/FormSubmitButton.jsx";
import ApiRequestData from "../../utils/api.jsx";
import {setAlert} from "../../components/Alert.jsx";

function CreateRequests({onComplete}) {
    const createRequestApi = new ApiRequestData("/api/supervisor/user", "POST", true);
    const allSupervisors = new ApiRequestData("/api/user/role/1", "GET", false, false);

    allSupervisors.request(null, null, true).then(response => {
        if (!response.success && response.status >= 0 && !response.shownError) {
            setAlert("danger", `Could not load a list of available supervisors (${response.status})`);
        }
    })

    function createRequest(data) {
        let id = parseInt(data.get("supervisor"));

        if (isNaN(id)) {
            setAlert("warning", "Select a supervisor to create a request.");
            return;
        }

        let requestData = {id};
        createRequestApi.request(requestData).then(response => {
            if (response.success) {
                setAlert("success", "Created the new request.");
                onComplete();
            } else if (!response.shownError) {
                setAlert("danger", `Failed to create the request (${response.status})`);
            }
        });
    }

    return (<div className="col-6 mx-3 mb-3">
        <h2>Create a new supervisor request</h2>
        <form action={createRequest}>
            <div className="mb-3">
                <label htmlFor="supervisor" className="form-label">Supervisor</label>
                <select className="form-select" name="supervisor" id="supervisor">
                    <option>Select supervisor</option>
                    {
                        allSupervisors.hasData() ?
                            allSupervisors.response().map(x => {
                                return <option value={x.id} key={x.id}>{x.email}</option>
                            }) :
                            <></>
                    }
                </select>
            </div>
            <FormSubmitButton apiRequest={createRequestApi} text="Create request" classes="w-100"/>
        </form>
    </div>);
}

export default CreateRequests;