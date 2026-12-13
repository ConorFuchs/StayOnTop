import { useEffect, useState } from 'react'

function Dashboard({token}) {

    const [assignments, setAssignments] = useState([])
    const[modules, setModules] = useState([])
    const[message, setMessage] = useState('')

    //retrieve users assignments and mods
    useEffect(() => {
        async function fetchDashboardData(){
            try{
                //req assignments
                const assignmentResponse = await fetch('http://localhost:8080/api/assignments', {
                    headers: {
                        Authorization: `Bearer ${token}`,
                    },
                })

                if(!assignmentResponse.ok){
                    throw new Error('Couldnt get assignments')
                }

                const assignmentData = await assignmentResponse.json()
                setAssignments(assignmentData)

                //req modules
                const moduleResponse = await fetch('http://localhost:8080/api/modules', {
                    headers: {
                        Authorization: `Bearer ${token}`,
                    },
                })

                if(!moduleResponse.ok){
                    throw new Error('Couldnt get modules')
                }

                const moduleData = await moduleResponse.json()
                setModules(moduleData)

            }catch (error){
                setMessage(error.message || 'Couldnt load dashboard data')
            }
        }

        fetchDashboardData()
    }, [token])


  return (
    <div className="container mt-5">
      {/*dashboard heading*/}
      <h1 className="text-primary fw-bold">StayOnTop</h1>
      <p className="text-muted">
        Welcome to your student dashboard.
      </p>

      {message && (
        <div className="alert alert-danger" role="alert">
            {message}

            
        </div>
      )}

      {/*display modules*/}
      <div className='mt-4'>
        <h2 className='h4'>My Modules</h2>

        {modules.length === 0 ? (

            <p className="text-muted">You haven't added any modules yet.</p>
            
        ) : (
            <div className='row'>
                {modules.map((module) => (
                    <div className='col-md-4 mb-3' key={module.id}>
                        <div className="card shadow-sm p-3">
                            <h3 className="h5">{module.name}</h3>
                            <p className="text-muted mb-1">
                            
                            Module code: {module.code}
                            </p>
                            <p className="mb-0">{module.description}</p>
                    </div>
                </div>
                
            ))}
        </div>
    )}
</div>

    {/*display assignments*/}
    <div className="mt-5">
        <h2 className="h4">My Assignments</h2>

        {assignments.length === 0 ? (
            <p className="text-muted">You havent added assignments</p>

        ) : (
            <div className="row">
                {assignments.map((assignment) => (
                    <div className="col-md-6 mb-3" key={assignment.id}>
                        <div className="card shadow-sm p-3">
                            <h3 className="h5">{assignment.title}</h3>
                            <p>{assignment.description}</p>
                            <p className="mb-1">
                                Due date: {assignment.dueDate || 'Not set'}
                            </p>
                            <p className="mb-1">
                                Priority: {assignment.priority}
                            </p>
                            <p className="mb-0">
                                Status: {assignment.completed ? 'Completed' : 'Not completed'}

                            </p>

                            <p className="text-muted mb-0">
                                Module: {assignment.module?.name || 'No module assigned'}
                            </p>
                            </div>
                        </div>
                 ))}
            </div>
        )}
    </div>
    </div>
    )
}



export default Dashboard