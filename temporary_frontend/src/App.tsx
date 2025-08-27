import { Route, Routes } from 'react-router-dom'
import './App.css'
import LobbyScreen from './pages/lobby'

function App() {
  return (
    <div>
      <Routes>
        <Route path={"/"} element={<LobbyScreen/>}/>
      </Routes>
    </div>
  )
}

export default App
