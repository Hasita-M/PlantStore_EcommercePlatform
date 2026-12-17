import { useEffect, useState } from 'react'
import CustomerPaymentMethods from '../components/CustomerPaymentMethods'
import CustomerAddresses from '../components/CustomerAddresses'
import type { FormEvent } from 'react'
import {
    getCustomers,
    getCustomer,
    updateCustomer,
    getOrders
} from '../services/adminApi'
import type {
    Customer,
    CustomerUpdateRequest,
    Order
} from '../services/adminApi'

export default function Customers() {
    const [customers, setCustomers] = useState<Customer[]>([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [search, setSearch] = useState('')
    const [success, setSuccess] = useState('')

    const [selectedCustomer, setSelectedCustomer] =
        useState<Customer | null>(null)

    const [purchaseHistory, setPurchaseHistory] =
        useState<Order[]>([])

    const [historyLoading, setHistoryLoading] = useState(false)
    const [historyError, setHistoryError] = useState('')
    const [showHistory, setShowHistory] = useState(false)

    const [editing, setEditing] = useState(false)
    const [detailLoading, setDetailLoading] = useState(false)
    const [saving, setSaving] = useState(false)
    const [formError, setFormError] = useState('')

    const [form, setForm] = useState<CustomerUpdateRequest>({
        firstName: '',
        lastName: '',
        email: '',
        phone: ''
    })

    async function loadCustomers() {
        setLoading(true)
        setError('')

        try {
            const data = await getCustomers()
            setCustomers(data)
        } catch (err) {
            setError(
                err instanceof Error
                    ? err.message
                    : 'Unable to load customers.'
            )
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {
        let cancelled = false

        async function initializeCustomers() {
            try {
                const data = await getCustomers()

                if (!cancelled) {
                    setCustomers(data)
                }
            } catch (err) {
                if (!cancelled) {
                    setError(
                        err instanceof Error
                            ? err.message
                            : 'Unable to load customers.'
                    )
                }
            } finally {
                if (!cancelled) {
                    setLoading(false)
                }
            }
        }

        void initializeCustomers()

        return () => {
            cancelled = true
        }
    }, [])

    const filteredCustomers = customers.filter(customer => {
        const keyword = search.trim().toLowerCase()

        const fullName =
            `${customer.firstName} ${customer.lastName}`

        return (
            String(customer.id).includes(keyword) ||
            fullName.toLowerCase().includes(keyword) ||
            customer.email.toLowerCase().includes(keyword) ||
            (customer.phone ?? '').includes(keyword)
        )
    })

    function formatDate(value: string | null | undefined) {
        if (!value) return '—'

        return new Date(value).toLocaleString('en-CA')
    }

    async function openCustomer(id: number, editMode: boolean) {
        setError('')
        setFormError('')
        setSuccess('')
        setDetailLoading(true)

        setShowHistory(false)
        setPurchaseHistory([])
        setHistoryError('')

        try {
            const customer = await getCustomer(id)

            setSelectedCustomer(customer)
            setEditing(editMode)

            setForm({
                firstName: customer.firstName,
                lastName: customer.lastName,
                email: customer.email,
                phone: customer.phone ?? ''
            })
        } catch (err) {
            setError(
                err instanceof Error
                    ? err.message
                    : 'Unable to load customer details.'
            )
        } finally {
            setDetailLoading(false)
        }
    }

    async function openPurchaseHistory() {
        if (!selectedCustomer || historyLoading) return

        setShowHistory(true)
        setHistoryLoading(true)
        setHistoryError('')
        setPurchaseHistory([])

        try {
            const orders = await getOrders({
                customerId: selectedCustomer.id
            })

            setPurchaseHistory(orders)
        } catch (err) {
            setHistoryError(
                err instanceof Error
                    ? err.message
                    : 'Unable to load purchase history.'
            )
        } finally {
            setHistoryLoading(false)
        }
    }

    function closeCustomer() {
        setShowHistory(false)
        setPurchaseHistory([])
        setHistoryError('')
        setSelectedCustomer(null)
        setEditing(false)
        setFormError('')
    }

    function updateField<K extends keyof CustomerUpdateRequest>(
        field: K,
        value: CustomerUpdateRequest[K]
    ) {
        setForm(previous => ({
            ...previous,
            [field]: value
        }))
    }

    async function handleSave(e: FormEvent<HTMLFormElement>) {
        e.preventDefault()

        if (!selectedCustomer || saving) return

        setSaving(true)
        setFormError('')

        try {
            await updateCustomer(selectedCustomer.id, {
                firstName: form.firstName.trim(),
                lastName: form.lastName.trim(),
                email: form.email.trim(),
                phone: form.phone?.trim() || null
            })

            closeCustomer()
            setSearch('')
            setSuccess('Customer updated successfully.')

            await loadCustomers()
        } catch (err) {
            setFormError(
                err instanceof Error
                    ? err.message
                    : 'Unable to update customer.'
            )
        } finally {
            setSaving(false)
        }
    }

    const actionDisabled =
        selectedCustomer !== null ||
        detailLoading ||
        historyLoading ||
        saving ||
        loading

    return (
        <section>
            <h2>Customer Management</h2>

            <div className="admin-toolbar">
                <input
                    type="search"
                    placeholder="Search customers..."
                    aria-label="Search customers"
                    value={search}
                    onChange={e => setSearch(e.target.value)}
                />

                <button
                    onClick={loadCustomers}
                    disabled={actionDisabled}
                >
                    Refresh
                </button>
            </div>

            {success && (
                <p className="admin-success" role="status">
                    {success}
                </p>
            )}

            {error && (
                <p className="admin-error" role="alert">
                    {error}
                </p>
            )}

            {detailLoading && (
                <p>Loading customer details...</p>
            )}

            {selectedCustomer && !editing && (
                <div className="admin-form">
                    <h3>Customer Details</h3>

                    <div className="admin-detail-grid">
                        <p>
                            <strong>Customer ID:</strong>{' '}
                            {selectedCustomer.id}
                        </p>

                        <p>
                            <strong>First Name:</strong>{' '}
                            {selectedCustomer.firstName}
                        </p>

                        <p>
                            <strong>Last Name:</strong>{' '}
                            {selectedCustomer.lastName}
                        </p>

                        <p>
                            <strong>Email:</strong>{' '}
                            {selectedCustomer.email}
                        </p>

                        <p>
                            <strong>Phone:</strong>{' '}
                            {selectedCustomer.phone || '—'}
                        </p>

                        <p>
                            <strong>Role:</strong>{' '}
                            {selectedCustomer.role}
                        </p>

                        <p>
                            <strong>Registered:</strong>{' '}
                            {formatDate(selectedCustomer.createdAt)}
                        </p>

                        <p>
                            <strong>Last Updated:</strong>{' '}
                            {formatDate(selectedCustomer.updatedAt)}
                        </p>
                    </div>

                    <div className="admin-form-actions">
                        <button
                            disabled={historyLoading}
                            onClick={() => setEditing(true)}
                        >
                            Edit Customer
                        </button>

                        <button
                            type="button"
                            disabled={historyLoading}
                            onClick={() => void openPurchaseHistory()}
                        >
                            Purchase History
                        </button>

                        <button
                            className="admin-secondary-button"
                            disabled={historyLoading}
                            onClick={closeCustomer}
                        >
                            Close
                        </button>
                    </div>
                    <CustomerAddresses
                        key={`address-${selectedCustomer.id}`}
                        customerId={selectedCustomer.id}
                    />

                    <CustomerPaymentMethods
                        key={`payment-${selectedCustomer.id}`}
                        customerId={selectedCustomer.id}
                    />
                    {showHistory && (
                        <div>
                            <h3>Purchase History</h3>

                            {historyLoading && (
                                <p>Loading purchase history...</p>
                            )}

                            {historyError && (
                                <p
                                    className="admin-error"
                                    role="alert"
                                >
                                    {historyError}
                                </p>
                            )}

                            {!historyLoading && !historyError && (
                                <div className="admin-table-wrapper">
                                    <table>
                                        <thead>
                                        <tr>
                                            <th>Order Number</th>
                                            <th>Order Date</th>
                                            <th>Total Amount</th>
                                            <th>Order Status</th>
                                            <th>Payment Status</th>
                                        </tr>
                                        </thead>

                                        <tbody>
                                        {purchaseHistory.map(order => (
                                            <tr key={order.id}>
                                                <td>
                                                    {order.orderNumber}
                                                </td>

                                                <td>
                                                    {formatDate(order.createdAt)}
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
                                            </tr>
                                        ))}

                                        {purchaseHistory.length === 0 && (
                                            <tr>
                                                <td colSpan={5}>
                                                    No purchase history found.
                                                </td>
                                            </tr>
                                        )}
                                        </tbody>
                                    </table>
                                </div>
                            )}
                        </div>
                    )}
                </div>
            )}

            {selectedCustomer && editing && (
                <form
                    className="admin-form"
                    onSubmit={handleSave}
                >
                    <h3>Edit Customer</h3>

                    {formError && (
                        <p className="admin-error" role="alert">
                            {formError}
                        </p>
                    )}

                    <div className="admin-form-grid">
                        <label>
                            First Name

                            <input
                                required
                                maxLength={100}
                                disabled={saving}
                                value={form.firstName}
                                onChange={e =>
                                    updateField(
                                        'firstName',
                                        e.target.value
                                    )
                                }
                            />
                        </label>

                        <label>
                            Last Name

                            <input
                                required
                                maxLength={100}
                                disabled={saving}
                                value={form.lastName}
                                onChange={e =>
                                    updateField(
                                        'lastName',
                                        e.target.value
                                    )
                                }
                            />
                        </label>

                        <label>
                            Email

                            <input
                                required
                                type="email"
                                maxLength={255}
                                disabled={saving}
                                value={form.email}
                                onChange={e =>
                                    updateField(
                                        'email',
                                        e.target.value
                                    )
                                }
                            />
                        </label>

                        <label>
                            Phone

                            <input
                                type="tel"
                                maxLength={30}
                                disabled={saving}
                                value={form.phone ?? ''}
                                onChange={e =>
                                    updateField(
                                        'phone',
                                        e.target.value
                                    )
                                }
                            />
                        </label>
                    </div>

                    <div className="admin-form-actions">
                        <button
                            type="submit"
                            disabled={saving}
                        >
                            {saving
                                ? 'Saving...'
                                : 'Save Customer'}
                        </button>

                        <button
                            type="button"
                            className="admin-secondary-button"
                            disabled={saving}
                            onClick={closeCustomer}
                        >
                            Cancel
                        </button>
                    </div>
                </form>
            )}

            {loading && <p>Loading customers...</p>}

            {!loading && (
                <>
                    <p className="admin-result-count">
                        Total customers: {filteredCustomers.length}
                    </p>

                    <div className="admin-table-wrapper">
                        <table>
                            <thead>
                            <tr>
                                <th>ID</th>
                                <th>First Name</th>
                                <th>Last Name</th>
                                <th>Email</th>
                                <th>Phone</th>
                                <th>Role</th>
                                <th>Registered Date</th>
                                <th>Actions</th>
                            </tr>
                            </thead>

                            <tbody>
                            {filteredCustomers.map(customer => (
                                <tr key={customer.id}>
                                    <td>{customer.id}</td>

                                    <td>{customer.firstName}</td>

                                    <td>{customer.lastName}</td>

                                    <td>{customer.email}</td>

                                    <td>{customer.phone || '—'}</td>

                                    <td>{customer.role}</td>

                                    <td>
                                        {formatDate(customer.createdAt)}
                                    </td>

                                    <td>
                                        <div className="admin-row-actions">
                                            <button
                                                className="admin-small-button"
                                                disabled={actionDisabled}
                                                onClick={() =>
                                                    openCustomer(
                                                        customer.id,
                                                        false
                                                    )
                                                }
                                            >
                                                View
                                            </button>

                                            <button
                                                className="admin-small-button"
                                                disabled={actionDisabled}
                                                onClick={() =>
                                                    openCustomer(
                                                        customer.id,
                                                        true
                                                    )
                                                }
                                            >
                                                Edit
                                            </button>
                                        </div>
                                    </td>
                                </tr>
                            ))}

                            {filteredCustomers.length === 0 && (
                                <tr>
                                    <td colSpan={8}>
                                        No customers found.
                                    </td>
                                </tr>
                            )}
                            </tbody>
                        </table>
                    </div>
                </>
            )}
        </section>
    )
}