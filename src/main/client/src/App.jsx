import {BrowserRouter, Route, Routes} from "react-router-dom";
import Layout from "./pages/Layout.jsx";
import Home from "./pages/Home.jsx";
import NoPage from "./pages/NoPage.jsx";
import Login from "./pages/login/Login.jsx";
import Signup from "./pages/login/Signup.jsx";
import ResetPassword from "./pages/login/ResetPassword.jsx";

function App() {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/" element={<Layout/>}>
                    <Route index element={<Login/>}/>
                    <Route path="*" element={<NoPage/>}/>
                    <Route path="/home" element={<Home/>}/>
                    <Route path="/signup" element={<Signup/>}/>
                    <Route path="/forgotpassword" element={<ResetPassword/>} />
                </Route>
            </Routes>
        </BrowserRouter>
    );
}

export default App
