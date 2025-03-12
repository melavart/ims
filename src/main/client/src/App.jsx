import {BrowserRouter, Route, Routes} from "react-router-dom";
import Bag from "./utils/bag.jsx"
import Layout from "./pages/Layout.jsx";
import Home from "./pages/Home.jsx";
import NoPage from "./pages/NoPage.jsx";
import Login from "./pages/login/Login.jsx";
import Signup from "./pages/login/Signup.jsx";
import ResetPassword from "./pages/login/ResetPassword.jsx";
import Inventory from "./pages/inventory/Inventory.jsx";
import InventoryItem from "./pages/inventory/InventoryItem.jsx";
import Checkout from "./pages/Checkout.jsx";
import Users from "./pages/manage/users/Users.jsx";
import Category from "./pages/category/Category.jsx";
import AccountRequests from "./pages/manage/accounts/AccountRequests.jsx";

function App() {
    const bag = new Bag();

    return (
        <BrowserRouter>
            <Routes>
                <Route path="/" element={<Layout bag={bag}/>}>
                    <Route index element={<Login/>}/>
                    <Route path="/checkout" element={<Checkout bag={bag}/>}/>
                    <Route path="/inventory" element={<Inventory/>}/>
                    <Route path="/inventory/:id" element={<InventoryItem bag={bag}/>}/>
                    <Route path="/home" element={<Home/>}/>
                    <Route path="/signup" element={<Signup/>}/>
                    <Route path="/forgotpassword" element={<ResetPassword/>}/>
                    <Route path="/manage/categories" element={<Category/>}/>
                    <Route path="/manage/users" element={<Users/>}/>
                    <Route path="/manage/accounts" element={<AccountRequests/>}/>
                    <Route path="*" element={<NoPage/>}/>
                </Route>
            </Routes>
        </BrowserRouter>
    );
}

export default App
