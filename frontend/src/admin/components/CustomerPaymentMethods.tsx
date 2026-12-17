import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'

import {
    getCustomerPaymentMethods,
    updateCustomerPaymentMethod
} from '../services/adminApi'

import type {
    AdminPaymentMethod,
    PaymentMethodUpdateRequest
} from '../services/adminApi'

interface Props {
    customerId: number
}

export default function CustomerPaymentMethods({
                                                   customerId
                                               }: Props) {
    const [paymentMethods, setPaymentMethods] =
        useState<AdminPaymentMethod[]>([])

    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [success, setSuccess] = useState('')

    const [editingPayment, setEditingPayment] =
        useState<AdminPaymentMethod | null>(null)

    const [saving, setSaving] = useState(false)
    const [formError, setFormError] = useState('')

    const [form, setForm] =
        useState<PaymentMethodUpdateRequest>({
            cardholderName: '',
            cardType: '',
            cardLastFour: '',
            expiryMonth: 1,
            expiryYear: new Date().getFullYear()
        })

    useEffect(() => {
        let cancelled = false

        async function initializePaymentMethods() {
            try {
                const data =
                    await getCustomerPaymentMethods(customerId)

                if (!cancelled) {
                    setPaymentMethods(data)
                }
            } catch (err) {
                if (!cancelled) {
                    setError(
                        err instanceof Error
                            ? err.message
                            : 'Unable to load payment methods.'
                    )
                }
            } finally {
                if (!cancelled) {
                    setLoading(false)
                }
            }
        }

        void initializePaymentMethods()

        return () => {
            cancelled = true
        }
    }, [customerId])

    function openEdit(payment: AdminPaymentMethod) {
        setEditingPayment(payment)
        setFormError('')
        setSuccess('')

        setForm({
            cardholderName: payment.cardholderName,
            cardType: payment.cardType,
            cardLastFour: payment.cardLastFour,
            expiryMonth: payment.expiryMonth,
            expiryYear: payment.expiryYear
        })
    }

    function closeEdit() {
        setEditingPayment(null)
        setFormError('')
    }

    function updateField<
        K extends keyof PaymentMethodUpdateRequest
    >(
        field: K,
        value: PaymentMethodUpdateRequest[K]
    ) {
        setForm(previous => ({
            ...previous,
            [field]: value
        }))
    }

    async function handleSave(
        e: FormEvent<HTMLFormElement>
    ) {
        e.preventDefault()

        if (!editingPayment || saving) return

        setFormError('')
        setSuccess('')

        if (!/^\d{4}$/.test(form.cardLastFour)) {
            setFormError(
                'Please enter exactly four digits.'
            )
            return
        }

        const now = new Date()

        if (
            !Number.isInteger(form.expiryMonth) ||
            form.expiryMonth < 1 ||
            form.expiryMonth > 12 ||
            !Number.isInteger(form.expiryYear) ||
            form.expiryYear > 2100 ||
            form.expiryYear < now.getFullYear() ||
            (
                form.expiryYear === now.getFullYear() &&
                form.expiryMonth < now.getMonth() + 1
            )
        ) {
            setFormError('Invalid card expiry date.')
            return
        }

        setSaving(true)

        try {
            const updatedPayment =
                await updateCustomerPaymentMethod(
                    customerId,
                    editingPayment.id,
                    {
                        cardholderName:
                            form.cardholderName.trim(),
                        cardType:
                            form.cardType.trim(),
                        cardLastFour:
                        form.cardLastFour,
                        expiryMonth:
                        form.expiryMonth,
                        expiryYear:
                        form.expiryYear
                    }
                )

            setPaymentMethods(previous =>
                previous.map(payment =>
                    payment.id === updatedPayment.id
                        ? updatedPayment
                        : payment
                )
            )

            closeEdit()

            setSuccess(
                'Payment method updated successfully.'
            )
        } catch (err) {
            setFormError(
                err instanceof Error
                    ? err.message
                    : 'Unable to update payment method.'
            )
        } finally {
            setSaving(false)
        }
    }

    return (
        <div>
            <h3>Payment Methods</h3>

            <p>
                Mock payment information only.
                No real card numbers or CVV are stored here.
            </p>

            {loading && (
                <p>Loading payment methods...</p>
            )}

            {error && (
                <p className="admin-error" role="alert">
                    {error}
                </p>
            )}

            {success && (
                <p className="admin-success" role="status">
                    {success}
                </p>
            )}

            {!loading &&
                !error &&
                paymentMethods.length === 0 && (
                    <p>No payment methods found.</p>
                )}

            {!loading &&
                !error &&
                paymentMethods.length > 0 && (
                    <div className="admin-table-wrapper">
                        <table>
                            <thead>
                            <tr>
                                <th>Cardholder</th>
                                <th>Card Type</th>
                                <th>Card Number</th>
                                <th>Expiry Date</th>
                                <th>Default</th>
                                <th>Actions</th>
                            </tr>
                            </thead>

                            <tbody>
                            {paymentMethods.map(payment => (
                                <tr key={payment.id}>
                                    <td>
                                        {payment.cardholderName}
                                    </td>

                                    <td>
                                        {payment.cardType}
                                    </td>

                                    <td>
                                        **** {payment.cardLastFour}
                                    </td>

                                    <td>
                                        {String(
                                            payment.expiryMonth
                                        ).padStart(2, '0')}
                                        /
                                        {payment.expiryYear}
                                    </td>

                                    <td>
                                        {payment.isDefault
                                            ? 'Yes'
                                            : 'No'}
                                    </td>

                                    <td>
                                        <button
                                            type="button"
                                            className="admin-small-button"
                                            disabled={
                                                editingPayment !== null ||
                                                saving
                                            }
                                            onClick={() =>
                                                openEdit(payment)
                                            }
                                        >
                                            Edit Card
                                        </button>
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    </div>
                )}

            {editingPayment && (
                <form
                    className="admin-form"
                    onSubmit={handleSave}
                >
                    <h3>Edit Payment Method</h3>

                    {formError && (
                        <p className="admin-error" role="alert">
                            {formError}
                        </p>
                    )}

                    <div className="admin-form-grid">
                        <label>
                            Cardholder Name

                            <input
                                required
                                maxLength={200}
                                disabled={saving}
                                value={form.cardholderName}
                                onChange={e =>
                                    updateField(
                                        'cardholderName',
                                        e.target.value
                                    )
                                }
                            />
                        </label>

                        <label>
                            Card Type

                            <input
                                required
                                maxLength={30}
                                disabled={saving}
                                value={form.cardType}
                                onChange={e =>
                                    updateField(
                                        'cardType',
                                        e.target.value
                                    )
                                }
                            />
                        </label>

                        <label>
                            Last Four Digits

                            <input
                                required
                                inputMode="numeric"
                                pattern="[0-9]{4}"
                                maxLength={4}
                                disabled={saving}
                                value={form.cardLastFour}
                                onChange={e =>
                                    updateField(
                                        'cardLastFour',
                                        e.target.value
                                    )
                                }
                            />
                        </label>

                        <label>
                            Expiry Month

                            <select
                                disabled={saving}
                                value={form.expiryMonth}
                                onChange={e =>
                                    updateField(
                                        'expiryMonth',
                                        Number(e.target.value)
                                    )
                                }
                            >
                                {Array.from(
                                    { length: 12 },
                                    (_, index) => index + 1
                                ).map(month => (
                                    <option
                                        key={month}
                                        value={month}
                                    >
                                        {String(month).padStart(2, '0')}
                                    </option>
                                ))}
                            </select>
                        </label>

                        <label>
                            Expiry Year

                            <input
                                required
                                type="number"
                                min={new Date().getFullYear()}
                                max={2100}
                                disabled={saving}
                                value={form.expiryYear || ''}
                                onChange={e =>
                                    updateField(
                                        'expiryYear',
                                        Number(e.target.value)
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
                                : 'Save Card'}
                        </button>

                        <button
                            type="button"
                            className="admin-secondary-button"
                            disabled={saving}
                            onClick={closeEdit}
                        >
                            Cancel
                        </button>
                    </div>
                </form>
            )}
        </div>
    )
}