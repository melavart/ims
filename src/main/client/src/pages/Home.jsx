import CustomButton from "../components/CustomButton";
import ModalHelper from "../utils/modal_utils.jsx";
import ReturnModal from "../components/ReturnModal.jsx";

const Home = () => {
    let returnModal = new ModalHelper();

    return (
        <div>
            <ReturnModal.ReturnModal modal={returnModal}/>

            {/*first half of page with navigation */}
            <div className="d-flex flex-column justify-content-center align-items-center body-primary"
                 style={{minHeight: "40vh"}}>
                <h2 className="fw-bold mt-5">Pervasive Systems</h2>
                <h3 className="fw-semibold">Inventory Management</h3>
                <div className="container mb-5">
                    <div className="d-flex gap-5 justify-content-center">
                        <CustomButton text={"Scanning items"} icon={"bi-upc-scan"}
                                      handleClick={"/scan"}/>
                        <CustomButton text={"Borrowed items"} icon={"bi-receipt"}
                                      handleClick={"#borrowed-items"}/>
                        <CustomButton text={"View inventory"} icon={"bi-inboxes-fill"}
                                      handleClick={"/inventory"}/>

                    </div>
                </div>

            </div>

            {/*borrowed items */}
            {/**the current background color of the table is terrible, until we can manage to customize the color it was the most bearable option */}
            <div className="d-flex flex-column justify-content-center body-secondary"
                 style={{minHeight: "60vh"}}>
                <h2 className="mt-0 fw-bold text-center" id="borrowed-items">Borrowed Items</h2>
                <table className="table table-hover table-transparent table-body-secondary mx-auto"
                       style={{width: "90%"}}>
                    <thead>
                    <tr>
                        <th scope="col">Item ID</th>
                        <th scope="col">Name</th>
                        <th scope="col">Borrowed</th>
                        <th scope="col">Until</th>
                        <th></th>
                    </tr>
                    </thead>
                    <tbody>
                    <tr>
                        <td>0623254147</td>
                        <td>HC-SR04 ULTRASONIC SONAR DISTANCE SENSOR</td>
                        <td>4</td>
                        <td>28/02/2025 (2 days)</td>
                        <td>
                            <button className="btn btn-outline-primary" type="button"
                                    onClick={() => ReturnModal.showReturnModal(returnModal, "HC-SR04 ULTRASONIC SONAR DISTANCE SENSOR", 623254147, 4)}>
                                Return
                            </button>
                        </td>
                    </tr>
                    <tr>
                        <td>0623254147</td>
                        <td>HC-SR04 ULTRASONIC SONAR DISTANCE SENSOR</td>
                        <td>4</td>
                        <td>28/02/2025 (2 days)</td>
                        <td>
                            <button className="btn btn-outline-primary" type="button"
                                    onClick={() => ReturnModal.showReturnModal(returnModal, "HC-SR04 ULTRASONIC SONAR DISTANCE SENSOR", 623254147, 4)}>
                                Return
                            </button>
                        </td>
                    </tr>
                    <tr>
                        <td>0623254147</td>
                        <td>HC-SR04 ULTRASONIC SONAR DISTANCE SENSOR</td>
                        <td>4</td>
                        <td>28/02/2025 (2 days)</td>
                        <td>
                            <button className="btn btn-outline-primary" type="button"
                                    onClick={() => ReturnModal.showReturnModal(returnModal, "HC-SR04 ULTRASONIC SONAR DISTANCE SENSOR", 623254147, 4)}>
                                Return
                            </button>
                        </td>
                    </tr>
                    </tbody>
                </table>

            </div>
        </div>
    );


};

export default Home;