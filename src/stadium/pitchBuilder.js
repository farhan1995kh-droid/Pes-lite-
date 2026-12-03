// src/stadium/pitchBuilder.js
import * as THREE from 'three';

function createStripedGrassTexture(stripeCount = 18) {
  if (typeof document === 'undefined') return null;
  const width = 1024;
  const height = 1024;
  const canvas = document.createElement('canvas');
  canvas.width = width;
  canvas.height = height;
  const ctx = canvas.getContext('2d');
  if (!ctx) return null;

  const stripeHeight = height / stripeCount;
  for (let i = 0; i < stripeCount; i++) {
    ctx.fillStyle = i % 2 === 0 ? '#2e7d32' : '#388e3c';
    ctx.fillRect(0, i * stripeHeight, width, stripeHeight);
  }

  // Subtle turf grain so close/broadcast shots don't look flat
  for (let i = 0; i < 9000; i++) {
    const x = Math.random() * width;
    const y = Math.random() * height;
    ctx.fillStyle =
      Math.random() > 0.5
        ? 'rgba(255, 255, 255, 0.04)'
        : 'rgba(10, 35, 12, 0.06)';
    ctx.fillRect(x, y, 2, 2);
  }

  const tex = new THREE.CanvasTexture(canvas);
  tex.colorSpace = THREE.SRGBColorSpace;
  tex.anisotropy = 4;
  return tex;
}

function buildPitchLines(group, pitchW, pitchL) {
  const lineMat = new THREE.MeshBasicMaterial({
    color: 0xf8fafc,
    side: THREE.DoubleSide
  });
  const lineThickness = 0.18;
  const yPos = 0.03;

  const addLine = (w, l, x, z) => {
    const geo = new THREE.PlaneGeometry(w, l);
    geo.rotateX(-Math.PI / 2);
    const mesh = new THREE.Mesh(geo, lineMat);
    mesh.position.set(x, yPos, z);
    group.add(mesh);
  };

  const halfW = pitchW / 2;
  const halfL = pitchL / 2;

  // Touchlines & goal lines
  addLine(pitchW + lineThickness, lineThickness, 0, -halfL);
  addLine(pitchW + lineThickness, lineThickness, 0, halfL);
  addLine(lineThickness, pitchL, -halfW, 0);
  addLine(lineThickness, pitchL, halfW, 0);

  // Halfway line
  addLine(pitchW, lineThickness, 0, 0);

  // Center circle ring
  const centerRingGeo = new THREE.RingGeometry(9.15 - lineThickness, 9.15, 64);
  centerRingGeo.rotateX(-Math.PI / 2);
  const centerRing = new THREE.Mesh(centerRingGeo, lineMat);
  centerRing.position.set(0, yPos, 0);
  group.add(centerRing);

  // Center spot
  const spotGeo = new THREE.CircleGeometry(0.32, 20);
  spotGeo.rotateX(-Math.PI / 2);
  const centerSpot = new THREE.Mesh(spotGeo, lineMat);
  centerSpot.position.set(0, yPos + 0.005, 0);
  group.add(centerSpot);

  // Penalty boxes (16.5m deep x 40.32m wide) & 6-yard boxes (5.5m x 18.32m)
  const penDepth = 16.5;
  const penWidth = 40.32;
  const sixDepth = 5.5;
  const sixWidth = 18.32;

  [-1, 1].forEach((dir) => {
    const goalLineZ = dir * halfL;
    const penFrontZ = dir * (halfL - penDepth);
    const sixFrontZ = dir * (halfL - sixDepth);

    // Penalty box front & sides
    addLine(penWidth + lineThickness, lineThickness, 0, penFrontZ);
    addLine(lineThickness, penDepth, -penWidth / 2, goalLineZ - dir * (penDepth / 2));
    addLine(lineThickness, penDepth, penWidth / 2, goalLineZ - dir * (penDepth / 2));

    // Six-yard box front & sides
    addLine(sixWidth + lineThickness, lineThickness, 0, sixFrontZ);
    addLine(lineThickness, sixDepth, -sixWidth / 2, goalLineZ - dir * (sixDepth / 2));
    addLine(lineThickness, sixDepth, sixWidth / 2, goalLineZ - dir * (sixDepth / 2));

    // Penalty spot (11m from goal line)
    const penSpot = new THREE.Mesh(spotGeo, lineMat);
    penSpot.position.set(0, yPos + 0.005, goalLineZ - dir * 11);
    group.add(penSpot);
  });
}

function buildGoal(zPos, facingSign) {
  const goalGroup = new THREE.Group();
  const goalWidth = 7.32;
  const goalHeight = 2.44;
  const goalDepth = 2.1;
  const postRadius = 0.08;

  const postMat = new THREE.MeshStandardMaterial({
    color: 0xffffff,
    roughness: 0.25,
    metalness: 0.2
  });

  // Left & right posts
  const postGeo = new THREE.CylinderGeometry(postRadius, postRadius, goalHeight, 16);
  const leftPost = new THREE.Mesh(postGeo, postMat);
  leftPost.position.set(-goalWidth / 2, goalHeight / 2, 0);
  leftPost.castShadow = true;

  const rightPost = new THREE.Mesh(postGeo, postMat);
  rightPost.position.set(goalWidth / 2, goalHeight / 2, 0);
  rightPost.castShadow = true;

  // Crossbar
  const barGeo = new THREE.CylinderGeometry(postRadius, postRadius, goalWidth + postRadius * 2, 16);
  barGeo.rotateZ(Math.PI / 2);
  const crossbar = new THREE.Mesh(barGeo, postMat);
  crossbar.position.set(0, goalHeight, 0);
  crossbar.castShadow = true;

  goalGroup.add(leftPost, rightPost, crossbar);

  // Net mesh (back + top + two sides)
  const netMat = new THREE.MeshBasicMaterial({
    color: 0xf1f5f9,
    wireframe: true,
    transparent: true,
    opacity: 0.48
  });

  const backNet = new THREE.Mesh(
    new THREE.PlaneGeometry(goalWidth, goalHeight, 24, 10),
    netMat
  );
  backNet.position.set(0, goalHeight / 2, facingSign * goalDepth);
  if (facingSign < 0) backNet.rotation.y = Math.PI;

  const topNet = new THREE.Mesh(
    new THREE.PlaneGeometry(goalWidth, goalDepth, 24, 8),
    netMat
  );
  topNet.rotation.x = Math.PI / 2;
  topNet.position.set(0, goalHeight, facingSign * (goalDepth / 2));

  const sideGeo = new THREE.PlaneGeometry(goalDepth, goalHeight, 8, 10);
  const leftNet = new THREE.Mesh(sideGeo, netMat);
  leftNet.rotation.y = Math.PI / 2;
  leftNet.position.set(-goalWidth / 2, goalHeight / 2, facingSign * (goalDepth / 2));

  const rightNet = new THREE.Mesh(sideGeo, netMat);
  rightNet.rotation.y = -Math.PI / 2;
  rightNet.position.set(goalWidth / 2, goalHeight / 2, facingSign * (goalDepth / 2));

  goalGroup.add(backNet, topNet, leftNet, rightNet);
  goalGroup.position.set(0, 0, zPos);
  return goalGroup;
}

export function buildPitchAndGoals(config = {}) {
  const pitchW = config.pitch?.width ?? 68;
  const pitchL = config.pitch?.length ?? 105;
  const stripeCount = config.pitch?.stripeCount ?? 18;

  const group = new THREE.Group();
  group.name = 'PitchAndGoalsGroup';

  // Outer surround apron
  const surroundGeo = new THREE.BoxGeometry(pitchW + 16, 0.4, pitchL + 16);
  const surroundMat = new THREE.MeshStandardMaterial({
    color: 0x1b5e20,
    roughness: 0.85
  });
  const surround = new THREE.Mesh(surroundGeo, surroundMat);
  surround.position.y = -0.22;
  surround.receiveShadow = true;
  group.add(surround);

  // Striped pitch turf
  const grassTex = createStripedGrassTexture(stripeCount);
  const pitchGeo = new THREE.PlaneGeometry(pitchW, pitchL);
  pitchGeo.rotateX(-Math.PI / 2);
  const pitchMat = new THREE.MeshStandardMaterial({
    map: grassTex,
    color: grassTex ? 0xffffff : 0x2e7d32,
    roughness: 0.72,
    metalness: 0.04
  });
  const pitchMesh = new THREE.Mesh(pitchGeo, pitchMat);
  pitchMesh.position.y = 0.01;
  pitchMesh.receiveShadow = true;
  group.add(pitchMesh);

  buildPitchLines(group, pitchW, pitchL);

  // North & South goals
  group.add(buildGoal(-pitchL / 2, -1));
  group.add(buildGoal(pitchL / 2, 1));

  // Ball ground shadow indicator (always sits on turf y = 0.035)
  const shadowGeo = new THREE.CircleGeometry(0.45, 24);
  shadowGeo.rotateX(-Math.PI / 2);
  const shadowMat = new THREE.MeshBasicMaterial({
    color: 0x05080f,
    transparent: true,
    opacity: 0.52,
    depthWrite: false
  });
  const ballShadow = new THREE.Mesh(shadowGeo, shadowMat);
  ballShadow.position.set(0, 0.035, 0);
  group.add(ballShadow);

  function updateBallShadow(ballPos) {
    if (!ballPos) return;
    const height = Math.max(0, ballPos.y || 0);
    // Higher ball = slightly softer/smaller shadow on ground
    const scale = Math.max(0.45, 1.15 - height * 0.06);
    ballShadow.position.set(ballPos.x, 0.035, ballPos.z);
    ballShadow.scale.set(scale, scale, 1);
    ballShadow.material.opacity = Math.max(0.18, 0.55 - height * 0.03);
  }

  return { group, updateBallShadow };
}
