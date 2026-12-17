import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'

import {
    getCustomerAddresses,
    updateCustomerAddress
} from '../services/adminApi'

import type {
    AdminAddress,
    AddressUpdateRequest
} from '../services/adminApi'

interface Props {
    customerId: number
}

export default function CustomerAddresses({ customerId }: Props) {
    const [addresses, setAddresses] = useState<AdminAddress[]>([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [success, setSuccess] = useState('')

    const [editingAddress, setEditingAddress] =
        useState<AdminAddress | null>(null)

    const [saving, setSaving] = useState(false)
    const [formError, setFormError] = useState('')

    const [form, setForm] = useState<AddressUpdateRequest>({
        recipientName: '',
        street: '',
        apartment: '',
        city: '',
        province: '',
        postalCode: '',
        country: '',
        phone: ''
    })

    useEffect(() => {
        let cancelled = false

        async function initializeAddresses() {
            try {
                const data = await getCustomerAddresses(customerId)

                if (!cancelled) {
                    setAddresses(data)
                }
            } catch (err) {
                if (!cancelled) {
                    setError(
                        err instanceof Error
                            ? err.message
                            : 'Unable to load shipping addresses.'
                    )
                }
            } finally {
                if (!cancelled) {
                    setLoading(false)
                }
            }
        }

        void initializeAddresses()

        return () => {
            cancelled = true
        }
    }, [customerId])

    function openEdit(address: AdminAddress) {
        setEditingAddress(address)
        setFormError('')
        setSuccess('')

        setForm({
            recipientName: address.recipientName,
            street: address.street,
            apartment: address.apartment ?? '',
            city: address.city,
            province: address.province,
            postalCode: address.postalCode,
            country: address.country,
            phone: address.phone ?? ''
        })
    }

    function closeEdit() {
        setEditingAddress(null)
        setFormError('')
    }

    function updateField<K extends keyof AddressUpdateRequest>(
        field: K,
        value: AddressUpdateRequest[K]
    ) {
        setForm(previous => ({
            ...previous,
            [field]: value
        }))
    }

    async function handleSave(e: FormEvent<HTMLFormElement>) {
        e.preventDefault()

        if (!editingAddress || saving) return

        setSaving(true)
        setFormError('')
        setSuccess('')

        try {
            const updatedAddress = await updateCustomerAddress(
                customerId,
                editingAddress.id,
                {
                    recipientName: form.recipientName.trim(),
                    street: form.street.trim(),
                    apartment: form.apartment?.trim() || null,
                    city: form.city.trim(),
                    province: form.province.trim(),
                    postalCode: form.postalCode.trim(),
                    country: form.country.trim(),
                    phone: form.phone?.trim() || null
                }
            )

            setAddresses(previous =>
                previous.map(address =>
                    address.id === updatedAddress.id
                        ? updatedAddress
                        : address
                )
            )

            closeEdit()
            setSuccess('Shipping address updated successfully.')
        } catch (err) {
            setFormError(
                err instanceof Error
                    ? err.message
                    : 'Unable to update shipping address.'
            )
        } finally {
            setSaving(false)
        }
    }

    return (
        <div>
            <h3>Shipping Addresses</h3>

            {loading && (
                <p>Loading shipping addresses...</p>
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

            {!loading && !error && addresses.length === 0 && (
                <p>No shipping addresses found.</p>
            )}

            {!loading && !error && addresses.length > 0 && (
                <div className="admin-table-wrapper">
                    <table>
                        <thead>
                        <tr>
                            <th>Recipient</th>
                            <th>Address</th>
                            <th>Phone</th>
                            <th>Default</th>
                            <th>Actions</th>
                        </tr>
                        </thead>

                        <tbody>
                        {addresses.map(address => (
                            <tr key={address.id}>
                                <td>
                                    {address.recipientName}
                                </td>

                                <td>
                                    {address.street}

                                    {address.apartment && (
                                        <div>
                                            Unit {address.apartment}
                                        </div>
                                    )}

                                    <div>
                                        {address.city},{' '}
                                        {address.province}
                                    </div>

                                    <div>
                                        {address.postalCode},{' '}
                                        {address.country}
                                    </div>
                                </td>

                                <td>
                                    {address.phone || '—'}
                                </td>

                                <td>
                                    {address.isDefault ? 'Yes' : 'No'}
                                </td>

                                <td>
                                    <button
                                        type="button"
                                        className="admin-small-button"
                                        disabled={
                                            editingAddress !== null ||
                                            saving
                                        }
                                        onClick={() => openEdit(address)}
                                    >
                                        Edit Address
                                    </button>
                                </td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                </div>
            )}

            {editingAddress && (
                <form
                    className="admin-form"
                    onSubmit={handleSave}
                >
                    <h3>Edit Shipping Address</h3>

                    {formError && (
                        <p className="admin-error" role="alert">
                            {formError}
                        </p>
                    )}

                    <div className="admin-form-grid">
                        <label>
                            Recipient Name

                            <input
                                required
                                maxLength={200}
                                disabled={saving}
                                value={form.recipientName}
                                onChange={e =>
                                    updateField(
                                        'recipientName',
                                        e.target.value
                                    )
                                }
                            />
                        </label>

                        <label>
                            Street

                            <input
                                required
                                maxLength={255}
                                disabled={saving}
                                value={form.street}
                                onChange={e =>
                                    updateField('street', e.target.value)
                                }
                            />
                        </label>

                        <label>
                            Apartment / Unit

                            <input
                                maxLength={50}
                                disabled={saving}
                                value={form.apartment ?? ''}
                                onChange={e =>
                                    updateField('apartment', e.target.value)
                                }
                            />
                        </label>

                        <label>
                            City

                            <input
                                required
                                maxLength={100}
                                disabled={saving}
                                value={form.city}
                                onChange={e =>
                                    updateField('city', e.target.value)
                                }
                            />
                        </label>

                        <label>
                            Province

                            <input
                                required
                                maxLength={100}
                                disabled={saving}
                                value={form.province}
                                onChange={e =>
                                    updateField('province', e.target.value)
                                }
                            />
                        </label>

                        <label>
                            Postal Code

                            <input
                                required
                                maxLength={20}
                                disabled={saving}
                                value={form.postalCode}
                                onChange={e =>
                                    updateField('postalCode', e.target.value)
                                }
                            />
                        </label>

                        <label>
                            Country

                            <input
                                required
                                maxLength={100}
                                disabled={saving}
                                value={form.country}
                                onChange={e =>
                                    updateField('country', e.target.value)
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
                                    updateField('phone', e.target.value)
                                }
                            />
                        </label>
                    </div>

                    <div className="admin-form-actions">
                        <button
                            type="submit"
                            disabled={saving}
                        >
                            {saving ? 'Saving...' : 'Save Address'}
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