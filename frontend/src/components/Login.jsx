import { useState } from "react"
import API_URL from '../api'

function Login({ onSwitchToRegister, onLogin }) {

    //store user details
    const [email,setEmail] = useState('')
    const [password, setPassword] = useState('')
    const[message, setMessage] = useState('')

    //send details to backend
    async function handleSubmit(event){
        event.preventDefault()
        //clear msg
        setMessage('')

    try{
        const response = await fetch(`${API_URL}/api/auth/login`, {
            method:'POST',
            headers: {
                'Content-Type' : 'application/json',
            },
            body: JSON.stringify({email,password}),
        })

        const data = await response.json()

        if(!response.ok){
            throw new Error(data.message || 'Login failed')
        }
        //pass token to main app
        onLogin(data.token)

    }catch(error){
        //display errors
        setMessage(error.message || "Couldnt connect to server")
    }
}
  return (
    <div className="container d-flex justify-content-center align-items-center min-vh-100">
      <div className="card shadow p-4" style={{ width: '100%', maxWidth: '420px' }}>

        {/*app heading*/}
        <div className="text-center mb-4">
          <h1 className="text-primary fw-bold">StayOnTop</h1>
          <p className="text-muted">Login</p>
        </div>

        {message && (
            <div className="alert alert-danger" role="alert">
                {message}
            </div>
        )}

        {/*login form*/}
        <form onSubmit={handleSubmit}>
          <div className="mb-3">
            <label htmlFor="email" className="form-label">Email address</label>
            <input
              type="email"
              className="form-control"
              id="email"
              placeholder="Enter your email"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              required
            />
          </div>

          <div className="mb-3">
            <label htmlFor="password" className="form-label">Password</label>
            <input
              type="password"
              className="form-control"
              id="password"
              placeholder="Enter your password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              required
            />
          </div>

          <button type="submit" className="btn btn-primary w-100">
            Log In
          </button>
        </form>

        {/*link to reg*/}
        <div className="text-center mt-3">
          <span>Don't have an account? </span>
          <button
            type="button"
            className="btn btn-link p-0"
            onClick={onSwitchToRegister}
          >
            Register here
          </button>
        </div>

      </div>
    </div>
  )
}

export default Login