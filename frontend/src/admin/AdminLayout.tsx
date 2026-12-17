import { useState } from 'react'
import './Admin.css'

import Inventory from './pages/Inventory'
import Customers from './pages/Customers'
import Sales from './pages/Sales'

type AdminPage =
    | 'Inventory'
    | 'Customers'
    | 'Sales & Orders'

const menuItems: AdminPage[] = [
    'Inventory',
    'Customers',
    'Sales & Orders'
]

export default function AdminLayout() {
    const [activePage, setActivePage] =
        useState<AdminPage>('Inventory')

    return (
        <div className="admin-layout">
            <header className="admin-header">
                <h1>Plant Store - Admin</h1>

                <a href="/" className="admin-back">
                    Back to Store
                </a>
            </header>

            <nav className="admin-nav">
                {menuItems.map(item => (
                    <button
                        key={item}
                        className={
                            activePage === item
                                ? 'admin-nav-item active'
                                : 'admin-nav-item'
                        }
                        onClick={() => setActivePage(item)}
                    >
                        {item}
                    </button>
                ))}
            </nav>

            <main className="admin-content">
                {activePage === 'Inventory' && <Inventory />}

                {activePage === 'Customers' && <Customers />}

                {activePage === 'Sales & Orders' && <Sales />}
            </main>
        </div>
    )
}