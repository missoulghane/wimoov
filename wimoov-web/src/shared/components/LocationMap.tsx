import { useEffect } from 'react'
import { renderToStaticMarkup } from 'react-dom/server'
import { divIcon } from 'leaflet'
import { MapContainer, Marker, TileLayer, useMap, useMapEvents } from 'react-leaflet'
import PinDropIcon from '@mui/icons-material/PinDrop'
import 'leaflet/dist/leaflet.css'

interface LocationMapProps {
  latitude: number | null
  longitude: number | null
  onPick: (latitude: number, longitude: number) => void
}

// No default coordinates fall back to Casablanca, where Wimoov operates.
const DEFAULT_CENTER: [number, number] = [33.5731, -7.5898]
const DEFAULT_ZOOM = 12
const PICKED_ZOOM = 15

// Avoids Leaflet's default marker PNGs, which don't resolve correctly under
// Vite's bundler without extra config — a div icon built from an existing MUI
// icon needs no asset handling and stays visually consistent with the rest of
// the admin UI (same icon used for "Arrêts" in the nav menu).
const markerIcon = divIcon({
  html: renderToStaticMarkup(<PinDropIcon color="error" sx={{ fontSize: 36 }} />),
  className: '',
  iconSize: [36, 36],
  iconAnchor: [18, 36],
})

function ClickHandler({ onPick }: { onPick: (latitude: number, longitude: number) => void }) {
  useMapEvents({
    click: (event) => onPick(event.latlng.lat, event.latlng.lng),
  })
  return null
}

function RecenterOnChange({ latitude, longitude }: { latitude: number; longitude: number }) {
  const map = useMap()
  useEffect(() => {
    map.flyTo([latitude, longitude], Math.max(map.getZoom(), PICKED_ZOOM))
  }, [map, latitude, longitude])
  return null
}

export function LocationMap({ latitude, longitude, onPick }: LocationMapProps) {
  const hasPosition = latitude !== null && longitude !== null
  const center: [number, number] = hasPosition ? [latitude, longitude] : DEFAULT_CENTER

  return (
    <MapContainer
      center={center}
      zoom={DEFAULT_ZOOM}
      style={{ height: 320, width: '100%', borderRadius: 4 }}
    >
      <TileLayer
        attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
        url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
      />
      <ClickHandler onPick={onPick} />
      {hasPosition && (
        <>
          <Marker position={[latitude, longitude]} icon={markerIcon} />
          <RecenterOnChange latitude={latitude} longitude={longitude} />
        </>
      )}
    </MapContainer>
  )
}
