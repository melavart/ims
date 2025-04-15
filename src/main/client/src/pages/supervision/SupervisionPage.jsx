import {useContext} from "react";
import {GlobalContext} from "../Layout.jsx";
import CreateRequests from "./CreateRequests.jsx";
import ApiRequestData from "../../utils/api.jsx";
import SupervisorRequestList from "../../components/supervision/SupervisorRequestList.jsx";
import SupervisorList from "../../components/supervision/SupervisorList.jsx";
import GuestRequestList from "../../components/supervision/GuestRequestList.jsx";
import {Supervisors} from "../../utils/supervisors.jsx";
import ShowBorrowList from "../../components/supervision/ShowBorrowList.jsx";
import {GlobalModalContext, ModalContextProvider} from "../../utils/modal.jsx";
import BorrowRequestModal from "../../components/modals/BorrowRequestModal.jsx";
import {setAlert} from "../../utils/alert.jsx";

function SupervisionPage() {
    const session = useContext(GlobalContext).session;
    let supervisors = new Supervisors();
    let openBorrowRequests = new ApiRequestData("/api/borrowRequest/", "GET", false, false);

    function request(force = false) {
        openBorrowRequests.request(null, null, true, force).then(response => {
            if (!response.success && !response.shownError && response.status > 0) {
                setAlert("danger", `Failed to load borrow information (${response.status})`);
            }
        });
    }

    request();

    return (<div className="contents">
        <GlobalModalContext.Provider value={new ModalContextProvider()}>
            <BorrowRequestModal reload={() => {
                supervisors.request(true);
                request(true);
            }}/>
            <div className="d-flex justify-content-center flex-column flex-md-row py-4">
                {
                    session.isEmployee() ?
                        <></> :
                        <CreateRequests onComplete={() => {
                            supervisors.request(true);
                            request(true);
                        }}/>
                }
                <br className="d-block d-md-none mb-5"/>
                <div className="col-11 col-md-6 mx-3 mb-3">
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
                                    supervisors={supervisors} reload={() => {
                        supervisors.request(true);
                        request(true);
                    }}/>
                    <h2 className="mt-5">Open requests</h2>
                    <h5>Supervisor requests</h5>
                    {
                        session.isEmployee() ?
                            <SupervisorRequestList request={supervisors.supervisorsRequest}
                                                   supervisors={supervisors}
                                                   reload={() => {
                                                       supervisors.request(true);
                                                       request(true);
                                                   }}/> :
                            <GuestRequestList request={supervisors.supervisorsRequest} supervisors={supervisors}
                                              reload={() => {
                                                  supervisors.request(true);
                                                  request(true);
                                              }}/>
                    }
                    <h5 className="mt-3">Borrow requests</h5>
                    <ShowBorrowList request={openBorrowRequests} supervisors={supervisors}/>
                </div>
            </div>
        </GlobalModalContext.Provider>
    </div>);
}

export default SupervisionPage;