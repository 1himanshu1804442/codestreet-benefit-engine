import { useState, useEffect } from 'react'
import './App.css'

function App() {
  const [benefits, setBenefits] = useState([])
  const [loading, setLoading] = useState(true)
  const [isMockMode, setIsMockMode] = useState(false)

  // In a real app we'd fetch from http://localhost:8080/api/benefits
  // For the frontend preview/hackathon demo without needing backend running, we'll mock the API response if it fails.
  useEffect(() => {
    fetch('http://localhost:8080/api/benefits')
      .then(res => res.json())
      .then(data => {
        setBenefits(data)
        setLoading(false)
      })
      .catch(() => {
        console.warn("Backend not reachable. Using fallback mock data for demo.")
        setIsMockMode(true)
        setBenefits([
          {
            id: 1,
            transaction: {
              merchantName: "Best Buy",
              amount: 1299.99,
              transactionDate: "2026-07-09T14:30:00"
            },
            status: "UNCLAIMED",
            justificationText: "Good news! Your recent $1,299.99 purchase at Best Buy qualifies for Purchase Protection because it is an electronics purchase over $100 made within the last 90 days.",
            claimDraft: "I am writing to initiate a Purchase Protection claim for a transaction made at Best Buy on July 9, 2026, in the amount of $1,299.99. The purchased electronics item is covered under the policy window.\n\n[Describe what happened to the item here]\n\nPlease process this request and advise on the next steps for documentation."
          },
          {
            id: 2,
            transaction: {
              merchantName: "Home Depot",
              amount: 850.00,
              transactionDate: "2026-06-04T10:15:00"
            },
            status: "UNCLAIMED",
            justificationText: "Your $850.00 purchase at Home Depot qualifies for Purchase Protection. Appliances over $150 are covered for 90 days from the purchase date.",
            claimDraft: "I am writing to initiate a Purchase Protection claim for a transaction made at Home Depot on June 4, 2026, in the amount of $850.00.\n\n[Describe what happened to the item here]\n\nThank you."
          }
        ])
        setLoading(false)
      })
  }, [])

  const submitClaim = (id) => {
    // Optimistic UI update
    setBenefits(benefits.map(b => b.id === id ? { ...b, status: 'CLAIMED' } : b))
    
    fetch(`http://localhost:8080/api/claims/${id}`, { method: 'POST' })
      .catch(console.error) // Ignore fail if backend isn't running in mock mode
  }

  const unclaimedCount = benefits.filter(b => b.status === 'UNCLAIMED').length;

  if (loading) {
    return <div className="app-container">Loading your benefits...</div>
  }

  return (
    <div className="app-container">
      {isMockMode && (
        <div style={{ backgroundColor: '#8a2be2', color: 'white', padding: '10px', textAlign: 'center', fontWeight: 'bold', borderRadius: '8px', marginBottom: '20px' }}>
          ⚠️ DEMO DATA — BACKEND NOT CONNECTED ⚠️
        </div>
      )}
      <header className="header">
        <div className="brand">
          <div className="logo-icon">CS</div>
          <div className="brand-text">CodeStreet Benefits</div>
        </div>
        <div>
          <span>Welcome, Card Member</span>
        </div>
      </header>

      <div className="summary-card">
        <div>
          <h2>Don't leave money on the table.</h2>
          <p>We found <strong>{unclaimedCount}</strong> recent purchases that qualify for built-in card protections.</p>
        </div>
      </div>

      <h3 className="section-title">Detected Benefits</h3>

      <div className="benefits-grid">
        {benefits.map(benefit => (
          <div className="benefit-card" key={benefit.id}>
            <div className="benefit-header">
              <div className="merchant-info">
                <h3>{benefit.transaction.merchantName}</h3>
                <span className="date">
                  {new Date(benefit.transaction.transactionDate).toLocaleDateString(undefined, { 
                    year: 'numeric', month: 'long', day: 'numeric' 
                  })}
                </span>
              </div>
              <div className="amount">
                ${benefit.transaction.amount.toFixed(2)}
              </div>
            </div>

            <div className="tag">Purchase Protection</div>

            <div className="justification">
              <div className="ai-badge">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M12 2v4M12 18v4M4.93 4.93l2.83 2.83M16.24 16.24l2.83 2.83M2 12h4M18 12h4M4.93 19.07l2.83-2.83M16.24 7.76l2.83-2.83"/></svg>
                AI Reasoning
              </div>
              <p>{benefit.justificationText}</p>
            </div>

            {benefit.status === 'UNCLAIMED' ? (
              <div className="claim-form">
                <h4>AI Pre-filled Claim Draft</h4>
                <textarea 
                  defaultValue={benefit.claimDraft}
                />
                <button 
                  className="btn-primary"
                  onClick={() => submitClaim(benefit.id)}
                >
                  Submit Claim Now
                </button>
              </div>
            ) : (
              <div className="claim-form">
                <div className="status-badge">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path><polyline points="22 4 12 14.01 9 11.01"></polyline></svg>
                  Claim Submitted Successfully
                </div>
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  )
}

export default App
