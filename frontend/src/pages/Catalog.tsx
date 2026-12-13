import { useState } from "react";

//Product layout style
type Product = {
    id: number;
    name: string;
    price: number;
    category: string;
    description: string;
    brand: string;
    quantity: number;
    imageUrl: string | null;   //null for testing
};

//test fake products
const products: Product[] = [
    { id: 1, name: "Cactus Plant", price: 25, category: "Indoor Plants",
        description: "Small desert plant", brand: "GreenNest", quantity: 15, imageUrl: null},
    { id: 2, name: "Clay Pot", price: 12, category: "Pots and Planters",
        description: "Medium size plant pot", brand: "EarthCraft", quantity: 13, imageUrl: null},
    { id: 3, name: "Sunflower Seeds", price: 8, category: "Outdoor Plants",
        description: "Seeds. Soak for 2 days prior to sowing", brand: "SunnySprout", quantity: 40, imageUrl: null}
];


export default function Catalog() {
    //which button is clicked for category default is to show all categories
    const [category, setCategory] = useState("All");
    const [brand, setBrand] = useState("All");
    const [sort, setSort] = useState("none"); //for price
    const [open, setOpen] = useState(false); //for filter panel

    //manually adding what to show
    const shown: Product[] = [];
    for (const p of products) {
        let show = true;
        if (category !== "All" && p.category !== category) {
            show = false;
        }
        if (brand !== "All" && p.brand !== brand) {
            show = false;
        }
        if (show) {
            shown.push(p);
        }
    }

    if (sort === "low") {
        shown.sort((a, b) => a.price - b.price);
    } else if (sort === "high") {
        shown.sort((a, b) => b.price - a.price);
    }

    return (
        <div>
            <h1>Catalog</h1>

            <button className="filter-button" onClick={() => setOpen(!open)}>⇅ Filter</button>

            {open && (
                <div className="filter-panel">
                    <label>Category
                        <select value={category} onChange={(e) => setCategory(e.target.value)}>
                            <option>All</option>
                            <option>Indoor Plants</option>
                            <option>Outdoor Plants</option>
                            <option>Pots and Planters</option>
                            <option>Plant care and supplies</option>
                            <option>Gardening accessories</option>
                            <option>Kits and bundles</option>
                        </select>
                    </label>
                    <label>Brand
                        <select value={brand} onChange={(e) => setBrand(e.target.value)}>
                            <option>All</option>
                            <option>GreenNest</option>
                            <option>EarthCraft</option>
                            <option>SunnySprout</option>
                        </select>
                    </label>
                    <label>Price
                        <select value={sort} onChange={(e) => setSort(e.target.value)}>
                            <option value="none">Default</option>
                            <option value="low">Low to high</option>
                            <option value="high">High to low</option>
                        </select>
                    </label>
                </div>
            )}

            <div className="grid">
                {shown.map((p) => (
                    <div className="card" key={p.id}>
                    {p.imageUrl
                        ? <img className="photo" src={p.imageUrl} alt={p.name} />
                        : <div className="photo">🪴</div>}
                        <h3>{p.name}</h3>
                        <div className="brand">{p.brand}</div>
                        <p>${p.price}</p>
                        <button>Add to cart</button>
                    </div>
                ))}
            </div>
        </div>
    );
}