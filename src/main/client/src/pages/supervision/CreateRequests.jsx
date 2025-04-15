import FormSubmitButton from "../../components/FormSubmitButton.jsx";
import ApiRequestData from "../../utils/api.jsx";
import {setAlert} from "../../utils/alert.jsx";

function CreateRequests({onComplete}) {
    const createRequestApi = new ApiRequestData("/api/supervisor/user", "POST", true);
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

    function createRequest(data) {
        let supervisor = supervisors.find(x => x.email === data.get("supervisor"));

        if (supervisor == null) {
            setAlert("warning", "No supervisor given. Make sure you enter the correct email.");
            return;
        }

        let requestData = {id: supervisor.id};
        createRequestApi.request(requestData).then(response => {
            if (response.success) {
                setAlert("success", "Created the new request.");
                onComplete();
            } else if (!response.shownError) {
                if (response.status === 409) {
                    setAlert("danger", "Failed to create request, there is already an open request to this supervisor.");
                } else {
                    setAlert("danger", `Failed to create the request (${response.status})`);
                }
            }
        });
    }

    return (<div className="col-11 col-md-6 mx-3 mb-3">
            <h2>Create a new supervisor request</h2>
            <form action={createRequest}>
                <div className="mb-3">
                    <label htmlFor="supervisor" className="form-label">Supervisor</label>
                    <input className="form-control" name="supervisor" id="supervisor" list="datalistOptions"
                           placeholder="Please enter supervisor email"/>
                    <datalist id="datalistOptions">
                        {
                            supervisors.map(x => {
                                return <option value={x.email} key={x.id}></option>
                            })
                        }
                    </datalist>
                </div>
                <FormSubmitButton apiRequest={createRequestApi} classes="btn btn-outline-primary w-100">
                    Create request
                </FormSubmitButton>
            </form>
        </div>
    );
}

export default CreateRequests;