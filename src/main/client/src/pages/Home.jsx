import CustomButton from "../components/CustomButton";
import { useNavigate } from "react-router-dom";

const Home = () => {
    const navigate = useNavigate();

    return(
        <div>
            {/*first half of page with navigation */}
            <div className="d-flex flex-column justify-content-center align-items-center" style={{ backgroundColor: "#DAFCF5", minHeight: "40vh"}}>
          
                <h2 className="fw-bold mt-5" style={{ color: "#30665B" }}>Pervasive Systems</h2>
                <h3 className="fw-semibold" style={{ color: "#30665B" }}>Inventory Management</h3>
                <div className="container mb-5">
                    <div className="d-flex gap-5 justify-content-center">
                            <CustomButton text={"Scanning items"} icon={"bi bi-upc-scan"} handleClick={() => navigate("/")}/>
                            <CustomButton text={"Borrowed items"} icon={"bi bi-receipt"} handleClick={() => navigate("/")}/>
                            <CustomButton text={"View inventory"} icon={"bi bi-inboxes-fill"} handleClick={() => navigate("/")}/>

                    </div>
                </div>

            </div>

            {/*borrowed items */}
            {/**the current background color of the table is terrible, until we can manage to customize the color it was the most bearable option */}
            <div className="d-flex flex-column justify-content-center align-items-center" style={{ backgroundColor: "#51C0A9", minHeight: "60vh" }}>
          
                <h2 className="mt-0 fw-bold" style={{ color: "#DAFCF5" }}>Borrowed Items</h2>
                <table className="table mx-auto text-center" style={{ width: "90%", backgroundColor: "#DAFCF5"}}>
                    <thead className="table-success">
                        <tr>
                        <th scope="col">Item ID</th>
                        <th scope="col">Name</th>
                        <th scope="col">Borrowed</th>
                        <th scope="col">Until</th>
                        </tr>
                    </thead>
                    <tbody className="table-success">
                        <tr>
                        <td>0623254147</td>
                        <td>HC-SR04 ULTRASONIC SONAR DISTANCE SENSOR</td>
                        <td>4</td>
                        <td>28/02/2025 (2 days)</td>
                        </tr>
                    </tbody>
                </table>

      </div>
        </div>
    );
    
    

};

export default Home;