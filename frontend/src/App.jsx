import { useState } from 'react'
import Dashboard from './Dashboard'

function App() {
  const [userId] = useState(() => 'user-' + Math.floor(Math.random() * 10000))

  return (
    <div className="min-h-screen bg-slate-100 p-8">
      <div className="max-w-4xl mx-auto space-y-8">
        <header className="text-center">
          <h1 className="text-3xl font-bold text-slate-900 tracking-tight">SSE Demo Dashboard</h1>
          <p className="text-slate-500 mt-2">Connecting as <code className="bg-slate-200 px-2 py-1 rounded text-sm font-mono">{userId}</code></p>
        </header>

        <Dashboard userId={userId} />
      </div>
    </div>
  )
}

export default App
