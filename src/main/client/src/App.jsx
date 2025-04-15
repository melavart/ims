import {BrowserRouter, Route, Routes} from "react-router-dom";
import {Layout} from "./pages/Layout.jsx";
import Home from "./pages/Home.jsx";
import ErrorPage from "./pages/ErrorPage.jsx";
import Signup from "./pages/login/Signup.jsx";
import ResetPassword from "./pages/login/ResetPassword.jsx";
import OneTimeLogin from "./pages/login/OneTimeLogin.jsx";
import SendOneTimePassword from "./pages/login/SendOneTimePassword.jsx";
import SetNewPassword from "./pages/login/SetNewPassword.jsx";
import Inventory from "./pages/inventory/Inventory.jsx";
import InventoryItem from "./pages/inventory/InventoryItem.jsx";
import Checkout from "./pages/Checkout.jsx";
import Users from "./pages/manage/users/Users.jsx";
import Category from "./pages/manage/category/Category.jsx";
import ViewCategory from "./pages/manage/category/ViewCategory.jsx";
import CreateItem from "./pages/manage/CreateItem.jsx";
import SupervisionPage from "./pages/supervision/SupervisionPage.jsx";
import Projects from "./pages/manage/projects/Projects.jsx";
import ViewProject from "./pages/manage/projects/ViewProject.jsx";

function App() {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/" element={<Layout/>}>
                    <Route index element={<Home/>}/>
                    <Route path="/checkout" element={<Checkout/>}/>
                    <Route path="/inventory" element={<Inventory/>}/>
                    <Route path="/inventory/:id" element={<InventoryItem/>}/>
                    <Route path="/signup" element={<Signup/>}/>
                    <Route path="/forgotpassword" element={<ResetPassword/>}/>
                    <Route path="/onetimelogin" element={<OneTimeLogin/>}/>
                    <Route path="/requestonetimepassword" element={<SendOneTimePassword/>}/>
                    <Route path="/resetPassword" element={<SetNewPassword/>}/>
                    <Route path="/supervision" element={<SupervisionPage/>}/>
                    <Route path="/manage/create-item" element={<CreateItem/>}/>
                    <Route path="/manage/categories" element={<Category/>}/>
                    <Route path="/manage/categories/:id" element={<ViewCategory/>}/>
                    <Route path="/manage/projects" element={<Projects/>}/>
                    <Route path="/manage/projects/:id" element={<ViewProject/>}/>
                    <Route path="/manage/users" element={<Users/>}/>
                    <Route path="*" element={<ErrorPage status={404}/>}/>
                </Route>
            </Routes>
        </BrowserRouter>
    );
}

export default App
