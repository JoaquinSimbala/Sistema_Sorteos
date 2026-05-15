import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import './index.css'
import App from './App.tsx'
import AccesoPagina from './paginas/AccesoPagina.tsx'
import PerfilPagina from './paginas/PerfilPagina.tsx'
import MisTicketsPagina from './paginas/MisTicketsPagina.tsx'
import PanelAdminPagina from './paginas/PanelAdminPagina.tsx'
import DetalleSorteoPagina from './paginas/DetalleSorteoPagina.tsx'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<App />} />
        <Route path="/acceso" element={<AccesoPagina />} />
        <Route path="/perfil" element={<PerfilPagina />} />
        <Route path="/mis-tickets" element={<MisTicketsPagina />} />
        <Route path="/admin" element={<PanelAdminPagina />} />
        <Route path="/sorteo/:id" element={<DetalleSorteoPagina />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  </StrictMode>,
)
