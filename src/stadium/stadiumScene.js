// src/stadium/stadiumScene.js
import * as THREE from 'three';
import { CAMP_NOU_CONFIG } from './campNouConfig.js';
import { buildPitchAndGoals } from './pitchBuilder.js';
import { buildCampNouBowlAndRoof } from './bowlAndRoofBuilder.js';
export {
  createFootballerRig,
  FootballerController,
  BallHolderNameplate
} from './footballerRig.js';
export { StadiumAudioEngine, COMMENTARY_BANK } from './stadiumAudio.js';
export { createBallMesh, BallPhysicsEngine, MatchActionController } from './ballPhysics.js';

export function setupCampNouScene(renderer, mode = 'night') {
  const scene = new THREE.Scene();
  const preset = CAMP_NOU_CONFIG.lighting[mode] || CAMP_NOU_CONFIG.lighting.night;
  scene.background = new THREE.Color(preset.sky);
  scene.fog = new THREE.FogExp2(preset.sky, 0.0018);

  const aspect =
    typeof window !== 'undefined' && window.innerHeight > 0
      ? window.innerWidth / window.innerHeight
      : 16 / 9;

  const camera = new THREE.PerspectiveCamera(42, aspect, 0.5, 450);
  // Classic PES broadcast angle
  camera.position.set(0, 34, 66);
  camera.lookAt(0, 0, -4);

  scene.add(new THREE.AmbientLight(0xffffff, preset.ambient));
  const dirLight = new THREE.DirectionalLight(0xfff7ed, preset.sun);
  dirLight.position.set(40, 75, 30);
  dirLight.castShadow = true;
  scene.add(dirLight);

  const { group: pitchGroup, updateBallShadow } = buildPitchAndGoals(CAMP_NOU_CONFIG);
  const { group: bowlGroup, updateCrowd } = buildCampNouBowlAndRoof(CAMP_NOU_CONFIG, mode);

  scene.add(pitchGroup, bowlGroup);

  function renderFrame(timeSec, ballPos, excitement = 0.25) {
    updateBallShadow(ballPos);
    updateCrowd(timeSec, excitement);
    if (ballPos) {
      camera.position.x = THREE.MathUtils.lerp(camera.position.x, ballPos.x * 0.45, 0.05);
      camera.lookAt(ballPos.x * 0.5, 0.8, ballPos.z * 0.4);
    }
    renderer.render(scene, camera);
  }

  return { scene, camera, renderFrame };
}

export function createCampNouStadium(scene, mode = 'night') {
  const preset = CAMP_NOU_CONFIG.lighting[mode] || CAMP_NOU_CONFIG.lighting.night;
  scene.background = new THREE.Color(preset.sky);
  scene.fog = new THREE.FogExp2(preset.sky, 0.0018);

  const ambientLight = new THREE.AmbientLight(0xffffff, preset.ambient);
  scene.add(ambientLight);

  const mainLight = new THREE.DirectionalLight(0xfff7ed, preset.sun);
  mainLight.position.set(40, 75, 30);
  mainLight.castShadow = true;
  mainLight.shadow.mapSize.set(2048, 2048);
  scene.add(mainLight);

  const { group: pitchGroup, updateBallShadow } = buildPitchAndGoals(CAMP_NOU_CONFIG);
  const { group: bowlGroup, updateCrowd } = buildCampNouBowlAndRoof(CAMP_NOU_CONFIG, mode);

  const stadiumGroup = new THREE.Group();
  stadiumGroup.name = 'SpotifyCampNouGroup';
  stadiumGroup.add(pitchGroup, bowlGroup);
  scene.add(stadiumGroup);

  return {
    stadiumGroup,
    update(timeSec, ballPos, excitement = 0.25) {
      updateBallShadow(ballPos);
      updateCrowd(timeSec, excitement);
    }
  };
}
