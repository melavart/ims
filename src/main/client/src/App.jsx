import {BrowserRouter, Route, Routes} from "react-router-dom";
import Bag from "./utils/bag.jsx"
import Layout from "./pages/Layout.jsx";
import Home from "./pages/Home.jsx";
import NoPage from "./pages/NoPage.jsx";
import Inventory from "./pages/inventory/Inventory.jsx";
import InventoryItem from "./pages/inventory/InventoryItem.jsx";
import Checkout from "./pages/Checkout.jsx";

function App() {
    const bag = new Bag();

    return (
        <BrowserRouter>
            <Routes>
                <Route path="/" element={<Layout bag={bag}/>}>
                    <Route index element={<Home/>}/>
                    <Route path="/checkout" element={<Checkout bag={bag}/>}/>
                    <Route path="/inventory" element={<Inventory/>}/>
                    <Route path="/inventory/:id" element={<InventoryItem bag={bag}/>}/>
                    <Route path="*" element={<NoPage/>}/>
                </Route>
            </Routes>
        </BrowserRouter>
    );
}

export default App
