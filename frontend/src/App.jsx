import './styles/App.css'
import {useState} from 'react'
import Login from './components/Login'
import Register from './components/Register'
import Dashboard from './components/Dashboard'
import { useEffect } from 'react'

//main app
function App() {

  //control screen
  const [showLogin, setShowLogin] = useState(true)
  const[token, setToken] = useState(() => sessionStorage.getItem('token'))

  //display dash when users logged in
  if(token){
    return <Dashboard token={token}
    
    onLogout={() => {
      sessionStorage.removeItem('token')
      setToken(null)}}/>
  }


  return (
    
    <div>
      {showLogin ? (
        //display login
        <Login onSwitchToRegister={() => setShowLogin(false)}
        onLogin={(receivedToken) => {
          sessionStorage.setItem('token',receivedToken)
          setToken(receivedToken)}}/>

      ) : (
        //display reg
        <Register onSwitchToLogin={() => setShowLogin(true)} />
      )}

    </div>

  )
}

export default App