const BASE_URL = '/api/admin'

// Product response from backend
export interface Product {
    id: number
    categoryId: number
    categoryName: string
    sku: string
    name: string
    brand: string
    description: string
    price: number
    stockQuantity: number
    imageUrl: string
    active: boolean
    createdAt: string | null
    updatedAt: string | null
}

// Product create/update request
export interface ProductRequest {
    categoryId: number
    sku: string
    name: string
    brand: string
    description: string
    price: number
    stockQuantity: number
    imageUrl: string
    active: boolean
}

// Category response
export interface Category {
    id: number
    name: string
    description: string | null
}
interface CsrfResponse {
    headerName: string
    parameterName: string
    token: string
}

async function getCsrfToken(): Promise<CsrfResponse> {
    return request<CsrfResponse>('/csrf')
}
// Common API request
async function request<T>(
    endpoint: string,
    options: RequestInit = {}
): Promise<T> {

    const headers = new Headers(options.headers)

    headers.set('Accept', 'application/json')

    if (options.body) {
        headers.set('Content-Type', 'application/json')
    }

    const method = (options.method ?? 'GET').toUpperCase()

    if (!['GET', 'HEAD', 'OPTIONS', 'TRACE'].includes(method)) {
        const csrf = await getCsrfToken()
        headers.set(csrf.headerName, csrf.token)
    }

    const response = await fetch(`${BASE_URL}${endpoint}`, {
        ...options,
        headers,
        credentials: 'same-origin'
    })

    if (!response.ok) {
        switch (response.status) {
            case 400:
                throw new Error('Invalid input.')
            case 401:
                throw new Error('Please log in.')
            case 403:
                throw new Error('Access denied. Check admin permissions or CSRF protection.')
            case 404:
                throw new Error('Record not found.')
            case 409:
                throw new Error('A record with the same information already exists.')
            default:
                throw new Error(`Request failed: ${response.status}`)
        }
    }

    return response.json() as Promise<T>
}

// Get all products
export function getProducts(): Promise<Product[]> {
    return request<Product[]>('/products')
}

// Get product by ID
export function getProduct(id: number): Promise<Product> {
    return request<Product>(`/products/${id}`)
}

// Add a new product
export function createProduct(
    product: ProductRequest
): Promise<Product> {
    return request<Product>('/products', {
        method: 'POST',
        body: JSON.stringify(product)
    })
}

// Update product information
export function updateProduct(
    id: number,
    product: ProductRequest
): Promise<Product> {
    return request<Product>(`/products/${id}`, {
        method: 'PUT',
        body: JSON.stringify(product)
    })
}

// Update stock quantity
export function updateStock(
    id: number,
    stockQuantity: number
): Promise<Product> {
    return request<Product>(`/products/${id}/stock`, {
        method: 'PATCH',
        body: JSON.stringify({ stockQuantity })
    })
}

// Get all categories
export function getCategories(): Promise<Category[]> {
    return request<Category[]>('/categories')
}
export interface Customer {
    id: number
    firstName: string
    lastName: string
    email: string
    phone: string | null
    role: string
    createdAt: string | null
    updatedAt: string | null
}

export function getCustomers(): Promise<Customer[]> {
    return request<Customer[]>('/customers')
}

export interface CustomerUpdateRequest {
    firstName: string
    lastName: string
    email: string
    phone: string | null
}

export function getCustomer(id: number): Promise<Customer> {
    return request<Customer>(`/customers/${id}`)
}

export function updateCustomer(
    id: number,
    customer: CustomerUpdateRequest
): Promise<Customer> {
    return request<Customer>(`/customers/${id}`, {
        method: 'PUT',
        body: JSON.stringify(customer)
    })
}
export interface Order {
    id: number
    orderNumber: string
    customerId: number
    customerName: string
    customerEmail: string
    subtotal: number
    totalAmount: number
    orderStatus: string
    paymentStatus: string
    createdAt: string
}

export interface OrderItem {
    id: number
    productId: number
    productName: string
    unitPrice: number
    quantity: number
    lineTotal: number
}

export interface OrderDetail extends Order {
    shippingName: string
    shippingStreet: string
    shippingApartment: string | null
    shippingCity: string
    shippingProvince: string
    shippingPostalCode: string
    shippingCountry: string
    shippingPhone: string | null
    billingAddress: string | null
    items: OrderItem[]
}

export interface OrderFilters {
    customerId?: number
    productId?: number
    startDate?: string
    endDate?: string
}

export function getOrders(
    filters: OrderFilters = {}
): Promise<Order[]> {
    const params = new URLSearchParams()

    if (filters.customerId !== undefined) {
        params.set(
            'customerId',
            String(filters.customerId)
        )
    }

    if (filters.productId !== undefined) {
        params.set(
            'productId',
            String(filters.productId)
        )
    }

    if (filters.startDate) {
        params.set('startDate', filters.startDate)
    }

    if (filters.endDate) {
        params.set('endDate', filters.endDate)
    }

    const query = params.toString()

    return request<Order[]>(
        query ? `/orders?${query}` : '/orders'
    )
}

export function getOrder(id: number): Promise<OrderDetail> {
    return request<OrderDetail>(`/orders/${id}`)
}

export interface AdminAddress {
    id: number
    customerId: number
    recipientName: string
    street: string
    apartment: string | null
    city: string
    province: string
    postalCode: string
    country: string
    phone: string | null
    addressType: string
    isDefault: boolean
}

export interface AddressUpdateRequest {
    recipientName: string
    street: string
    apartment: string | null
    city: string
    province: string
    postalCode: string
    country: string
    phone: string | null
}

export async function getCustomerAddresses(
    customerId: number
): Promise<AdminAddress[]> {
    return request<AdminAddress[]>(
        `/customers/${customerId}/addresses`
    )
}

export async function updateCustomerAddress(
    customerId: number,
    addressId: number,
    data: AddressUpdateRequest
): Promise<AdminAddress> {
    return request<AdminAddress>(
        `/customers/${customerId}/addresses/${addressId}`,
        {
            method: 'PUT',
            body: JSON.stringify(data)
        }
    )
}
export interface AdminPaymentMethod {
    id: number
    customerId: number
    cardholderName: string
    cardType: string
    cardLastFour: string
    expiryMonth: number
    expiryYear: number
    isDefault: boolean
}

export interface PaymentMethodUpdateRequest {
    cardholderName: string
    cardType: string
    cardLastFour: string
    expiryMonth: number
    expiryYear: number
}

export async function getCustomerPaymentMethods(
    customerId: number
): Promise<AdminPaymentMethod[]> {
    return request<AdminPaymentMethod[]>(
        `/customers/${customerId}/payment-methods`
    )
}

export async function updateCustomerPaymentMethod(
    customerId: number,
    paymentMethodId: number,
    data: PaymentMethodUpdateRequest
): Promise<AdminPaymentMethod> {
    return request<AdminPaymentMethod>(
        `/customers/${customerId}/payment-methods/${paymentMethodId}`,
        {
            method: 'PUT',
            body: JSON.stringify(data)
        }
    )
}