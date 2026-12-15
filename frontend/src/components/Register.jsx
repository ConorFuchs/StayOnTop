import { useState } from "react"
import API_URL from '../api'

function Register({ onSwitchToLogin }) {

    //store users reg details
    const [email,setEmail] = useState('')
    const [password, setPassword] = useState('')
    const[message, setMessage] = useState('')
    //send reg details to backend
    async function handleSubmit(event){
    //prevent browser refresh
    event.preventDefault()
    setMessage('')

    try{
        const response = await fetch(`${API_URL}/api/auth/register`, {
            method:'POST',
            headers: {
                'Content-Type' : 'application/json',
            },
            body: JSON.stringify({email,password}),
        })

        const data = await response.json()

        if(!response.ok){
            throw new Error(data.message || 'Registration failed')
        }

        setEmail('')
        setPassword('')
        onSwitchToLogin()
    }catch(error){
        setMessage(error.message || 'Couldnt connect to server')
    }
    }
    

    return (
        <div className="container d-flex justify-content-center align-items-center min-vh-100">
        <div className="card shadow p-4" style={{ width: '100%', maxWidth: '420px' }}>

            {/*app head*/}
            <div className="text-center mb-4">
            <h1 className="text-primary fw-bold">StayOnTop</h1>
            <p className="text-muted">Create Account</p>
            </div>

            {/*display reg errs*/}
            {message &&(
                <div className="alert alert-danger" role="alert">
                    {message}
                </div>
            )}

            {/*reg form*/}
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
                />
          </div>


          <div className="mb-3">
            <label htmlFor="password" className="form-label">Password</label>
            <input
              type="password"
              className="form-control"
              id="password"
              placeholder="Create your password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              minLength={8}
              maxLength={72}
              required
            />
          </div>

          <button type="submit" className="btn btn-primary w-100">
            Create Account

          </button>
        </form>

        {/*link to login*/}
        <div className="text-center mt-3">
          <span>Already have an account? </span>

          <button
            type="button"
            className="btn btn-link p-0"
            onClick={onSwitchToLogin}
          >
            Log in here
          </button>
        </div>
      </div>
    </div>
  )
}


export default Register