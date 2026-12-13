import './styles/App.css'
import {useState} from 'react'
import Login from './components/Login'
import Register from './components/Register'
import Dashboard from './components/Dashboard'

//main app
function App() {

  //control screen
  const [showLogin, setShowLogin] = useState(true)
  const[token, setToken] = useState(null)

  if(token){
    return <Dashboard token={token}/>
  }


  return (
    
    <div>
      {showLogin ? (
        //display login
        <Login onSwitchToRegister={() => setShowLogin(false)}
        onLogin={(receivedToken) => setToken(receivedToken)}/>

      ) : (
        //display reg
        <Register onSwitchToLogin={() => setShowLogin(true)} />
      )}

    </div>

  )
}

export default App