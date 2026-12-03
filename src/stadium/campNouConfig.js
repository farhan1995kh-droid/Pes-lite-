// src/stadium/campNouConfig.js
// Spotify Camp Nou dimensions, 3-tier elliptical bowl geometry, lighting presets & PES broadcast cameras.

export const CAMP_NOU_CONFIG = {
  pitch: {
    width: 68,
    length: 105,
    stripeCount: 18,
    goalWidth: 7.32,
    goalHeight: 2.44,
    goalDepth: 2.5,
    turfDark: '#166a2e',
    turfLight: '#1f8039',
    apronColor: 0x0d2142
  },
  bowl: {
    tiers: 3,
    baseRadiusX: 66,
    baseRadiusZ: 84,
    tierHeight: 9.5,
    tierStepOut: 6.5,
    segments: 72,
    homeColor: 0x004d98,   // Blaugrana blue
    awayAccent: 0xa50044,  // Claret accent
    goldAccent: 0xedbb00,  // Camp Nou gold ribbon
    neutralSeats: 0x1e293b,
    crowdInstances: 2400
  },
  roof: {
    innerScale: 0.90,
    outerScale: 1.24,
    elevationOffset: 3.8,
    ribCount: 28,
    color: 0x162238
  },
  lighting: {
    night: {
      sky: 0x070d19,
      fogDensity: 0.0022,
      ambient: 0.45,
      sun: 1.4,
      sunColor: 0xfff7ed,
      sunPos: [45, 75, 35],
      floodIntensity: 2.6,
      turfTint: 0xffffff
    },
    afternoon: {
      sky: 0xc27848,
      fogDensity: 0.0018,
      ambient: 0.68,
      sun: 1.95,
      sunColor: 0xffd59e,
      sunPos: [70, 38, 42],
      floodIntensity: 1.1,
      turfTint: 0xfff3e0
    },
    day: {
      sky: 0x7dd3fc,
      fogDensity: 0.0012,
      ambient: 0.85,
      sun: 2.2,
      sunColor: 0xffffff,
      sunPos: [40, 88, 30],
      floodIntensity: 0.5,
      turfTint: 0xffffff
    }
  },
  cameraPresets: {
    broadcast:   { label: 'Broadcast (PES Classic)', fov: 38, height: 28, backDist: 56, lateralSkew: 0.14 },
    dynamicWide: { label: 'Dynamic Wide',            fov: 42, height: 32, backDist: 62, lateralSkew: 0.07 },
    closeAction: { label: 'Close Action / Set-Piece', fov: 36, height: 19, backDist: 38, lateralSkew: 0.18 },
    highTactical:{ label: 'High Tactical',           fov: 44, height: 48, backDist: 54, lateralSkew: 0.0 }
  }
};
