import { useEffect, useState } from 'react'

function Dashboard({token}) {

    const [assignments, setAssignments] = useState([])
    const[modules, setModules] = useState([])
    const[message, setMessage] = useState('')
    //store new module details
    const[moduleName, setModuleName] = useState('')
    const[moduleCode, setModuleCode] = useState('')
    const [moduleDescription, setModuleDescription] = useState('')
    //store id of edited module
    const[editingModuleId,setEditingModuleId] = useState(null)

    //send module to backend
    async function handleCreateModule(event){
        event.preventDefault()
        setMessage('')

        try{
            const response = await fetch('http://localhost:8080/api/modules', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`,
                },
                body: JSON.stringify({
                    name:moduleName,
                    code:moduleCode,
                    description: moduleDescription,
                }),
            })

            const data = await response.json()

            if(!response.ok){
                throw new Error(data.message || 'Could not create module')
            }
            //add new mod to dash
            setModules((previousModules) => [...previousModules, data])

            //clear form
            setModuleName('')
            setModuleCode('')
            setModuleDescription('')

        }catch(error){
            setMessage(error.message || 'Couldnt create module')
        }
    }

    //delete mod
    async function handleDeleteModule(moduleId){
       
        setMessage('')

        try{
            const response = await fetch(
                `http://localhost:8080/api/modules/${moduleId}`,{
                    method: 'DELETE',
                    headers:{
                       Authorization: `Bearer ${token}`, 
                    },
                }

            )

            if(!response.ok){
                throw new Error('Couldnt delete module')
            }

            //remove mod from dash
            setModules((previousModules) => previousModules.filter((module) =>
            module.id !== moduleId)
        )

        }catch(error){
            setMessage(error.message || 'Couldnt delete module')
        }
    }

    //update a mod
    async function handleUpdateModule(event){
        event.preventDefault()
        setMessage('')

        try{
            const response = await fetch(`http://localhost:8080/api/modules/${editingModuleId}`,
                {
                    method: 'PUT',
                    headers: {
                        'Content-Type': 'application/json',
                        Authorization: `Bearer ${token}`,
                    },

                    body: JSON.stringify({
                        name: moduleName,
                        code: moduleCode,
                        description: moduleDescription,
                    }),
                }
            )

            const data = await response.json()

            if(!response.ok){
                throw new Error(data.message || 'Couldnt update module')
            }

            //update module on dash
            setModules((previousModules) => previousModules.map((module) => 
            module.id === editingModuleId ? data : module))

            setEditingModuleId(null)
            setModuleName('')
            setModuleCode('')
            setModuleDescription('')
        }catch (error){
            setMessage(error.message || 'Couldnt update module')
        }
    }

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

      {/*form for new module*/}
      <div className="card shadow-sm p-4 mt-4">
        <h2 className="h4 mb-3">
            {editingModuleId ? 'Edit Module' : 'Add Module'}
        </h2>

        <form onSubmit={editingModuleId ? handleUpdateModule : handleCreateModule}>
            <div className='mb-3'>
                <label htmlFor="moduleName" className='form-label'>
                    Module Name
                </label>

                <input
                type='text'
                className='form-control'
                id='moduleName'
                placeholder='Enter module name'
                value={moduleName}
                onChange={(event) => setModuleName(event.target.value)}
                required
                />
            </div>

            {/*mod code*/}
            <div className='mb-3'>
                <label htmlFor='moduleCode' className='form-label'>
                    Module Code
                </label>
                <input
                type='text'
                className='form-control'
                id='moduleCode'
                placeholder='Enter module code'
                value={moduleCode}
                onChange={(event) => setModuleCode(event.target.value)}
                required/>
            </div>

            {/*module desc*/}
            <div className='mb-3'>
                <label htmlFor='moduleDescription' className='form-label'>
                    Description
                </label>
                <textarea
                className='form-control'
                id='moduleDescription'
                placeholder='Enter module description'
                rows="3"
                value={moduleDescription}
                onChange={(event) => setModuleDescription(event.target.value)}
                />
            </div>

            <button type="submit" className='btn btn-primary'>
                {editingModuleId ? 'Save Changes' : 'Add Module'}
            </button>
        </form>
      </div>
    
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

                            <button
                            className='btn btn-outline-primary btn-sm mt-3 me-2'
                            onClick={() => {
                                //put the selected mod details in form
                                setEditingModuleId(module.id)
                                setModuleName(module.name)
                                setModuleCode(module.code)
                                setModuleDescription(module.description || '')
                            }}>
                                Edit Module
                            </button>

                            <button
                            className='btn btn-outline-danger btn-sm mt-3'
                            onClick={() => handleDeleteModule(module.id)}>
                                Delete Module
                            </button>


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