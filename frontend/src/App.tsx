import { Routes, Route, Link } from "react-router";
import Catalog from "./pages/Catalog";
import Cart from "./pages/Cart";
import Status from "./pages/Status";
import Profile from "./pages/Profile";

export default function App() {
    return (
        <>
            <Routes>
                <Route path="/" element={<Catalog />} />
                <Route path="/cart" element={<Cart />} />
                <Route path="/status" element={<Status />} />
                <Route path="/profile" element={<Profile />} />
            </Routes>
            <nav>
                <Link to="/">🌿 Browse</Link>
                <Link to="/cart">🪴 Cart</Link>
                <Link to="/profile">👤 Profile</Link>
            </nav>
        </>
    );
}