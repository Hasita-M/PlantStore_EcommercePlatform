import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import {
    getProducts,
    createProduct,
    updateProduct,
    updateStock
} from '../services/adminApi'
import type {
    Product,
    ProductRequest
} from '../services/adminApi'
import ProductForm from '../components/ProductForm'

export default function Inventory() {
    const [products, setProducts] = useState<Product[]>([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [search, setSearch] = useState('')
    const [success, setSuccess] = useState('')

    const [showAddForm, setShowAddForm] = useState(false)

    const [editingProduct, setEditingProduct] =
        useState<Product | null>(null)

    const [stockProduct, setStockProduct] =
        useState<Product | null>(null)

    const [stockQuantity, setStockQuantity] = useState('')
    const [stockSaving, setStockSaving] = useState(false)
    const [stockError, setStockError] = useState('')

    const formOpen =
        showAddForm ||
        editingProduct !== null ||
        stockProduct !== null

    async function loadProducts() {
        setLoading(true)
        setError('')

        try {
            const data = await getProducts()
            setProducts(data)
        } catch (err) {
            setError(
                err instanceof Error
                    ? err.message
                    : 'Unable to load products.'
            )
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {
        let cancelled = false

        async function initializeProducts() {
            try {
                const data = await getProducts()

                if (!cancelled) {
                    setProducts(data)
                }
            } catch (err) {
                if (!cancelled) {
                    setError(
                        err instanceof Error
                            ? err.message
                            : 'Unable to load products.'
                    )
                }
            } finally {
                if (!cancelled) {
                    setLoading(false)
                }
            }
        }

        void initializeProducts()

        return () => {
            cancelled = true
        }
    }, [])

    const filteredProducts = products.filter(product => {
        const keyword = search.trim().toLowerCase()

        return (
            product.name.toLowerCase().includes(keyword) ||
            product.sku.toLowerCase().includes(keyword) ||
            product.brand.toLowerCase().includes(keyword) ||
            product.categoryName.toLowerCase().includes(keyword)
        )
    })

    async function handleAddProduct(product: ProductRequest) {
        await createProduct(product)

        setShowAddForm(false)
        setSearch('')
        setSuccess('Product added successfully.')

        await loadProducts()
    }

    async function handleEditProduct(product: ProductRequest) {
        if (!editingProduct) return

        await updateProduct(editingProduct.id, product)

        setEditingProduct(null)
        setSearch('')
        setSuccess('Product updated successfully.')

        await loadProducts()
    }

    function openAddForm() {
        setSuccess('')
        setShowAddForm(true)
    }

    function openEditForm(product: Product) {
        setSuccess('')
        setEditingProduct(product)
    }

    function openStockForm(product: Product) {
        setSuccess('')
        setStockError('')
        setStockProduct(product)
        setStockQuantity(String(product.stockQuantity))
    }

    async function handleUpdateStock(
        e: FormEvent<HTMLFormElement>
    ) {
        e.preventDefault()

        if (!stockProduct || stockSaving) return

        const quantity = Number(stockQuantity)

        if (
            stockQuantity.trim() === '' ||
            !Number.isInteger(quantity) ||
            quantity < 0 ||
            quantity > 2147483647
        ) {
            setStockError(
                'Please enter a valid non-negative whole number.'
            )
            return
        }

        setStockSaving(true)
        setStockError('')

        try {
            await updateStock(stockProduct.id, quantity)

            setStockProduct(null)
            setSuccess('Stock updated successfully.')

            await loadProducts()
        } catch (err) {
            setStockError(
                err instanceof Error
                    ? err.message
                    : 'Unable to update stock.'
            )
        } finally {
            setStockSaving(false)
        }
    }

    return (
        <section>
            <h2>Inventory Management</h2>

            <div className="admin-toolbar">
                <input
                    type="search"
                    placeholder="Search products..."
                    aria-label="Search products"
                    value={search}
                    onChange={e => setSearch(e.target.value)}
                />

                <button
                    onClick={loadProducts}
                    disabled={loading || formOpen}
                >
                    Refresh
                </button>

                <button
                    onClick={openAddForm}
                    disabled={formOpen || loading}
                >
                    + Add Product
                </button>
            </div>

            {success && (
                <p className="admin-success" role="status">
                    {success}
                </p>
            )}

            {showAddForm && (
                <ProductForm
                    onSubmit={handleAddProduct}
                    onCancel={() => setShowAddForm(false)}
                />
            )}

            {editingProduct && (
                <ProductForm
                    key={editingProduct.id}
                    initialProduct={{
                        categoryId: editingProduct.categoryId,
                        sku: editingProduct.sku,
                        name: editingProduct.name,
                        brand: editingProduct.brand,
                        description: editingProduct.description,
                        price: editingProduct.price,
                        stockQuantity: editingProduct.stockQuantity,
                        imageUrl: editingProduct.imageUrl,
                        active: editingProduct.active
                    }}
                    onSubmit={handleEditProduct}
                    onCancel={() => setEditingProduct(null)}
                />
            )}

            {stockProduct && (
                <form
                    className="admin-form"
                    onSubmit={handleUpdateStock}
                >
                    <h3>Update Stock</h3>

                    {stockError && (
                        <p className="admin-error" role="alert">
                            {stockError}
                        </p>
                    )}

                    <p>
                        <strong>Product: </strong>
                        {stockProduct.name}
                    </p>

                    <p>
                        <strong>SKU: </strong>
                        {stockProduct.sku}
                    </p>

                    <p>
                        <strong>Current Stock: </strong>
                        {stockProduct.stockQuantity}
                    </p>

                    <div className="admin-stock-field">
                        <label>
                            New Stock Quantity

                            <input
                                type="number"
                                required
                                min="0"
                                max="2147483647"
                                step="1"
                                value={stockQuantity}
                                disabled={stockSaving}
                                onChange={e =>
                                    setStockQuantity(e.target.value)
                                }
                            />
                        </label>
                    </div>

                    <div className="admin-form-actions">
                        <button
                            type="submit"
                            disabled={stockSaving}
                        >
                            {stockSaving
                                ? 'Saving...'
                                : 'Save Stock'}
                        </button>

                        <button
                            type="button"
                            className="admin-secondary-button"
                            disabled={stockSaving}
                            onClick={() => setStockProduct(null)}
                        >
                            Cancel
                        </button>
                    </div>
                </form>
            )}

            {loading && <p>Loading products...</p>}

            {error && (
                <p className="admin-error" role="alert">
                    {error}
                </p>
            )}

            {!loading && !error && (
                <>
                    <p className="admin-result-count">
                        Total products: {filteredProducts.length}
                    </p>

                    <div className="admin-table-wrapper">
                        <table>
                            <thead>
                            <tr>
                                <th>ID</th>
                                <th>SKU</th>
                                <th>Product Name</th>
                                <th>Category</th>
                                <th>Brand</th>
                                <th>Price</th>
                                <th>Stock</th>
                                <th>Status</th>
                                <th>Actions</th>
                            </tr>
                            </thead>

                            <tbody>
                            {filteredProducts.map(product => (
                                <tr key={product.id}>
                                    <td>{product.id}</td>
                                    <td>{product.sku}</td>
                                    <td>{product.name}</td>
                                    <td>{product.categoryName}</td>
                                    <td>{product.brand}</td>
                                    <td>
                                        ${product.price.toFixed(2)}
                                    </td>
                                    <td>{product.stockQuantity}</td>
                                    <td>
                                        {product.active
                                            ? 'Active'
                                            : 'Inactive'}
                                    </td>

                                    <td>
                                        <div className="admin-row-actions">
                                            <button
                                                className="admin-small-button"
                                                disabled={formOpen}
                                                onClick={() =>
                                                    openEditForm(product)
                                                }
                                            >
                                                Edit
                                            </button>

                                            <button
                                                className="admin-small-button"
                                                disabled={formOpen}
                                                onClick={() =>
                                                    openStockForm(product)
                                                }
                                            >
                                                Update Stock
                                            </button>
                                        </div>
                                    </td>
                                </tr>
                            ))}

                            {filteredProducts.length === 0 && (
                                <tr>
                                    <td colSpan={9}>
                                        No products found.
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