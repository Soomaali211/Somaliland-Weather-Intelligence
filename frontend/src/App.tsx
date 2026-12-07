import { useEffect, useMemo, useRef, useState } from 'react'
import maplibregl, { Map as MapLibreMap } from 'maplibre-gl'
import { Area, AreaChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { Activity, AlertTriangle, CalendarDays, Cloud, CloudRain, Download, Droplets, Layers, MapPin, Menu, RefreshCw, Search, Settings2, Thermometer, Wind, X } from 'lucide-react'

const API = import.meta.env.VITE_API_BASE || 'http://localhost:8000'
type Forecast = { source:string; retrieved_at_utc:string; coordinates:{latitude:number;longitude:number}; hourly:Record<string, any>; daily:Record<string, any>; units:Record<string,string> }
const places = [
  {name:'Hargeisa', lat:9.56, lon:44.06}, {name:'Berbera',lat:10.44,lon:45.02},
  {name:'Borama',lat:9.94,lon:43.18}, {name:'Burao',lat:9.52,lon:45.53},
  {name:'Erigavo',lat:10.62,lon:47.37}, {name:'Las Anod',lat:8.48,lon:47.36},
  {name:'Zeila',lat:11.35,lon:43.47}, {name:'Oodweyne',lat:9.41,lon:45.06}
]
const layers = [
  {id:'precipitation',label:'Precipitation',unit:'mm',icon:CloudRain},
  {id:'temperature_2m',label:'Temperature',unit:'°C',icon:Thermometer},
  {id:'wind_speed_10m',label:'Wind speed',unit:'km/h',icon:Wind},
  {id:'relative_humidity_2m',label:'Humidity',unit:'%',icon:Droplets},
  {id:'cloud_cover',label:'Cloud cover',unit:'%',icon:Cloud}
]
function fmt(v:any, digits=1){ return typeof v==='number' ? v.toFixed(digits) : '—' }
function App(){
  const mapNode=useRef<HTMLDivElement|null>(null), mapRef=useRef<MapLibreMap|null>(null)
  const [selected,setSelected]=useState(places[0])
  const [forecast,setForecast]=useState<Forecast|null>(null)
  const [loading,setLoading]=useState(false)
  const [error,setError]=useState('')
  const [layer,setLayer]=useState('precipitation')
  const [days,setDays]=useState(7)
  const [tab,setTab]=useState('overview')
  const [mobileMenu,setMobileMenu]=useState(false)
  const [query,setQuery]=useState('')
  const [showSource,setShowSource]=useState(false)

  const load=async(lat=selected.lat,lon=selected.lon)=>{
    setLoading(true);setError('')
    try{
      const r=await fetch(`${API}/api/v1/weather/forecast?latitude=${lat}&longitude=${lon}&days=${days}`)
      const j=await r.json()
      if(!r.ok) throw new Error(j.detail||'Weather request failed')
      setForecast(j)
    }catch(e:any){setError(e.message||'Unable to load forecast')}
    finally{setLoading(false)}
  }
  useEffect(()=>{load(selected.lat,selected.lon)},[selected,days])
  useEffect(()=>{
    if(!mapNode.current||mapRef.current)return
    const map=new maplibregl.Map({
      container:mapNode.current,
      style:{version:8,sources:{osm:{type:'raster',tiles:['https://tile.openstreetmap.org/{z}/{x}/{y}.png'],tileSize:256,attribution:'© OpenStreetMap contributors'}},layers:[{id:'osm',type:'raster',source:'osm'}]},
      center:[44.5,9.5],zoom:6.1,minZoom:4,maxZoom:13
    })
    map.addControl(new maplibregl.NavigationControl(),'top-right')
    map.on('click',e=>{
      const {lat,lng}=e.lngLat
      if(lat>=7.5&&lat<=12.5&&lng>=42&&lng<=50.5){
        setSelected({name:`Selected point (${lat.toFixed(2)}, ${lng.toFixed(2)})`,lat,lon:lng})
      }
    })
    mapRef.current=map
    return ()=>{map.remove();mapRef.current=null}
  },[])
  useEffect(()=>{
    const map=mapRef.current
    if(!map)return
    const marker=new maplibregl.Marker({color:'#18a879'}).setLngLat([selected.lon,selected.lat]).addTo(map)
    map.flyTo({center:[selected.lon,selected.lat],zoom:7.3,duration:700})
    return ()=>{marker.remove()}
  },[selected])
  const daily=forecast?.daily
  const chart=useMemo(()=>daily?.time?.map((t:string,i:number)=>({day:new Date(t+'T12:00:00').toLocaleDateString('en',{weekday:'short'}),rain:daily.precipitation_sum?.[i]??0,max:daily.temperature_2m_max?.[i],min:daily.temperature_2m_min?.[i]}))||[],[daily])
  const currentHour=forecast?.hourly?.time?.[0]
  const hourly=forecast?.hourly
  const activeLayer=layers.find(x=>x.id===layer)!
  const latest=forecast?.retrieved_at_utc?new Date(forecast.retrieved_at_utc).toLocaleString():'Not available'
  const filtered=places.filter(p=>p.name.toLowerCase().includes(query.toLowerCase()))
  const printReport=()=>window.print()
  return <div className="app-shell">
    <aside className={`sidebar ${mobileMenu?'open':''}`}>
      <div className="brand"><div className="brand-mark"><Activity size={21}/></div><div><b>SWI</b><small>WEATHER INTELLIGENCE</small></div><button className="mobile-close" onClick={()=>setMobileMenu(false)}><X/></button></div>
      <div className="side-label">WORKSPACE</div>
      {['overview','weather','climate','analysis','reports'].map((t,i)=><button key={t} className={`nav-item ${tab===t?'active':''}`} onClick={()=>{setTab(t);setMobileMenu(false)}}><span>{[Activity,CloudRain,Layers,MapPin,Download][i] && (()=>{const I=[Activity,CloudRain,Layers,MapPin,Download][i];return <I size={18}/>})()}</span>{['Overview','Weather forecast','Climate monitoring','GIS analysis','Reports'][i]}</button>)}
      <div className="side-bottom"><div className="status-dot"/> <span>Weather services</span><b>LIVE</b><small>Open data connection</small></div>
    </aside>
    <main className="main">
      <header className="topbar"><button className="hamb" onClick={()=>setMobileMenu(true)}><Menu/></button><div className="crumb">Somaliland <span>/</span> {tab.replace('-',' ')}</div><div className="top-actions"><span className="live-pill"><i/> DATA CONNECTED</span><button className="icon-btn" onClick={()=>load()} title="Refresh"><RefreshCw size={17}/></button><button className="icon-btn" onClick={()=>setShowSource(!showSource)} title="Data source"><Settings2 size={17}/></button></div></header>
      <div className="content">
        <section className="page-heading"><div><div className="eyebrow">NATIONAL WEATHER & CLIMATE PLATFORM</div><h1>{tab==='overview'?'Weather overview':tab==='weather'?'Weather forecast':tab==='climate'?'Climate monitoring':tab==='analysis'?'GIS analysis':'Weather bulletins'}</h1><p>Interactive weather intelligence for Somaliland</p></div><button className="primary-btn" onClick={printReport}><Download size={16}/> Export bulletin</button></section>
        {error&&<div className="error"><AlertTriangle size={17}/>{error}. Check API connectivity and try again.</div>}
        {showSource&&<div className="source-box"><b>Data provenance</b><p>Provider: {forecast?.source||'Open-Meteo'} · Retrieved: {latest}</p><p>Forecast data are model estimates, not observed measurements. Review provider terms before public or commercial deployment.</p><a href="https://open-meteo.com/en/terms" target="_blank">Open-Meteo API terms ↗</a></div>}
        <div className="metric-grid">
          <Metric icon={<CloudRain/>} label="TODAY PRECIPITATION" value={fmt(daily?.precipitation_sum?.[0])} unit="mm" sub="Daily forecast total"/>
          <Metric icon={<Thermometer/>} label="MAX TEMPERATURE" value={fmt(daily?.temperature_2m_max?.[0])} unit="°C" sub="Forecast maximum"/>
          <Metric icon={<Wind/>} label="MAX WIND SPEED" value={fmt(daily?.wind_speed_10m_max?.[0],0)} unit="km/h" sub="Daily maximum"/>
          <Metric icon={<Droplets/>} label="RAIN PROBABILITY" value={fmt(daily?.precipitation_probability_max?.[0],0)} unit="%" sub="Maximum daily probability"/>
        </div>
        <div className="workspace-grid">
          <section className="panel map-panel">
            <div className="panel-head"><div><h2>Interactive weather map</h2><p>Click anywhere within the monitoring area to query a forecast point</p></div><span className="map-tag"><span/> MAP VIEW</span></div>
            <div className="map-tools"><div className="search-wrap"><Search size={15}/><input placeholder="Find a town..." value={query} onChange={e=>setQuery(e.target.value)}/>{query&&<div className="search-results">{filtered.map(p=><button key={p.name} onClick={()=>{setSelected(p);setQuery('')}}>{p.name}</button>)}</div>}</div><select value={layer} onChange={e=>setLayer(e.target.value)}>{layers.map(l=><option key={l.id} value={l.id}>{l.label}</option>)}</select></div>
            <div className="map-wrap"><div ref={mapNode} className="map" /><div className="map-caption"><b>{selected.name}</b><span>{selected.lat.toFixed(3)}°N · {selected.lon.toFixed(3)}°E</span></div><div className="map-legend"><b>{activeLayer.label}</b><div className="legend-gradient"/><div className="legend-labels"><span>Low</span><span>High</span></div><small>Point forecast values are shown in the details panel; this basemap is not a weather raster.</small></div></div>
            <div className="map-foot"><span><i className="green-dot"/> Selected forecast location</span><span>© OpenStreetMap contributors</span></div>
          </section>
          <section className="panel detail-panel"><div className="panel-head"><div><h2>Location forecast</h2><p>{selected.name}</p></div><button className="refresh-btn" onClick={()=>load()}><RefreshCw size={15}/></button></div>
            {loading?<div className="loading">Loading forecast…</div>:<><div className="location-date"><CalendarDays size={15}/>{currentHour?new Date(currentHour).toLocaleString():'Forecast unavailable'}</div><div className="big-temp">{fmt(hourly?.temperature_2m?.[0],0)}<sup>°C</sup></div><div className="condition">Provider forecast · first available hourly step</div><div className="detail-list"><Detail icon={<Droplets/>} label="Precipitation" value={`${fmt(hourly?.precipitation?.[0])} mm`}/><Detail icon={<Wind/>} label="Wind" value={`${fmt(hourly?.wind_speed_10m?.[0],0)} km/h`}/><Detail icon={<Cloud/>} label="Cloud cover" value={`${fmt(hourly?.cloud_cover?.[0],0)}%`}/><Detail icon={<Activity/>} label="Humidity" value={`${fmt(hourly?.relative_humidity_2m?.[0],0)}%`}/></div></>}
            <div className="provider-note">Source: Open-Meteo · Forecast estimate, not a station observation.</div>
          </section>
        </div>
        <div className="lower-grid">
          <section className="panel chart-panel"><div className="panel-head"><div><h2>7-day rainfall outlook</h2><p>Forecast precipitation accumulation</p></div><select value={days} onChange={e=>setDays(Number(e.target.value))}><option value={7}>7 days</option><option value={10}>10 days</option><option value={14}>14 days</option><option value={16}>16 days</option></select></div><div className="chart"><ResponsiveContainer width="100%" height="100%"><AreaChart data={chart}><defs><linearGradient id="rainFill" x1="0" y1="0" x2="0" y2="1"><stop offset="0%" stopColor="#20a77b" stopOpacity={.3}/><stop offset="100%" stopColor="#20a77b" stopOpacity={0}/></linearGradient></defs><CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#e9eef2"/><XAxis dataKey="day" axisLine={false} tickLine={false}/><YAxis axisLine={false} tickLine={false}/><Tooltip/><Area type="monotone" dataKey="rain" name="Rain (mm)" stroke="#159b70" fill="url(#rainFill)" strokeWidth={2.5}/></AreaChart></ResponsiveContainer></div></section>
          <section className="panel daily-panel"><div className="panel-head"><div><h2>Daily forecast</h2><p>Temperature and rainfall by day</p></div></div><div className="daily-list">{chart.slice(0,7).map((d:any,i:number)=><div className="daily-row" key={d.day+i}><b>{d.day}</b><span className="rain-mini"><CloudRain size={14}/>{fmt(d.rain)} mm</span><span className="temp-range">{fmt(d.min,0)}° <i/> {fmt(d.max,0)}°</span></div>)}</div></section>
        </div>
        <footer>SWI · Somaliland Weather Intelligence <span>Open-source-first platform · Forecast data attribution: Open-Meteo</span></footer>
      </div>
    </main>
  </div>
}
function Metric({icon,label,value,unit,sub}:any){return <div className="metric-card"><div className="metric-icon">{icon}</div><div className="metric-label">{label}</div><div className="metric-value">{value}<small>{unit}</small></div><div className="metric-sub">{sub}</div></div>}
function Detail({icon,label,value}:any){return <div className="detail-row"><span>{icon}{label}</span><b>{value}</b></div>}
export default App
