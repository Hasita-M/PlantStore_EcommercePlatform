import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { getCategories } from '../services/adminApi'
import type {
    Category,
    ProductRequest
} from '../services/adminApi'

interface Props {
    initialProduct?: ProductRequest
    onSubmit: (product: ProductRequest) => Promise<void>
    onCancel: () => void
}

export default function ProductForm({
                                        initialProduct,
                                        onSubmit,
                                        onCancel
                                    }: Props) {

    const [categories, setCategories] = useState<Category[]>([])
    const [loading, setLoading] = useState(true)
    const [saving, setSaving] = useState(false)
    const [error, setError] = useState('')

    const [form, setForm] = useState<ProductRequest>(
        initialProduct ?? {
            categoryId: 0,
            sku: '',
            name: '',
            brand: '',
            description: '',
            price: 0,
            stockQuantity: 0,
            imageUrl: '',
            active: true
        }
    )

    useEffect(() => {
        getCategories()
            .then(setCategories)
            .catch(err => setError(err.message))
            .finally(() => setLoading(false))
    }, [])

    function updateField<K extends keyof ProductRequest>(
        field: K,
        value: ProductRequest[K]
    ) {
        setForm(previous => ({
            ...previous,
            [field]: value
        }))
    }

    async function handleSubmit(e: FormEvent<HTMLFormElement>) {
        e.preventDefault()
        setError('')
        setSaving(true)

        try {
            await onSubmit(form)
        } catch (err) {
            setError(
                err instanceof Error
                    ? err.message
                    : 'Unable to save product.'
            )
        } finally {
            setSaving(false)
        }
    }

    return (
        <form
            className="admin-form"
            onSubmit={handleSubmit}
        >
            <h3>
                {initialProduct ? 'Edit Product' : 'Add Product'}
            </h3>

            {error && (
                <p className="admin-error" role="alert">
                    {error}
                </p>
            )}

            <div className="admin-form-grid">

                <label>
                    Category
                    <select
                        required
                        value={form.categoryId || ''}
                        disabled={loading}
                        onChange={e =>
                            updateField(
                                'categoryId',
                                Number(e.target.value)
                            )
                        }
                    >
                        <option value="">
                            Select category
                        </option>

                        {categories.map(category => (
                            <option
                                key={category.id}
                                value={category.id}
                            >
                                {category.name}
                            </option>
                        ))}
                    </select>
                </label>

                <label>
                    SKU
                    <input
                        required
                        maxLength={50}
                        value={form.sku}
                        onChange={e =>
                            updateField('sku', e.target.value)
                        }
                    />
                </label>

                <label>
                    Product Name
                    <input
                        required
                        maxLength={200}
                        value={form.name}
                        onChange={e =>
                            updateField('name', e.target.value)
                        }
                    />
                </label>

                <label>
                    Brand
                    <input
                        required
                        maxLength={100}
                        value={form.brand}
                        onChange={e =>
                            updateField('brand', e.target.value)
                        }
                    />
                </label>

                <label>
                    Price ($)
                    <input
                        required
                        type="number"
                        min="0"
                        max="99999999.99"
                        step="0.01"
                        value={form.price}
                        onChange={e =>
                            updateField(
                                'price',
                                e.target.valueAsNumber
                            )
                        }
                    />
                </label>

                <label>
                    Stock Quantity
                    <input
                        required
                        type="number"
                        min="0"
                        max="2147483647"
                        step="1"
                        value={form.stockQuantity}
                        onChange={e =>
                            updateField(
                                'stockQuantity',
                                e.target.valueAsNumber
                            )
                        }
                    />
                </label>

                <label className="admin-full-width">
                    Image URL
                    <input
                        required
                        maxLength={500}
                        value={form.imageUrl}
                        onChange={e =>
                            updateField('imageUrl', e.target.value)
                        }
                    />
                </label>

                <label className="admin-full-width">
                    Description
                    <textarea
                        required
                        rows={4}
                        value={form.description}
                        onChange={e =>
                            updateField(
                                'description',
                                e.target.value
                            )
                        }
                    />
                </label>

                <label className="admin-checkbox">
                    <input
                        type="checkbox"
                        checked={form.active}
                        onChange={e =>
                            updateField('active', e.target.checked)
                        }
                    />
                    Active Product
                </label>

            </div>

            <div className="admin-form-actions">
                <button
                    type="submit"
                    disabled={
                        saving ||
                        loading ||
                        categories.length === 0
                    }
                >
                    {saving ? 'Saving...' : 'Save Product'}
                </button>

                <button
                    type="button"
                    className="admin-secondary-button"
                    disabled={saving}
                    onClick={onCancel}
                >
                    Cancel
                </button>
            </div>
        </form>
    )
}