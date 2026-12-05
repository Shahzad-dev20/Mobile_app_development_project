import { useEffect, useState, type FormEvent, type ReactNode } from 'react'
import { Activity, ArrowRight, BadgeCheck, Clock3, Gauge, House, Landmark, LoaderCircle, RotateCcw, ShieldCheck, Smartphone, Target, Trash2 } from 'lucide-react'
import { predictProbability, summarizeRisk, type ModelBundle, type ModelInput, type RiskSummary } from './inference.js'
import './mobile-app.css'

type Tab = 'overview' | 'assessment' | 'history'
type AssessmentRecord = RiskSummary & {
  id: string
  assessedAt: string
  amount: number
  country: string
  program: string
}

const historyKey = 'exim-mobile-assessment-history'

const initialInput: ModelInput = {
  'Approved/Declined Amount': 12500000,
  'Tenor Days': 365,
  'Small Business Authorized Amount': 12500000,
  'Woman Owned Authorized Amount': 0,
  'Minority Owned Authorized Amount': 0,
  'Loan Interest Rate Numeric': 6.5,
  'Decision Year': 2024,
  'Decision Month': 6,
  'Decision Quarter': 2,
  Program: 'Working Capital',
  Term: 'Short Term',
  'Policy Type': 'EXP',
  'Decision Authority': 'Board',
  'Country Grouped': 'Other',
  'Loan Interest Rate Label': 'Fixed Rate',
  'Brokered (bool)': false,
  'Working Capital Delegated Authority (bool)': true,
  'Is Small Business': true,
  'Is Woman Owned': false,
  'Is Minority Owned': false,
  'Is Multi Country': false,
}

const numericFields = [
  { feature: 'Approved/Declined Amount', label: 'Approved amount', section: 'deal', step: 'any' },
  { feature: 'Decision Year', label: 'Decision year', section: 'deal', min: 2007, max: 2100 },
  { feature: 'Decision Month', label: 'Decision month', section: 'deal', min: 1, max: 12 },
  { feature: 'Decision Quarter', label: 'Decision quarter', section: 'deal', min: 1, max: 4 },
  { feature: 'Tenor Days', label: 'Tenor in days', section: 'terms', step: 'any' },
  { feature: 'Loan Interest Rate Numeric', label: 'Interest rate (%)', section: 'terms', step: 'any' },
  { feature: 'Small Business Authorized Amount', label: 'Small-business amount', section: 'ownership', step: 'any' },
  { feature: 'Woman Owned Authorized Amount', label: 'Woman-owned amount', section: 'ownership', step: 'any' },
  { feature: 'Minority Owned Authorized Amount', label: 'Minority-owned amount', section: 'ownership', step: 'any' },
] as const

const categoricalFields = [
  { feature: 'Program', label: 'Program', section: 'deal' },
  { feature: 'Term', label: 'Term', section: 'deal' },
  { feature: 'Policy Type', label: 'Policy type', section: 'deal' },
  { feature: 'Decision Authority', label: 'Decision authority', section: 'deal' },
  { feature: 'Country Grouped', label: 'Country group', section: 'deal' },
  { feature: 'Loan Interest Rate Label', label: 'Rate type', section: 'terms' },
] as const

const booleanFields = [
  { feature: 'Brokered (bool)', label: 'Brokered deal' },
  { feature: 'Working Capital Delegated Authority (bool)', label: 'Working capital delegated authority' },
  { feature: 'Is Small Business', label: 'Small business' },
  { feature: 'Is Woman Owned', label: 'Woman-owned business' },
  { feature: 'Is Minority Owned', label: 'Minority-owned business' },
  { feature: 'Is Multi Country', label: 'Multi-country deal' },
] as const

function readHistory(): AssessmentRecord[] {
  try {
    const saved: unknown = JSON.parse(localStorage.getItem(historyKey) ?? '[]')
    if (!Array.isArray(saved)) return []
    return saved.filter((item): item is AssessmentRecord =>
      typeof item?.id === 'string'
      && typeof item?.assessedAt === 'string'
      && typeof item?.risk_score === 'number'
      && typeof item?.cancellation_probability === 'number'
      && typeof item?.risk_band === 'string',
    )
  } catch {
    return []
  }
}

function money(value: number) {
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', maximumFractionDigits: 0 }).format(value)
}

function timeLabel(value: string) {
  return new Intl.DateTimeFormat(undefined, { month: 'short', day: 'numeric', hour: 'numeric', minute: '2-digit' }).format(new Date(value))
}

function MobileApp() {
  const [model, setModel] = useState<ModelBundle | null>(null)
  const [modelError, setModelError] = useState('')
  const [modelAttempt, setModelAttempt] = useState(0)
  const [activeTab, setActiveTab] = useState<Tab>('overview')
  const [input, setInput] = useState<ModelInput>(initialInput)
  const [history, setHistory] = useState<AssessmentRecord[]>(readHistory)
  const [latest, setLatest] = useState<AssessmentRecord | null>(null)
  const [formError, setFormError] = useState('')

  useEffect(() => {
    let active = true
    fetch(`${import.meta.env.BASE_URL}model.json`)
      .then((response) => {
        if (!response.ok) throw new Error('The offline model could not be loaded.')
        return response.json() as Promise<ModelBundle>
      })
      .then((bundle) => {
        if (active) setModel(bundle)
      })
      .catch(() => {
        if (active) setModelError('The model file is missing from this app package.')
      })
    return () => { active = false }
  }, [modelAttempt])

  const highRiskCount = history.filter((record) => record.risk_band === 'High').length
  const averageRisk = history.length
    ? Math.round(history.reduce((total, record) => total + record.risk_score, 0) / history.length)
    : 0

  const setValue = (feature: string, value: string | number | boolean | null) => {
    setInput((current) => ({ ...current, [feature]: value }))
  }

  const numberField = (field: typeof numericFields[number]) => (
    <label className="field" key={field.feature}>
      <span>{field.label}</span>
      <input
        aria-label={field.label}
        type="number"
        min={'min' in field ? field.min : 0}
        max={'max' in field ? field.max : undefined}
        step={'step' in field ? field.step : 1}
        value={input[field.feature] == null ? '' : String(input[field.feature])}
        onChange={(event) => setValue(field.feature, event.target.value === '' ? null : Number(event.target.value))}
        required
      />
    </label>
  )

  const selectField = (field: typeof categoricalFields[number]) => {
    const index = model?.categorical.features.indexOf(field.feature) ?? -1
    const options = index >= 0 ? model?.categorical.categories[index] ?? [] : []
    return (
      <label className="field" key={field.feature}>
        <span>{field.label}</span>
        <select value={String(input[field.feature] ?? '')} onChange={(event) => setValue(field.feature, event.target.value)} required>
          {options.map((option) => <option key={String(option)} value={String(option)}>{String(option)}</option>)}
        </select>
      </label>
    )
  }

  const toggleField = (field: typeof booleanFields[number]) => (
    <label className="toggle-row" key={field.feature}>
      <span>{field.label}</span>
      <input type="checkbox" checked={Boolean(input[field.feature])} onChange={(event) => setValue(field.feature, event.target.checked)} />
    </label>
  )

  const submitAssessment = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    if (!model) return
    setFormError('')
    try {
      const prediction = summarizeRisk(predictProbability(model, input))
      const record: AssessmentRecord = {
        ...prediction,
        id: `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`,
        assessedAt: new Date().toISOString(),
        amount: Number(input['Approved/Declined Amount'] ?? 0),
        country: String(input['Country Grouped'] ?? 'Other'),
        program: String(input.Program ?? 'Unknown'),
      }
      setLatest(record)
      const nextHistory = [record, ...history].slice(0, 40)
      setHistory(nextHistory)
      try {
        localStorage.setItem(historyKey, JSON.stringify(nextHistory))
      } catch {
        setFormError('This device could not save assessment history.')
      }
      window.scrollTo({ top: 0, behavior: 'smooth' })
    } catch {
      setFormError('The local model could not score these inputs. Check the values and try again.')
    }
  }

  const clearHistory = () => {
    setHistory([])
    setLatest(null)
    try {
      localStorage.setItem(historyKey, '[]')
    } catch {
      setFormError('This device could not clear assessment history.')
    }
  }

  const section = (title: string, children: ReactNode, icon: ReactNode) => (
    <section className="form-section">
      <div className="form-section-heading"><span className="section-icon">{icon}</span><h2>{title}</h2></div>
      {children}
    </section>
  )

  const openAssessment = () => {
    setLatest(null)
    setActiveTab('assessment')
  }

  return (
    <div className="app-shell">
      <header className="app-header">
        <div className="brand-row">
          <div className="brand-mark"><Landmark size={21} strokeWidth={1.7} /></div>
          <div className="brand-name"><b>EXIM BANK</b><span>RISK OPERATIONS</span></div>
          <div className="device-state"><span className={model ? 'state-dot ready' : 'state-dot'} />{model ? 'OFFLINE READY' : 'LOADING MODEL'}</div>
        </div>
        <div className="header-copy">
          <span className="eyebrow">EXPORT CREDIT · DECISION SUPPORT</span>
          <h1>{activeTab === 'assessment' ? 'Assess a deal' : activeTab === 'history' ? 'Assessment history' : 'Portfolio risk'}</h1>
          <p>Cancellation-risk review for approved deals.</p>
        </div>
        <div className="header-index"><span>ON-DEVICE MODEL</span><span>RF · 300 TREES</span></div>
      </header>

      <main className="main-content">
        {modelError && (
          <div className="model-error" role="alert">
            <div><strong>Model unavailable</strong><span>{modelError}</span></div>
            <button type="button" aria-label="Retry loading model" onClick={() => { setModel(null); setModelError(''); setModelAttempt((attempt) => attempt + 1) }}><RotateCcw size={17} /></button>
          </div>
        )}

        {activeTab === 'overview' && (
          <div className="view-stack">
            <section className="summary-strip" aria-label="Local assessment summary">
              <div className="summary-cell"><span>ASSESSED</span><b>{history.length}</b><small>on this device</small></div>
              <div className="summary-cell"><span>HIGH RISK</span><b>{highRiskCount}</b><small>score of 75+</small></div>
              <div className="summary-cell"><span>AVG. SCORE</span><b>{history.length ? `${averageRisk}%` : '—'}</b><small>local history</small></div>
            </section>

            <section className="start-panel">
              <div className="start-symbol"><Target size={23} /></div>
              <div className="start-copy"><span className="eyebrow">INDIVIDUAL REVIEW</span><h2>Score an approved deal</h2><p>Review the model’s cancellation-risk estimate alongside human judgment.</p></div>
              <button className="primary-button" type="button" disabled={!model} onClick={openAssessment}>Start assessment <ArrowRight size={17} /></button>
            </section>

            <section className="content-section">
              <div className="section-heading"><div><span className="eyebrow">ON THIS DEVICE</span><h2>Recent assessments</h2></div><button className="text-action" type="button" onClick={() => setActiveTab('history')}>View all <ArrowRight size={15} /></button></div>
              {history.length ? <AssessmentList records={history.slice(0, 4)} /> : <div className="empty-state"><div className="empty-mark"><Activity size={20} /></div><div><strong>No assessments yet</strong><span>Your results will appear here after scoring a deal.</span></div></div>}
            </section>

            <div className="decision-note"><ShieldCheck size={17} /><span>Decision support only. Every score requires authorized human review.</span></div>
          </div>
        )}

        {activeTab === 'assessment' && (
          <div className="view-stack">
            {latest && <RiskResult record={latest} />}
            <form className="assessment-form" onSubmit={submitAssessment}>
              {section('Deal details', <div className="field-grid">
                {numericFields.filter((field) => field.section === 'deal').map(numberField)}
                {categoricalFields.filter((field) => field.section === 'deal').map(selectField)}
              </div>, <BadgeCheck size={17} />)}
              {section('Financial terms', <div className="field-grid">
                {numericFields.filter((field) => field.section === 'terms').map(numberField)}
                {categoricalFields.filter((field) => field.section === 'terms').map(selectField)}
              </div>, <Gauge size={17} />)}
              {section('Ownership & structure', <>
                <div className="field-grid ownership-fields">{numericFields.filter((field) => field.section === 'ownership').map(numberField)}</div>
                <div className="toggle-list">{booleanFields.map(toggleField)}</div>
              </>, <ShieldCheck size={17} />)}
              {formError && <p className="form-error" role="alert">{formError}</p>}
              <button className="primary-button score-button" type="submit" disabled={!model}>
                {model ? <><Target size={17} /> Score on this device</> : <><LoaderCircle className="spin" size={17} /> Loading local model</>}
              </button>
              <p className="form-footnote">This assessment runs locally. No deal inputs are sent to a server.</p>
            </form>
          </div>
        )}

        {activeTab === 'history' && (
          <div className="view-stack">
            <section className="content-section history-section">
              <div className="section-heading"><div><span className="eyebrow">SAVED LOCALLY</span><h2>{history.length} {history.length === 1 ? 'assessment' : 'assessments'}</h2></div><button className="icon-action" type="button" aria-label="Clear assessment history" disabled={!history.length} onClick={clearHistory}><Trash2 size={17} /></button></div>
              {history.length ? <AssessmentList records={history} /> : <div className="empty-state"><div className="empty-mark"><Clock3 size={20} /></div><div><strong>History is empty</strong><span>New assessments are saved on this device.</span></div></div>}
            </section>
            <div className="decision-note"><Smartphone size={17} /><span>History stays in this app on this device and is not synced.</span></div>
          </div>
        )}
      </main>

      <nav className="bottom-nav" aria-label="Main navigation">
        <NavButton active={activeTab === 'overview'} label="Overview" icon={<House size={19} />} onClick={() => setActiveTab('overview')} />
        <NavButton active={activeTab === 'assessment'} label="Assess" icon={<Target size={19} />} onClick={openAssessment} />
        <NavButton active={activeTab === 'history'} label="History" icon={<Clock3 size={19} />} onClick={() => setActiveTab('history')} />
      </nav>
    </div>
  )
}

function AssessmentList({ records }: { records: AssessmentRecord[] }) {
  return (
    <div className="assessment-list">
      {records.map((record) => (
        <article className="assessment-row" key={record.id}>
          <div className={`risk-dot risk-${record.risk_band.toLowerCase()}`} />
          <div className="assessment-row-main"><strong>{record.country} <span>·</span> {record.program}</strong><small>{money(record.amount)} <i /> {timeLabel(record.assessedAt)}</small></div>
          <div className="assessment-row-score"><b>{record.risk_score}</b><small>{record.risk_band}</small></div>
        </article>
      ))}
    </div>
  )
}

function RiskResult({ record }: { record: AssessmentRecord }) {
  return (
    <section className={`risk-result risk-result-${record.risk_band.toLowerCase()}`} aria-live="polite">
      <div className="result-topline"><span>LOCAL MODEL RESULT</span><span>{timeLabel(record.assessedAt)}</span></div>
      <div className="result-main"><div><span className="result-label">CANCELLATION RISK</span><strong>{record.risk_score}<small>/100</small></strong></div><div className="result-band"><span>{record.risk_band} risk</span><b>{(record.cancellation_probability * 100).toFixed(1)}%</b><small>estimated probability</small></div></div>
      <div className="probability-track"><i style={{ width: `${record.risk_score}%` }} /></div>
      <div className="result-footer"><span>Human review required</span><span>RF · 300 TREES</span></div>
    </section>
  )
}

function NavButton({ active, label, icon, onClick }: { active: boolean; label: string; icon: ReactNode; onClick: () => void }) {
  return <button type="button" className={`nav-button ${active ? 'active' : ''}`} aria-current={active ? 'page' : undefined} onClick={onClick}>{icon}<span>{label}</span></button>
}

export default MobileApp