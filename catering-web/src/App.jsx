import { BrowserRouter, Route, Routes } from 'react-router-dom'
import { AuthProvider } from './auth/AuthContext'
import { AdminRoute, ProtectedRoute } from './auth/RouteGuards'
import Layout from './components/Layout'
import Home from './pages/Home'
import Packages from './pages/Packages'
import Contact from './pages/Contact'
import Login from './pages/Login'
import Register from './pages/Register'
import ForgotPassword from './pages/ForgotPassword'
import NotFound from './pages/NotFound'
import BookingForm from './pages/BookingForm'
import MyBookings from './pages/MyBookings'
import BookingDetail from './pages/BookingDetail'
import InvoiceView from './pages/InvoiceView'
import AdminLayout from './pages/admin/AdminLayout'
import AdminBookings from './pages/admin/AdminBookings'
import AdminClients from './pages/admin/AdminClients'
import AdminClientDetail from './pages/admin/AdminClientDetail'
import AdminInvoices from './pages/admin/AdminInvoices'
import AdminPackages from './pages/admin/AdminPackages'
import AdminSettings from './pages/admin/AdminSettings'

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route element={<Layout />}>
            <Route index element={<Home />} />
            <Route path="packages" element={<Packages />} />
            <Route path="contact" element={<Contact />} />
            <Route path="login" element={<Login />} />
            <Route path="register" element={<Register />} />
            <Route path="forgot-password" element={<ForgotPassword />} />

            <Route element={<ProtectedRoute />}>
              <Route path="book/:packageId" element={<BookingForm />} />
              <Route path="bookings" element={<MyBookings />} />
              <Route path="bookings/:id" element={<BookingDetail />} />
              <Route path="invoices/:id" element={<InvoiceView />} />
            </Route>

            <Route element={<AdminRoute />}>
              <Route path="admin" element={<AdminLayout />}>
                <Route index element={<AdminBookings />} />
                <Route path="clients" element={<AdminClients />} />
                <Route path="clients/:userId" element={<AdminClientDetail />} />
                <Route path="invoices" element={<AdminInvoices />} />
                <Route path="packages" element={<AdminPackages />} />
                <Route path="settings" element={<AdminSettings />} />
              </Route>
            </Route>

            <Route path="*" element={<NotFound />} />
          </Route>
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  )
}
