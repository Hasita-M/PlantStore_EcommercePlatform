import { useEffect, useState } from 'react'
import AdminLayout from './admin/AdminLayout'

function HomePage() {
    const [status, setStatus] = useState('Connecting...')
    const [message, setMessage] = useState('')

    useEffect(() => {
        fetch('/api/health')
            .then(response => {
                if (!response.ok) {
                    throw new Error('API request failed')
                }
                return response.json()
            })
            .then(data => {
                setStatus(data.status)
                setMessage(data.message)
            })
            .catch(() => {
                setStatus('DOWN')
                setMessage('Unable to connect to backend')
            })
    }, [])

    return (
        <div>
            <h1>PlantStore</h1>
            <h2>E-commerce Platform</h2>
            <p>Backend Status: {status}</p>
            <p>{message}</p>
        </div>
    )
}

function App() {
    const path = window.location.pathname

    if (path === '/admin' || path === '/admin/') {
        return <AdminLayout />
    }

    return <HomePage />
}

export default App