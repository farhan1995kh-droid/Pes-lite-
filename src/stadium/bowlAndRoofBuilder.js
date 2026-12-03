// src/stadium/bowlAndRoofBuilder.js
import * as THREE from 'three';

export function buildCampNouBowlAndRoof(config = {}, mode = 'night') {
  const bowlCfg = config.bowl || {};
  const tiers = bowlCfg.tiers ?? 3;
  const baseRadiusX = bowlCfg.baseRadiusX ?? 68;
  const baseRadiusZ = bowlCfg.baseRadiusZ ?? 86;
  const tierHeight = bowlCfg.tierHeight ?? 9.5;
  const tierStepOut = bowlCfg.tierStepOut ?? 6.5;

  const homeColor = bowlCfg.homeColor ?? 0x004d98;
  const awayAccent = bowlCfg.awayAccent ?? 0xa50044;
  const neutralSeats = bowlCfg.neutralSeats ?? 0x1e293b;

  const group = new THREE.Group();
  group.name = 'SpotifyCampNouBowlAndRoof';

  const outerWallMat = new THREE.MeshStandardMaterial({
    color: 0xcbd5e1,
    roughness: 0.65,
    metalness: 0.1
  });

  const blaugranaBlueMat = new THREE.MeshStandardMaterial({
    color: homeColor,
    roughness: 0.75
  });

  const claretMat = new THREE.MeshStandardMaterial({
    color: awayAccent,
    roughness: 0.75
  });

  const crowdPositions = [];
  const crowdColors = [];
  const colorPalette = [
    new THREE.Color(homeColor),
    new THREE.Color(awayAccent),
    new THREE.Color(0xfbbf24), // Camp Nou gold/yellow accents
    new THREE.Color(neutralSeats),
    new THREE.Color(0xf8fafc)
  ];

  // Build 3-tier grand stands + seating rows + crowd blocks
  for (let t = 0; t < tiers; t++) {
    const rx = baseRadiusX + t * tierStepOut;
    const rz = baseRadiusZ + t * tierStepOut;
    const yBase = t * tierHeight;

    // Tier structural ring
    const ringGeo = new THREE.TorusGeometry(1, tierHeight * 0.48, 12, 72);
    ringGeo.rotateX(Math.PI / 2);
    ringGeo.scale(rx, 1, rz);

    const tierMat = t === 0 ? blaugranaBlueMat : t === 1 ? claretMat : outerWallMat;
    const tierMesh = new THREE.Mesh(ringGeo, tierMat);
    tierMesh.position.y = yBase + tierHeight * 0.45;
    tierMesh.receiveShadow = true;
    group.add(tierMesh);

    // Populate spectator seats along elliptical bowl perimeter
    const seatCount = 260 + t * 90;
    for (let i = 0; i < seatCount; i++) {
      const angle = (i / seatCount) * Math.PI * 2;
      const rowJitter = (Math.random() - 0.5) * 2.2;
      const sx = Math.cos(angle) * (rx + rowJitter);
      const sz = Math.sin(angle) * (rz + rowJitter);
      const sy = yBase + tierHeight * 0.92 + Math.random() * 1.4;

      crowdPositions.push(sx, sy, sz);

      // Blaugrana stripes around stands + supporter pockets
      const stripeBand = Math.floor(((angle + Math.PI) / (Math.PI * 2)) * 24) % 2;
      let chosen;
      if (Math.random() < 0.08) {
        chosen = colorPalette[2]; // Gold flash
      } else if (t === 2 && Math.sin(angle * 3) > 0.75) {
        chosen = colorPalette[1]; // Away/claret section
      } else {
        chosen = stripeBand === 0 ? colorPalette[0] : colorPalette[1];
      }
      crowdColors.push(chosen.r, chosen.g, chosen.b);
    }
  }

  // Instanced spectator mesh for high FPS on mobile
  const spectatorGeo = new THREE.BoxGeometry(0.75, 1.05, 0.75);
  const spectatorMat = new THREE.MeshStandardMaterial({
    roughness: 0.8,
    metalness: 0.05
  });
  const totalSpectators = crowdPositions.length / 3;
  const crowdInstanced = new THREE.InstancedMesh(spectatorGeo, spectatorMat, totalSpectators);

  const dummy = new THREE.Object3D();
  const baseMatrices = [];
  for (let i = 0; i < totalSpectators; i++) {
    const px = crowdPositions[i * 3];
    const py = crowdPositions[i * 3 + 1];
    const pz = crowdPositions[i * 3 + 2];

    dummy.position.set(px, py, pz);
    dummy.rotation.y = Math.atan2(-px, -pz);
    dummy.scale.set(1, 1, 1);
    dummy.updateMatrix();

    crowdInstanced.setMatrixAt(i, dummy.matrix);
    baseMatrices.push({ x: px, y: py, z: pz, ry: dummy.rotation.y });

    crowdInstanced.setColorAt(
      i,
      new THREE.Color(
        crowdColors[i * 3],
        crowdColors[i * 3 + 1],
        crowdColors[i * 3 + 2]
      )
    );
  }
  crowdInstanced.instanceMatrix.needsUpdate = true;
  if (crowdInstanced.instanceColor) crowdInstanced.instanceColor.needsUpdate = true;
  group.add(crowdInstanced);

  // Iconic cantilevered roof canopy ring above top tier
  const topY = tiers * tierHeight + 3.5;
  const roofRX = baseRadiusX + tiers * tierStepOut + 2.0;
  const roofRZ = baseRadiusZ + tiers * tierStepOut + 2.0;

  const roofGeo = new THREE.RingGeometry(roofRX * 0.78, roofRX * 1.04, 72);
  roofGeo.rotateX(-Math.PI / 2);
  roofGeo.scale(1, 1, roofRZ / roofRX);
  const roofMat = new THREE.MeshStandardMaterial({
    color: 0xe2e8f0,
    roughness: 0.4,
    metalness: 0.35,
    side: THREE.DoubleSide
  });
  const roofMesh = new THREE.Mesh(roofGeo, roofMat);
  roofMesh.position.y = topY;
  group.add(roofMesh);

  // Stadium floodlight clusters mounted along upper rim
  const floodIntensity =
    config.lighting?.[mode]?.floodIntensity ?? (mode === 'night' ? 2.6 : 0.6);
  const floodMat = new THREE.MeshBasicMaterial({ color: 0xfef9c3 });
  const floodPositions = [
    [-46, topY - 1.5, -62],
    [46, topY - 1.5, -62],
    [-46, topY - 1.5, 62],
    [46, topY - 1.5, 62]
  ];

  floodPositions.forEach(([fx, fy, fz]) => {
    const lampPanel = new THREE.Mesh(new THREE.BoxGeometry(10, 2.2, 1.2), floodMat);
    lampPanel.position.set(fx, fy, fz);
    lampPanel.lookAt(0, 0, 0);
    group.add(lampPanel);

    const pointLight = new THREE.PointLight(0xfffbeb, floodIntensity * 35, 160, 1.4);
    pointLight.position.set(fx, fy - 2, fz);
    group.add(pointLight);
  });

  function updateCrowd(time = 0, excitement = 0.25) {
    const waveAmp = 0.25 + excitement * 1.4;
    for (let i = 0; i < totalSpectators; i++) {
      const m = baseMatrices[i];
      const angle = Math.atan2(m.z, m.x);
      const wave = Math.sin(angle * 6 - time * 4.5 + i * 0.05) * waveAmp;
      dummy.position.set(m.x, m.y + Math.max(0, wave), m.z);
      dummy.rotation.set(0, m.ry, 0);
      dummy.scale.set(1, 1 + Math.max(0, wave * 0.12), 1);
      dummy.updateMatrix();
      crowdInstanced.setMatrixAt(i, dummy.matrix);
    }
    crowdInstanced.instanceMatrix.needsUpdate = true;
  }

  return { group, updateCrowd };
}
