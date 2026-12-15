import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './styles/tokens.css'
import './styles/global.css'
import { MatchPage } from './pages/match/MatchPage'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <MatchPage />
  </StrictMode>,
)
