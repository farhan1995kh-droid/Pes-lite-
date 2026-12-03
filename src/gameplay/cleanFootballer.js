// src/gameplay/cleanFootballer.js
import * as THREE from 'three';

export function createCleanFootballer(jerseyHex = 0x004d98, accentHex = 0xfacc15) {
  const group = new THREE.Group();

  const kitMat = new THREE.MeshStandardMaterial({ color: jerseyHex, roughness: 0.5 });
  const trimMat = new THREE.MeshStandardMaterial({ color: accentHex, roughness: 0.5 });
  const skinMat = new THREE.MeshStandardMaterial({ color: 0xc68652, roughness: 0.55 });
  const shortMat = new THREE.MeshStandardMaterial({ color: 0x0f172a, roughness: 0.65 });

  // Torso (height ~0.55m)
  const torso = new THREE.Mesh(new THREE.CylinderGeometry(0.18, 0.16, 0.54, 12), kitMat);
  torso.position.y = 1.18;
  group.add(torso);

  // Collar band
  const collar = new THREE.Mesh(new THREE.CylinderGeometry(0.12, 0.12, 0.06, 12), trimMat);
  collar.position.y = 1.46;
  group.add(collar);

  // Head (clean sphere)
  const head = new THREE.Mesh(new THREE.SphereGeometry(0.13, 14, 14), skinMat);
  head.position.y = 1.62;
  group.add(head);

  // Left & Right Legs (shorts + lower leg)
  const leftLeg = new THREE.Mesh(new THREE.CylinderGeometry(0.075, 0.06, 0.88, 10), shortMat);
  leftLeg.position.set(-0.1, 0.46, 0);

  const rightLeg = new THREE.Mesh(new THREE.CylinderGeometry(0.075, 0.06, 0.88, 10), shortMat);
  rightLeg.position.set(0.1, 0.46, 0);

  group.add(leftLeg, rightLeg);
  group.scale.set(1, 1, 1);

  return { group, leftLeg, rightLeg, torso };
}
