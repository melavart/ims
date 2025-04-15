import {useContext, useRef, useState} from "react";
import ApiRequestData from "../../utils/api.jsx";
import FormSubmitButton from "../FormSubmitButton.jsx";
import {setAlert} from "../Alert.jsx";
import {getVariableTypeText} from "../../utils/enums.jsx";
import {GlobalModalContext} from "../../utils/modal.jsx";
import {StateForm} from "../form/StateForm.jsx";
import FormInput from "../form/FormInput.jsx";
import FormSelect from "../form/FormSelect.jsx";
import {StringDateToUnix} from "../../utils/date.jsx";

function CreateProjectModal({created}) {
    const context = useContext(GlobalModalContext).createContext("Create.Project.Modal", null);
    const createProjectData = new ApiRequestData("/api/projects/", "POST", true);

    async function createProject({data}) {
        const name = data.get("projectName");
        const startDate = StringDateToUnix(data.get("startDate"));
        const endDate = StringDateToUnix(data.get("endDate"));
        let supervisor = data.get("supervisor");

        if (supervisor === "null") {
            supervisor = null;
        }

        if (startDate > endDate) {
            setAlert("warning", "The end date must be after the start date.");
            return;
        } else if (startDate === endDate) {
            setAlert("warning", "The end date cannot be the same as the start date.");
            return;
        }

        const requestData = {
            name: name,
            startDate: startDate,
            endDate: endDate,
            contactPersonId: supervisor
        }

        const response = await createProjectData.request(requestData);

        if (response.success) {
            created();
            context.hide();
            setAlert("success", `Create the new category: ${name}`);
            return true;
        } else {
            if (!response.shownError) {
                if (response.status === 409) {
                    setAlert("warning", "The server encountered a conflict. This is probably because a project with this name already exists!");
                } else if (response.status >= 0) {
                    setAlert("error", `Something unexpected went wrong during the request (${response.status})`);
                }
            }

            return false;
        }
    }

    return (<StateForm asyncAction={createProject}>
            <div className="modal fade" id="borrowModal" tabIndex="-1" aria-labelledby="ProjectModal" aria-hidden="true"
                 ref={context.modalRef}>
                <div className="modal-dialog modal-dialog-scrollable">
                    <div className="modal-content">
                        <div className="modal-header">
                            <h1 className="modal-title fs-5" id="ProjectModal">Create new category</h1>
                            <button type="button" className="btn-close" data-bs-dismiss="modal"
                                    aria-label="Close"></button>
                        </div>
                        <div className="modal-body">
                            <div className="mb-3">
                                <label htmlFor="projectName" className="form-label">Project name</label>
                                <FormInput type="text" className="form-control" id="projectName" name="projectName"
                                           required={true}/>
                            </div>
                            <div className="mb-3">
                                <label htmlFor="startDate" className="form-label">Start date</label>
                                <FormInput type="date" className="form-control" id="startDate" name="startDate"
                                           required={true}/>
                            </div>
                            <div className="mb-3">
                                <label htmlFor="endDate" className="form-label">End date</label>
                                <FormInput type="date" className="form-control" id="endDate" name="endDate"
                                           required={true}/>
                            </div>
                            <div className="mb-3">
                                <label className="form-label">Supervisor</label>
                                <FormSelect className="form-select" required={true} name="supervisor">
                                    <option value="null">Select a contact person</option>
                                    {/* TODO: Get all supervisors */}
                                </FormSelect>
                            </div>
                        </div>
                        <div className="modal-footer">
                            <button type="button" className="btn btn-outline-secondary" data-bs-dismiss="modal">
                                Close
                            </button>
                            <FormSubmitButton apiRequest={createProjectData}>
                                Create category
                            </FormSubmitButton>
                        </div>
                    </div>
                </div>
            </div>
        </StateForm>
    );
}

export default CreateProjectModal;