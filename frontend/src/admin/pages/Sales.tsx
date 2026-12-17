import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'

import {
    getOrders,
    getOrder,
    getCustomers,
    getProducts
} from '../services/adminApi'

import type {
    Order,
    OrderDetail,
    Customer,
    Product,
    OrderFilters
} from '../services/adminApi'

export default function Sales() {
    const [orders, setOrders] = useState<Order[]>([])
    const [customers, setCustomers] = useState<Customer[]>([])
    const [products, setProducts] = useState<Product[]>([])

    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [optionsError, setOptionsError] = useState('')

    const [customerId, setCustomerId] = useState('')
    const [productId, setProductId] = useState('')
    const [startDate, setStartDate] = useState('')
    const [endDate, setEndDate] = useState('')

    const [selectedOrder, setSelectedOrder] =
        useState<OrderDetail | null>(null)

    const [detailLoading, setDetailLoading] = useState(false)
    const [detailError, setDetailError] = useState('')

    useEffect(() => {
        let cancelled = false

        async function initializeOrders() {
            try {
                const data = await getOrders()

                if (!cancelled) {
                    setOrders(data)
                }
            } catch (err) {
                if (!cancelled) {
                    setError(
                        err instanceof Error
                            ? err.message
                            : 'Unable to load sales records.'
                    )
                }
            } finally {
                if (!cancelled) {
                    setLoading(false)
                }
            }
        }

        async function initializeFilterOptions() {
            try {
                const [customerData, productData] =
                    await Promise.all([
                        getCustomers(),
                        getProducts()
                    ])

                if (!cancelled) {
                    setCustomers(customerData)
                    setProducts(productData)
                }
            } catch (err) {
                if (!cancelled) {
                    setOptionsError(
                        err instanceof Error
                            ? err.message
                            : 'Unable to load filter options.'
                    )
                }
            }
        }

        void initializeOrders()
        void initializeFilterOptions()

        return () => {
            cancelled = true
        }
    }, [])

    async function loadOrders(filters: OrderFilters = {}) {
        setLoading(true)
        setError('')
        setSelectedOrder(null)
        setDetailError('')

        try {
            const data = await getOrders(filters)
            setOrders(data)
        } catch (err) {
            setError(
                err instanceof Error
                    ? err.message
                    : 'Unable to load sales records.'
            )
        } finally {
            setLoading(false)
        }
    }

    async function handleViewDetails(orderId: number) {
        setDetailLoading(true)
        setDetailError('')
        setSelectedOrder(null)

        try {
            const data = await getOrder(orderId)
            setSelectedOrder(data)
        } catch (err) {
            setDetailError(
                err instanceof Error
                    ? err.message
                    : 'Unable to load order details.'
            )
        } finally {
            setDetailLoading(false)
        }
    }

    function handleFilter(e: FormEvent<HTMLFormElement>) {
        e.preventDefault()

        if (startDate && endDate && startDate > endDate) {
            setError(
                'Start date cannot be later than end date.'
            )
            return
        }

        const filters: OrderFilters = {}

        if (customerId) {
            filters.customerId = Number(customerId)
        }

        if (productId) {
            filters.productId = Number(productId)
        }

        if (startDate) {
            filters.startDate = startDate
        }

        if (endDate) {
            filters.endDate = endDate
        }

        void loadOrders(filters)
    }

    function handleReset() {
        setCustomerId('')
        setProductId('')
        setStartDate('')
        setEndDate('')

        void loadOrders()
    }

    function formatDate(value: string) {
        return new Date(value).toLocaleString('en-CA')
    }

    return (
        <section>
            <h2>Sales & Orders</h2>

            <form
                className="admin-form"
                onSubmit={handleFilter}
            >
                <h3>Filter Sales Records</h3>

                {optionsError && (
                    <p className="admin-error" role="alert">
                        {optionsError}
                    </p>
                )}

                <div className="admin-form-grid">
                    <label>
                        Customer

                        <select
                            value={customerId}
                            disabled={loading || detailLoading}
                            onChange={e =>
                                setCustomerId(e.target.value)
                            }
                        >
                            <option value="">
                                All Customers
                            </option>

                            {customers.map(customer => (
                                <option
                                    key={customer.id}
                                    value={customer.id}
                                >
                                    {customer.firstName}{' '}
                                    {customer.lastName}
                                    {' - '}
                                    {customer.email}
                                </option>
                            ))}
                        </select>
                    </label>

                    <label>
                        Product

                        <select
                            value={productId}
                            disabled={loading || detailLoading}
                            onChange={e =>
                                setProductId(e.target.value)
                            }
                        >
                            <option value="">
                                All Products
                            </option>

                            {products.map(product => (
                                <option
                                    key={product.id}
                                    value={product.id}
                                >
                                    {product.name}
                                    {' - '}
                                    {product.sku}
                                </option>
                            ))}
                        </select>
                    </label>

                    <label>
                        Start Date

                        <input
                            type="date"
                            value={startDate}
                            disabled={loading || detailLoading}
                            onChange={e =>
                                setStartDate(e.target.value)
                            }
                        />
                    </label>

                    <label>
                        End Date

                        <input
                            type="date"
                            value={endDate}
                            disabled={loading || detailLoading}
                            onChange={e =>
                                setEndDate(e.target.value)
                            }
                        />
                    </label>
                </div>

                <div className="admin-form-actions">
                    <button
                        type="submit"
                        disabled={loading || detailLoading}
                    >
                        Apply Filters
                    </button>

                    <button
                        type="button"
                        className="admin-secondary-button"
                        disabled={loading || detailLoading}
                        onClick={handleReset}
                    >
                        Reset Filters
                    </button>
                </div>
            </form>

            {loading && <p>Loading sales records...</p>}

            {error && (
                <p className="admin-error" role="alert">
                    {error}
                </p>
            )}

            {!loading && !error && (
                <>
                    <p className="admin-result-count">
                        Total orders: {orders.length}
                    </p>

                    <div className="admin-table-wrapper">
                        <table>
                            <thead>
                            <tr>
                                <th>Order Number</th>
                                <th>Customer</th>
                                <th>Email</th>
                                <th>Total Amount</th>
                                <th>Order Status</th>
                                <th>Payment Status</th>
                                <th>Order Date</th>
                                <th>Actions</th>
                            </tr>
                            </thead>

                            <tbody>
                            {orders.map(order => (
                                <tr key={order.id}>
                                    <td>
                                        {order.orderNumber}
                                    </td>

                                    <td>
                                        {order.customerName}
                                    </td>

                                    <td>
                                        {order.customerEmail}
                                    </td>

                                    <td>
                                        ${order.totalAmount.toFixed(2)}
                                    </td>

                                    <td>
                                        {order.orderStatus}
                                    </td>

                                    <td>
                                        {order.paymentStatus}
                                    </td>

                                    <td>
                                        {formatDate(order.createdAt)}
                                    </td>

                                    <td>
                                        <button
                                            type="button"
                                            className="admin-small-button"
                                            disabled={detailLoading}
                                            onClick={() =>
                                                void handleViewDetails(
                                                    order.id
                                                )
                                            }
                                        >
                                            View Details
                                        </button>
                                    </td>
                                </tr>
                            ))}

                            {orders.length === 0 && (
                                <tr>
                                    <td colSpan={8}>
                                        No sales records found.
                                    </td>
                                </tr>
                            )}
                            </tbody>
                        </table>
                    </div>
                </>
            )}

            {detailLoading && (
                <p>Loading order details...</p>
            )}

            {detailError && (
                <p className="admin-error" role="alert">
                    {detailError}
                </p>
            )}

            {selectedOrder && (
                <div className="admin-form">
                    <h3>Order Details</h3>

                    <div className="admin-detail-grid">
                        <p>
                            <strong>Order Number: </strong>
                            {selectedOrder.orderNumber}
                        </p>

                        <p>
                            <strong>Customer: </strong>
                            {selectedOrder.customerName}
                        </p>

                        <p>
                            <strong>Email: </strong>
                            {selectedOrder.customerEmail}
                        </p>

                        <p>
                            <strong>Order Date: </strong>
                            {formatDate(selectedOrder.createdAt)}
                        </p>

                        <p>
                            <strong>Order Status: </strong>
                            {selectedOrder.orderStatus}
                        </p>

                        <p>
                            <strong>Payment Status: </strong>
                            {selectedOrder.paymentStatus}
                        </p>
                    </div>

                    <h3>Order Items</h3>

                    <div className="admin-table-wrapper">
                        <table>
                            <thead>
                            <tr>
                                <th>Product</th>
                                <th>Unit Price</th>
                                <th>Quantity</th>
                                <th>Line Total</th>
                            </tr>
                            </thead>

                            <tbody>
                            {selectedOrder.items.map(item => (
                                <tr key={item.id}>
                                    <td>
                                        {item.productName}
                                    </td>

                                    <td>
                                        ${item.unitPrice.toFixed(2)}
                                    </td>

                                    <td>
                                        {item.quantity}
                                    </td>

                                    <td>
                                        ${item.lineTotal.toFixed(2)}
                                    </td>
                                </tr>
                            ))}

                            {selectedOrder.items.length === 0 && (
                                <tr>
                                    <td colSpan={4}>
                                        No order items found.
                                    </td>
                                </tr>
                            )}
                            </tbody>
                        </table>
                    </div>

                    <div className="admin-order-summary">
                        <p>
                            <strong>Total Amount: </strong>
                            ${selectedOrder.totalAmount.toFixed(2)}
                        </p>
                    </div>

                    <div className="admin-form-actions">
                        <button
                            type="button"
                            className="admin-secondary-button"
                            onClick={() => setSelectedOrder(null)}
                        >
                            Close Details
                        </button>
                    </div>
                </div>
            )}
        </section>
    )
}