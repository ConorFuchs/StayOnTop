import { useEffect, useState, useRef } from 'react'
import API_URL from '../api'

function Dashboard({token, onLogout}) {

    const [assignments, setAssignments] = useState([])
    const[modules, setModules] = useState([])
    const[message, setMessage] = useState('')
    //store new module details
    const[moduleName, setModuleName] = useState('')
    const[moduleCode, setModuleCode] = useState('')
    const [moduleDescription, setModuleDescription] = useState('')
    //store id of edited module
    const[editingModuleId,setEditingModuleId] = useState(null)
    //store assignment details
    const[assignmentTitle, setAssignmentTitle] = useState('')
    const[assignmentDescription, setAssignmentDescription] = useState('')
    const[assignmentDueDate, setAssignmentDueDate] = useState('')
    const[assignmentPriority, setAssignmentPriority] = useState('MEDIUM')
    const[assignmentModuleId, setAssignmentModuleId] = useState('')
    const[editingAssignmentId, setEditingAssignmentId] = useState(null)

    //calc the assignment stats
    const totalAssignments = assignments.length
    const completedAssignments = assignments.filter(
        (assignment) => assignment.completed).length

    const outstandingAssignments = totalAssignments - completedAssignments
    const completionRate = totalAssignments ===0 ? 0 
    : Math.round((completedAssignments/totalAssignments) * 100)
        //for scrolling to forms after editing
    const formsRef =useRef(null)
    const scrollToForms = () => {
        formsRef.current?.scrollIntoView({
            behavior: 'smooth',
            block: 'start'
        })
    }

    

    //send module to backend
    async function handleCreateModule(event){
        event.preventDefault()
        setMessage('')

        try{
            const response = await fetch(`${API_URL}/api/modules`, {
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
                `${API_URL}/api/modules/${moduleId}`,{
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

    //delete assignment
    async function handleDeleteAsssignment(assignmentId){
        setMessage('')

        try{
            const response = await fetch(`${API_URL}/api/assignments/${assignmentId}`,
                {
                    method:'DELETE',
                    headers: {
                        Authorization: `Bearer ${token}`,
                    },
                }
            )

            if(!response.ok){
                throw new Error('Could not delete assignment')
            }

            //remove from dash
            setAssignments((previousAssignments) => previousAssignments.filter(
                (assignment) => assignment.id !== assignmentId)

            )
        }catch (error){
            setMessage(error.message || 'Couldnt delete assignment')
        }
    }

    //change assignments between completed or not

    const handleToggleCompletion = async (assignment) => {
        try{
            const response = await fetch(`${API_URL}/api/assignments/${assignment.id}`,
                {
                    method: 'PUT',
                    headers: {
                        'Content-Type': 'application/json',
                        Authorization: `Bearer ${token}`,
                    },
                    body: JSON.stringify({
                        title: assignment.title,
                        description: assignment.description,
                        dueDate: assignment.dueDate,
                        priority: assignment.priority,
                        completed: !assignment.completed,
                        module: assignment.module ?
                        {id: assignment.module.id} : null,

                    }),
                }
            )

            if(!response.ok){
                throw new Error('Failed to update assignment status')
            }

            const updatedAssignment = await response.json()
            setAssignments((currentAssignments) => 
            currentAssignments.map((item) =>
            item.id === updatedAssignment.id ? updatedAssignment : item
        ))
        }catch(error){
            setMessage(error.message)
        }
    }
        


    //update a mod
    async function handleUpdateModule(event){
        event.preventDefault()
        setMessage('')

        try{
            const response = await fetch(`${API_URL}/api/modules/${editingModuleId}`,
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

    //create assignment
    async function handleCreateAssignment(event){
        event.preventDefault()
        setMessage('')

        try{
            const response = await fetch(`${API_URL}/api/assignments`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`,
                },
                body: JSON.stringify({
                    title: assignmentTitle,
                    description: assignmentDescription,
                    dueDate: assignmentDueDate || null,
                    priority: assignmentPriority,
                    completed: false,
                    module: assignmentModuleId ? {id: Number(assignmentModuleId)}
                    : null,
                }),
            })

            const data = await response.json()

            if(!response.ok){
                throw new Error(data.message || 'Couldnt create assignment')
            }

            setAssignments((previousAssignments) => [...previousAssignments, data])

            //clear
            setAssignmentTitle('')
            setAssignmentDescription('')
            setAssignmentDueDate('')
            setAssignmentPriority('MEDIUM')
            setAssignmentModuleId('')
            
        }catch(error){
            setMessage(error.message || 'Couldnt create assignment')
        }
    }

    //update assignment
    async function handleUpdateAssignment(event){
        event.preventDefault()
        setMessage('')

        try{
            const response = await fetch(`${API_URL}/api/assignments/${editingAssignmentId}`, {
                method:'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`,
                },
                body: JSON.stringify({
                    title: assignmentTitle,
                    description: assignmentDescription,
                    dueDate: assignmentDueDate || null,
                    priority: assignmentPriority,
                    completed: assignments.find(
                        (assignment) => assignment.id === editingAssignmentId
                    )?.completed ?? false,
                    module: assignmentModuleId ? {id: Number(assignmentModuleId)} : null,

                    
                }),
            
        }
    )

    const data = await response.json()
    if(!response.ok){
        throw new Error(data.message || 'Couldnt update assignment')

    }

    //update on dash
    setAssignments((previousAssignments) => 
    previousAssignments.map((assignment) =>
    assignment.id === editingAssignmentId ? data : assignment
))

    //reset form
    setEditingAssignmentId(null)
    setAssignmentTitle('')
    setAssignmentDescription('')
    setAssignmentDueDate('')
    setAssignmentPriority('MEDIUM')
    setAssignmentModuleId('')

}catch(error){
    setMessage(error.message || 'Couldnt update assignment')

}
}
    //retrieve users assignments and mods
    useEffect(() => {
        async function fetchDashboardData(){
            try{
                //req assignments
                const assignmentResponse = await fetch(`${API_URL}/api/assignments`, {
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
                const moduleResponse = await fetch(`${API_URL}/api/modules`, {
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
      <div className='d-flex justify-content-between align-items-center'>
        <div>
      <h1 className="text-primary fw-bold">StayOnTop</h1>
      <p className="text-muted">
        Welcome to your student dashboard.
      </p>
      </div>

      <button
      className='btn btn-danger'
      onClick={onLogout}>
        <i className='bi bi-box-arrow-right me-2'></i>
        Logout
      </button>
      </div>

      {/*assignment stats*/}
      <div ref={formsRef} className='dashboard-section mt-4'>
        <div className='row g-3'>
        <div className='col-md-3'>
            <div className='card shadow-sm p-3 h-100'>
                <h2 className='h6 text-muted'>Total Assignments</h2>
                <p className='h3 mb-0'>{totalAssignments}</p>
            </div>
        </div>

        <div className='col-md-3'>
            <div className='card shadow-sm p-3 h-100'>
                <h2 className='h6 text-muted'>Completed</h2>
                <p className='h3 mb-0'>{completedAssignments}</p>
            </div>
        </div>

        <div className='col-md-3'>
            <div className='card shadow-sm p-3 h-100'>
                <h2 className='h6 text-muted'>Outstanding</h2>
                <p className='h3 mb-0'>{outstandingAssignments}</p>
            </div>
        </div>

        <div className='col-md-3'>
            <div className='card shadow-sm p-3 h-100'>
                <h2 className='h6 text-muted'>Completion Rate</h2>
                <p className='h3 mb-0'>{completionRate}%</p>
            </div>
        </div>
      </div>
      </div>

      {message && (
        <div className="alert alert-danger" role="alert">
            {message}

            
        </div>
      )}

      {/*form for new module*/}
      <div className='dashboard-section row g-4 mt-4'>
        <div className='col-md-6'>
      <div className="card shadow-sm p-4 h-100 dashboard-form-card">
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
      </div>

      {/*add/edit assignment form*/}

      <div className='col-md-6'>
      <div className='card shadow-sm p-4 h-100 dashboard-form-card'>
        <h2 className='h4 mb-3'>
            {editingAssignmentId ? 'Edit Assignment' : 'Add Assignment'}
        </h2>

        <form onSubmit={editingAssignmentId ? handleUpdateAssignment : handleCreateAssignment}>
            <div className='mb-3'>
                <label htmlFor='assignmentTitle' className='form-label'>
                    Assignment Title
                </label>
                <input
                type='text'
                className='form-control'
                id='assignmentTitle'
                placeholder='Enter assignment'
                value={assignmentTitle}
                onChange={(event) => setAssignmentTitle(event.target.value)}
                required/>

            </div>

            <div className='mb-3'>
                <label htmlFor='assignmentDescription' className='form-label'>
                    Description
                </label>
                <textarea
                className='form-control'
                id='assignmentDescription'
                placeholder='Enter assignment description'
                rows='3'
                value={assignmentDescription}
                onChange={(event) => setAssignmentDescription(event.target.value)}/>

            </div>

            <div className='mb-3'>
                <label htmlFor="assignmentDueDate" className="form-label">
                    Due Date
                </label>
                <input
                type='date'
                className='form-control'
                id='assignmentDueDate'
                value={assignmentDueDate}
                onChange={(event) => setAssignmentDueDate(event.target.value)}
                />
            </div>

            <div className='mb-3'>
                <label htmlFor="assignmentPriority" className="form-label">
                    Priority
                </label>
                <select
                className='form-select'
                id='assignmentPriority'
                value={assignmentPriority}
                onChange={(event) => setAssignmentPriority(event.target.value)}>
                    
                    <option value="LOW">Low</option>
                    <option value="MEDIUM">Medium</option>
                    <option value="HIGH">High</option>
                </select>
            </div>

            <div className="mb-3">
                <label htmlFor="assignmentModule" className="form-label">
                    Module
                </label>
                <select
                className='form-select'
                id='assignmentModule'
                value={assignmentModuleId}
                onChange={(event) => setAssignmentModuleId(event.target.value)}>


                <option value="">No module assigned</option>
                {modules.map((module) => (
                    <option key={module.id} value={module.id}>
                        {module.name} ({module.code})
                    </option>
                ))}
                </select>
            </div>

            <button type='submit' className='btn btn-primary'>
                {editingAssignmentId ? 'Save changes' : 'Add Assignment'}

            </button>
        </form>
      </div>
      </div>
      </div>
    
      {/*display modules*/}
      <div className='dashboard-section mt-4'>
        <h2 className='h4'>My Modules</h2>

        {modules.length === 0 ? (

            <p className="text-muted">You haven't added any modules yet.</p>
            
        ) : (
            <div className='row align-items-stretch'>
                {modules.map((module) => (
                    <div className='col-md-4 mb-3' key={module.id}>
                        <div className="card shadow-sm p-3 dashboard-item-card h-100">
                            <h3 className="h5">{module.name}</h3>
                            <p className="text-muted mb-1">
                            
                            Module code: {module.code}
                            </p>
                            <p className="mb-0">{module.description}</p>
                            
                            <div className='mt-auto d-grid gap-2'>
                            <button
                            className='btn btn-outline-primary btn-sm'
                            onClick={() => {
                                //put the selected mod details in form
                                setEditingModuleId(module.id)
                                setModuleName(module.name)
                                setModuleCode(module.code)
                                setModuleDescription(module.description || '')
                                scrollToForms()
                            }}>
                                Edit Module
                            </button>

                            <button
                            className='btn btn-outline-danger btn-sm'
                            onClick={() => handleDeleteModule(module.id)}>
                                Delete Module
                            </button>
                            </div>


                    </div>
                </div>
                
            ))}
        </div>
    )}
</div>

    {/*display assignments*/}
    <div className="dashboard-section mt-4">
        <h2 className="h4">My Assignments</h2>

        {assignments.length === 0 ? (
            <p className="text-muted">You havent added assignments</p>

        ) : (
            <div className="row align-items-stretch">
                {assignments.map((assignment) => (
                    <div className="col-md-4 mb-3" key={assignment.id}>
                        <div className="card shadow-sm p-3 dashboard-item-card h-100">
                            <h3 className="h5">{assignment.title}</h3>
                            <p>{assignment.description}</p>
                            <p className="mb-1">
                                Due date: {assignment.dueDate || 'Not set'}
                            </p>
                            <p className="mb-1">
                                Priority: {assignment.priority}
                            </p>
                            <div className='form-check mb-2'>
                                <input
                                className='form-check-input'
                                type="checkbox"
                                id={`completed-${assignment.id}`}
                                checked={assignment.completed}
                                onChange={() => handleToggleCompletion(assignment)}/>
                            
                            <label
                            className='form-check-label'
                            htmlFor={`completed-${assignment.id}`}
                            >
                                {assignment.completed ? 'Completed': 'Not completed'}
                            </label>
                            </div>

                            <p className="text-muted mb-0">
                                Module: {assignment.module?.name || 'No module assigned'}
                            </p>

                            <div className='mt-auto d-grid gap-2'>
                            <button
                            className='btn btn-outline-primary btn-sm'
                            onClick={() => {
                                setEditingAssignmentId(assignment.id)
                                setAssignmentTitle(assignment.title)
                                setAssignmentDescription(assignment.description || '')
                                setAssignmentDueDate(assignment.dueDate || '')
                                setAssignmentPriority(assignment.priority)
                                setAssignmentModuleId(assignment.module?.id?.toString() || '')
                                scrollToForms()

                            }}
                            >
                                Edit Assignment
                            </button>

                            <button
                            className='btn btn-outline-danger btn-sm'
                            onClick={() => handleDeleteAsssignment(assignment.id)}>
                                Delete Assignment
                            </button>
                            </div>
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