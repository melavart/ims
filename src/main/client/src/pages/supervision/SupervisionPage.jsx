import {useContext, useState} from "react";
import {GlobalContext} from "../Layout.jsx";
import CreateRequests from "./CreateRequests.jsx";
import ApiRequestData from "../../utils/api.jsx";
import {setAlert} from "../../components/Alert.jsx";
import ConfirmationModal from "../../components/modals/ConfirmationModal.jsx";
import SupervisorRequestList from "../../components/supervision/SupervisorRequestList.jsx";
import SupervisorList from "../../components/supervision/SupervisorList.jsx";
import getApiUrl from "../../utils/dev.jsx";
import * as PropTypes from "prop-types";
import GuestRequestList from "../../components/supervision/GuestRequestList.jsx";
import Supervisors from "../../utils/supervisors.jsx";

function SupervisionPage() {
    const session = useContext(GlobalContext).session;
    let supervisors = new Supervisors();
    let openBorrowRequests; // TODO

    return (<div className="contents">
        <div className="d-flex justify-content-center py-4">
            {
                session.isEmployee() ?
                    <></> :
                    <CreateRequests onComplete={() => supervisors.request(true)}/>
            }

            <div className="col-6 mx-3 mb-3">
                {
                    supervisors.supervisorsRequest.hasFailed() ?
                        <>
                            <h3>Something when wrong while loading the page information</h3>
                            <p>Refresh the page to try again</p>
                        </> :
                        <></>
                }
                {session.isEmployee() ? <h2>Supervising</h2> : <h2>Your supervisors</h2>}
                <SupervisorList isEmployee={session.isEmployee()} request={supervisors.supervisorsRequest}
                                supervisors={supervisors} reload={() => supervisors.request(true)}/>
                <h2>Open requests</h2>
                {
                    session.isEmployee() ?
                        <SupervisorRequestList request={supervisors.supervisorsRequest}
                                               supervisors={supervisors}
                                               reload={() => supervisors.request(true)}/> :
                        <GuestRequestList request={supervisors.supervisorsRequest} supervisors={supervisors}
                                          reload={() => supervisors.request(true)}/>
                }
            </div>
        </div>
    </div>);
}

export default SupervisionPage;