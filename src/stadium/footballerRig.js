// src/stadium/footballerRig.js
import * as THREE from 'three';

/**
 * Builds a slightly larger, more detailed adult footballer rig with realistic proportions,
 * kit striping, shorts/socks/boots contrast, and a compact ground shadow.
 */
export function createFootballerRig(options = {}) {
  const {
    jerseyColor = 0x004d98,
    accentColor = 0xfacc15,
    shortsColor = 0x0f172a,
    sockColor = 0xf8fafc,
    skinColor = 0xc68652,
    bootColor = 0x38bdf8,
    scale = 1.22
  } = options;

  const root = new THREE.Group();
  root.scale.setScalar(scale);

  const bodyGroup = new THREE.Group();
  root.add(bodyGroup);

  const jerseyMat = new THREE.MeshStandardMaterial({
    color: jerseyColor,
    roughness: 0.42,
    metalness: 0.06
  });
  const accentMat = new THREE.MeshStandardMaterial({
    color: accentColor,
    roughness: 0.48
  });
  const shortsMat = new THREE.MeshStandardMaterial({
    color: shortsColor,
    roughness: 0.58
  });
  const skinMat = new THREE.MeshStandardMaterial({
    color: skinColor,
    roughness: 0.52
  });
  const sockMat = new THREE.MeshStandardMaterial({
    color: sockColor,
    roughness: 0.62
  });
  const bootMat = new THREE.MeshStandardMaterial({
    color: bootColor,
    roughness: 0.32,
    metalness: 0.18
  });
  const hairMat = new THREE.MeshStandardMaterial({
    color: 0x111827,
    roughness: 0.72
  });

  // Pelvis / Shorts + waistband trim
  const pelvis = new THREE.Mesh(new THREE.BoxGeometry(0.46, 0.22, 0.27), shortsMat);
  pelvis.position.set(0, 0.94, 0);
  bodyGroup.add(pelvis);

  const waistBand = new THREE.Mesh(new THREE.BoxGeometry(0.47, 0.045, 0.28), accentMat);
  waistBand.position.set(0, 1.04, 0);
  bodyGroup.add(waistBand);

  // Torso + chest stripe + collar
  const torsoGroup = new THREE.Group();
  torsoGroup.position.set(0, 1.06, 0);
  bodyGroup.add(torsoGroup);

  const chest = new THREE.Mesh(new THREE.BoxGeometry(0.52, 0.48, 0.29), jerseyMat);
  chest.position.set(0, 0.24, 0);
  torsoGroup.add(chest);

  const centerStripe = new THREE.Mesh(new THREE.BoxGeometry(0.11, 0.46, 0.305), accentMat);
  centerStripe.position.set(0, 0.24, 0);
  torsoGroup.add(centerStripe);

  const collar = new THREE.Mesh(new THREE.BoxGeometry(0.54, 0.065, 0.31), accentMat);
  collar.position.set(0, 0.47, 0);
  torsoGroup.add(collar);

  // Neck + Head + Hair
  const headGroup = new THREE.Group();
  headGroup.position.set(0, 0.52, 0);
  torsoGroup.add(headGroup);

  const neck = new THREE.Mesh(new THREE.CylinderGeometry(0.068, 0.078, 0.08, 10), skinMat);
  neck.position.set(0, 0.02, 0);
  headGroup.add(neck);

  const headMesh = new THREE.Mesh(new THREE.SphereGeometry(0.132, 16, 16), skinMat);
  headMesh.position.set(0, 0.145, 0.005);
  headGroup.add(headMesh);

  const hair = new THREE.Mesh(
    new THREE.SphereGeometry(0.138, 16, 12, 0, Math.PI * 2, 0, Math.PI * 0.54),
    hairMat
  );
  hair.position.set(0, 0.15, -0.004);
  headGroup.add(hair);

  function buildLeg(isLeft) {
    const hipPivot = new THREE.Group();
    hipPivot.position.set(isLeft ? -0.125 : 0.125, 0.88, 0);

    const thigh = new THREE.Mesh(new THREE.BoxGeometry(0.15, 0.41, 0.16), shortsMat);
    thigh.position.set(0, -0.205, 0);
    hipPivot.add(thigh);

    const kneePivot = new THREE.Group();
    kneePivot.position.set(0, -0.41, 0);
    hipPivot.add(kneePivot);

    const shin = new THREE.Mesh(new THREE.BoxGeometry(0.125, 0.39, 0.135), sockMat);
    shin.position.set(0, -0.195, 0);
    kneePivot.add(shin);

    const boot = new THREE.Mesh(new THREE.BoxGeometry(0.135, 0.09, 0.26), bootMat);
    boot.position.set(0, -0.40, 0.055);
    kneePivot.add(boot);

    return { hipPivot, kneePivot, boot };
  }

  function buildArm(isLeft) {
    const shoulderPivot = new THREE.Group();
    shoulderPivot.position.set(isLeft ? -0.31 : 0.31, 0.42, 0);

    const sleeve = new THREE.Mesh(new THREE.BoxGeometry(0.115, 0.22, 0.125), jerseyMat);
    sleeve.position.set(0, -0.11, 0);
    shoulderPivot.add(sleeve);

    const forearm = new THREE.Mesh(new THREE.BoxGeometry(0.095, 0.25, 0.10), skinMat);
    forearm.position.set(0, -0.30, 0.025);
    shoulderPivot.add(forearm);

    return { shoulderPivot };
  }

  const leftLeg = buildLeg(true);
  const rightLeg = buildLeg(false);
  const leftArm = buildArm(true);
  const rightArm = buildArm(false);

  bodyGroup.add(leftLeg.hipPivot, rightLeg.hipPivot);
  torsoGroup.add(leftArm.shoulderPivot, rightArm.shoulderPivot);

  // Tight ground shadow directly under player's feet
  const shadowGeo = new THREE.CircleGeometry(0.28, 20);
  shadowGeo.rotateX(-Math.PI / 2);
  const shadowMat = new THREE.MeshBasicMaterial({
    color: 0x030712,
    transparent: true,
    opacity: 0.42,
    depthWrite: false
  });
  const contactShadow = new THREE.Mesh(shadowGeo, shadowMat);
  contactShadow.position.set(0, 0.025, 0);

  // Slide tackle turf spray
  const sprayCount = 12;
  const sprayGeo = new THREE.BoxGeometry(0.08, 0.06, 0.08);
  const sprayMat = new THREE.MeshStandardMaterial({ color: 0x4ade80, roughness: 0.85 });
  const sprayInstanced = new THREE.InstancedMesh(sprayGeo, sprayMat, sprayCount);
  sprayInstanced.visible = false;
  root.add(sprayInstanced);

  return {
    root,
    scale,
    contactShadow,
    bodyGroup,
    torsoGroup,
    headGroup,
    leftLeg,
    rightLeg,
    leftArm,
    rightArm,
    sprayInstanced,
    sprayCount
  };
}

export class FootballerController {
  constructor(rig, initialPos = { x: 0, z: 0 }, stats = {}) {
    this.rig = rig;
    this.pos = new THREE.Vector3(initialPos.x, 0, initialPos.z);
    this.vel = new THREE.Vector3(0, 0, 0);

    this.yaw = stats.initialYaw ?? 0;
    this.angularVel = 0;

    this.walkSpeed = stats.walkSpeed ?? 4.2;
    this.runSpeed = stats.runSpeed ?? 7.6;
    this.sprintSpeed = stats.sprintSpeed ?? 10.4;
    this.accelRate = stats.accelRate ?? 18.0;
    this.decelRate = stats.decelRate ?? 14.0;
    this.baseTurnRate = stats.turnRate ?? 8.5;
    this.ballControlRating = (stats.ballControl ?? 80) / 100;

    this.stamina = 1.0;
    this.stridePhase = Math.random() * Math.PI * 2;
    this.kickTimer = 0;
    this.kickFootRight = true;

    this.tackleTimer = 0;
    this.tackleDuration = 0.52;
    this.tackleCooldown = 0;
    this.tackleDir = new THREE.Vector3(0, 0, 1);

    this.touchCooldown = 0;
    this.hasBall = false;

    this._sprayDummy = new THREE.Object3D();

    this.syncTransform();
  }

  triggerSlideTackle(aimDir) {
    if (this.tackleTimer > 0 || this.tackleCooldown > 0) return false;

    const dir =
      aimDir && aimDir.lengthSq() > 0.001
        ? aimDir.clone().normalize()
        : new THREE.Vector3(Math.sin(this.yaw), 0, Math.cos(this.yaw));

    this.tackleDir.copy(dir);
    this.yaw = Math.atan2(dir.x, dir.z);
    this.tackleTimer = this.tackleDuration;
    this.tackleCooldown = 1.15;
    this.stamina = Math.max(0, this.stamina - 0.14);

    const slideSpeed = Math.max(this.vel.length() + 4.2, 10.8);
    this.vel.set(dir.x * slideSpeed, 0, dir.z * slideSpeed);
    this.rig.sprayInstanced.visible = true;
    return true;
  }

  triggerKick(useRightFoot = true) {
    this.kickTimer = 0.25;
    this.kickFootRight = useRightFoot;
  }

  updateBallInteraction(ball, dt) {
    if (!ball || !ball.pos || !ball.vel) return;
    if (this.touchCooldown > 0) {
      this.touchCooldown = Math.max(0, this.touchCooldown - dt);
    }

    const playerRadius = 0.48;
    const ballRadius = ball.radius ?? 0.115;
    const reachDist = playerRadius + ballRadius + 0.28;

    const footPos = new THREE.Vector3(
      this.pos.x + Math.sin(this.yaw) * 0.48,
      ball.pos.y,
      this.pos.z + Math.cos(this.yaw) * 0.48
    );

    const horizDist = Math.hypot(ball.pos.x - footPos.x, ball.pos.z - footPos.z);
    const isNearGround = ball.pos.y < 1.4;

    if (!isNearGround || horizDist > reachDist || this.touchCooldown > 0) {
      if (ball.owner === this) {
        this.hasBall = false;
      }
      return;
    }

    if (this.tackleTimer > 0) {
      ball.vel.x = this.tackleDir.x * 11.0 + (Math.random() - 0.5) * 3.0;
      ball.vel.z = this.tackleDir.z * 11.0 + (Math.random() - 0.5) * 3.0;
      ball.vel.y = Math.max(ball.vel.y, 1.4);
      ball.owner = null;
      this.hasBall = false;
      this.touchCooldown = 0.35;
      return;
    }

    const speed = this.vel.length();
    const controlSkill = this.ballControlRating;
    const heavyTouchFactor =
      Math.max(0, (speed - 5.5) / 6.0) * (1.0 - controlSkill * 0.65);

    const dribbleOffset = 0.58 + heavyTouchFactor * 0.55;
    const targetBallX = this.pos.x + Math.sin(this.yaw) * dribbleOffset;
    const targetBallZ = this.pos.z + Math.cos(this.yaw) * dribbleOffset;

    const cushion = 0.25 + controlSkill * 0.45;
    ball.vel.x = THREE.MathUtils.lerp(ball.vel.x, this.vel.x * 1.05, cushion);
    ball.vel.z = THREE.MathUtils.lerp(ball.vel.z, this.vel.z * 1.05, cushion);

    if (ball.pos.y > 0.15) {
      ball.vel.y = Math.min(ball.vel.y * -0.25, 0.5);
    }

    ball.pos.x = THREE.MathUtils.lerp(ball.pos.x, targetBallX, 0.45);
    ball.pos.z = THREE.MathUtils.lerp(ball.pos.z, targetBallZ, 0.45);

    ball.owner = this;
    this.hasBall = true;
    this.touchCooldown = 0.08;
  }

  update(dt, input = {}, ball = null, elapsedTime = 0) {
    const safeDt = Math.min(dt, 0.05);

    if (this.tackleCooldown > 0) {
      this.tackleCooldown = Math.max(0, this.tackleCooldown - safeDt);
    }

    if (this.tackleTimer > 0) {
      this.tackleTimer = Math.max(0, this.tackleTimer - safeDt);
      const progress = 1.0 - this.tackleTimer / this.tackleDuration;

      const friction = Math.exp(-3.4 * safeDt);
      this.vel.x *= friction;
      this.vel.z *= friction;

      this.pos.x += this.vel.x * safeDt;
      this.pos.z += this.vel.z * safeDt;

      this.updateBallInteraction(ball, safeDt);
      this.animateSlideTackle(progress, elapsedTime);
      this.syncTransform();
      return;
    }

    if (this.rig.sprayInstanced.visible) {
      this.rig.sprayInstanced.visible = false;
    }

    const moveX = input.moveX ?? 0;
    const moveZ = input.moveZ ?? 0;
    const inputVec = new THREE.Vector3(moveX, 0, moveZ);
    const inputMag = Math.min(1.0, inputVec.length());
    if (inputMag > 0.001) {
      inputVec.normalize();
    }

    const wantsSprint = Boolean(input.sprint) && inputMag > 0.15 && this.stamina > 0.03;
    if (wantsSprint) {
      this.stamina = Math.max(0, this.stamina - 0.16 * safeDt);
    } else {
      const recoveryRate = inputMag < 0.1 ? 0.14 : 0.07;
      this.stamina = Math.min(1.0, this.stamina + recoveryRate * safeDt);
    }

    const currentSpeed = Math.hypot(this.vel.x, this.vel.z);
    const speedTurnPenalty =
      THREE.MathUtils.clamp(currentSpeed / this.sprintSpeed, 0, 1) * 0.42;
    const effectiveTurnRate = this.baseTurnRate * (1.0 - speedTurnPenalty);

    if (inputMag > 0.05) {
      const desiredYaw = Math.atan2(inputVec.x, inputVec.z);
      const angleDiff = Math.atan2(
        Math.sin(desiredYaw - this.yaw),
        Math.cos(desiredYaw - this.yaw)
      );
      const maxStep = effectiveTurnRate * safeDt;
      const step = THREE.MathUtils.clamp(angleDiff, -maxStep, maxStep);
      this.angularVel = step / Math.max(safeDt, 0.0001);
      this.yaw += step;

      let maxAllowedSpeed = wantsSprint ? this.sprintSpeed : this.runSpeed;
      if (inputMag < 0.45 && !wantsSprint) {
        maxAllowedSpeed = this.walkSpeed;
      }
      if (this.hasBall) {
        maxAllowedSpeed *= 0.94;
      }

      const alignment = Math.cos(angleDiff);
      const targetSpeed =
        maxAllowedSpeed * inputMag * Math.max(0.25, (alignment + 1.0) * 0.5);

      const desiredVx = inputVec.x * targetSpeed;
      const desiredVz = inputVec.z * targetSpeed;

      const rate = alignment < -0.2 ? this.decelRate * 1.25 : this.accelRate;
      const blend = 1.0 - Math.exp(-rate * safeDt);

      this.vel.x = THREE.MathUtils.lerp(this.vel.x, desiredVx, blend);
      this.vel.z = THREE.MathUtils.lerp(this.vel.z, desiredVz, blend);
    } else {
      this.angularVel = THREE.MathUtils.lerp(
        this.angularVel,
        0,
        1.0 - Math.exp(-10 * safeDt)
      );
      const decelBlend = 1.0 - Math.exp(-this.decelRate * safeDt);
      this.vel.x = THREE.MathUtils.lerp(this.vel.x, 0, decelBlend);
      this.vel.z = THREE.MathUtils.lerp(this.vel.z, 0, decelBlend);
    }

    this.pos.x += this.vel.x * safeDt;
    this.pos.z += this.vel.z * safeDt;

    this.updateBallInteraction(ball, safeDt);
    this.animateLocomotion(safeDt, Math.hypot(this.vel.x, this.vel.z), wantsSprint);
    this.syncTransform();
  }

  animateLocomotion(dt, speed, isSprinting) {
    const speedRatio = THREE.MathUtils.clamp(speed / this.sprintSpeed, 0, 1.2);
    const strideFreq = 2.0 + speedRatio * 9.2;
    this.stridePhase += strideFreq * dt;

    const s = Math.sin(this.stridePhase);
    const c = Math.cos(this.stridePhase);

    const legSwingAmp = speedRatio * 0.85;
    const kneeFlexBase = speedRatio * 0.28;

    let leftHipX = -s * legSwingAmp;
    let rightHipX = s * legSwingAmp;
    let leftKneeX = -Math.max(0, -c) * 1.0 - kneeFlexBase;
    let rightKneeX = -Math.max(0, c) * 1.0 - kneeFlexBase;

    if (this.kickTimer > 0) {
      this.kickTimer = Math.max(0, this.kickTimer - dt);
      const kickPhase = 1.0 - this.kickTimer / 0.25;
      const kickAngle = Math.sin(kickPhase * Math.PI) * 1.0;
      if (this.kickFootRight) {
        rightHipX = -kickAngle;
        rightKneeX = -Math.sin(kickPhase * Math.PI) * 0.6;
        leftHipX = 0.2;
      } else {
        leftHipX = -kickAngle;
        leftKneeX = -Math.sin(kickPhase * Math.PI) * 0.6;
        rightHipX = 0.2;
      }
    }

    this.rig.leftLeg.hipPivot.rotation.set(leftHipX, 0, 0);
    this.rig.leftLeg.kneePivot.rotation.set(leftKneeX, 0, 0);
    this.rig.rightLeg.hipPivot.rotation.set(rightHipX, 0, 0);
    this.rig.rightLeg.kneePivot.rotation.set(rightKneeX, 0, 0);

    const armSwingAmp = speedRatio * 0.65;
    this.rig.leftArm.shoulderPivot.rotation.set(s * armSwingAmp, 0, 0);
    this.rig.rightArm.shoulderPivot.rotation.set(-s * armSwingAmp, 0, 0);

    const strideBob = Math.abs(c) * 0.04 * Math.min(1, speedRatio);
    this.rig.bodyGroup.position.set(0, strideBob, 0);
    this.rig.bodyGroup.rotation.set(
      0.05 + speedRatio * (isSprinting ? 0.18 : 0.10),
      0,
      THREE.MathUtils.clamp(-this.angularVel * 0.035, -0.14, 0.14)
    );

    this.rig.torsoGroup.rotation.set(0, -s * 0.12 * Math.min(1, speedRatio), 0);
    this.rig.headGroup.rotation.set(0, 0, 0);
  }

  animateSlideTackle(progress, elapsedTime) {
    const sinkY = THREE.MathUtils.lerp(-0.32, -0.48, Math.min(1, progress * 2));
    this.rig.bodyGroup.position.set(0, sinkY, 0.15);
    this.rig.bodyGroup.rotation.set(0.22, 0, -0.78);

    this.rig.rightLeg.hipPivot.rotation.set(-0.95, 0, 0);
    this.rig.rightLeg.kneePivot.rotation.set(-0.15, 0, 0);
    this.rig.leftLeg.hipPivot.rotation.set(0.45, 0, 0);
    this.rig.leftLeg.kneePivot.rotation.set(-0.85, 0, 0);

    this.rig.torsoGroup.rotation.set(0, 0.15, 0);
    this.rig.headGroup.rotation.set(0, 0, 0);

    const dummy = this._sprayDummy;
    for (let i = 0; i < this.rig.sprayCount; i++) {
      const t = (elapsedTime * 7 + i * 0.19) % 1;
      dummy.position.set(
        (Math.random() - 0.5) * 0.35,
        0.08 + t * 0.35 - t * t * 0.4,
        -0.2 - t * 0.8
      );
      dummy.scale.setScalar(Math.max(0.15, 1 - t));
      dummy.updateMatrix();
      this.rig.sprayInstanced.setMatrixAt(i, dummy.matrix);
    }
    this.rig.sprayInstanced.instanceMatrix.needsUpdate = true;
    if (progress > 0.85) {
      this.rig.sprayInstanced.visible = false;
    }
  }

  syncTransform() {
    this.rig.root.position.set(this.pos.x, 0, this.pos.z);
    this.rig.root.rotation.set(0, this.yaw, 0);
    this.rig.root.scale.setScalar(this.rig.scale ?? 1.22);

    if (this.rig.contactShadow) {
      this.rig.contactShadow.position.set(this.pos.x, 0.025, this.pos.z);
      this.rig.contactShadow.rotation.set(-Math.PI / 2, 0, 0);
      this.rig.contactShadow.scale.set(1, 1, 1);
    }
  }
}

/**
 * Small overhead nameplate for whichever player currently holds/controls the ball.
 */
export class BallHolderNameplate {
  constructor(containerEl) {
    this.container = containerEl || (typeof document !== 'undefined' ? document.body : null);
    this._projVec = new THREE.Vector3();
    const isBody = typeof document !== 'undefined' && this.container === document.body;
    if (this.container && !isBody && typeof window !== 'undefined') {
      const pos = window.getComputedStyle(this.container).position;
      if (!pos || pos === 'static') {
        this.container.style.position = 'relative';
      }
    }
    this.el = document.createElement('div');
    this.el.style.cssText = `
      position: ${isBody ? 'fixed' : 'absolute'}; z-index: 25; pointer-events: none; display: none;
      transform: translate(-50%, -100%);
      padding: 2px 7px; border-radius: 6px;
      background: rgba(10, 18, 34, 0.86);
      border: 1px solid rgba(250, 204, 21, 0.85);
      color: #fef08a; font-size: 11px; font-weight: 800;
      letter-spacing: 0.3px; white-space: nowrap;
      font-family: system-ui, -apple-system, sans-serif;
    `;
    this.container?.appendChild(this.el);
  }

  update(holderPlayer, camera, width, height) {
    if (!holderPlayer || !holderPlayer.pos || !camera) {
      this.el.style.display = 'none';
      return;
    }

    const headHeight = (holderPlayer.rig?.scale ?? 1.22) * 1.92;
    this._projVec.set(holderPlayer.pos.x, headHeight, holderPlayer.pos.z).project(camera);

    if (this._projVec.z > 1) {
      this.el.style.display = 'none';
      return;
    }

    const x = (this._projVec.x * 0.5 + 0.5) * width;
    const y = (-this._projVec.y * 0.5 + 0.5) * height;
    const nameText =
      holderPlayer.playerData?.name ||
      holderPlayer.name ||
      (holderPlayer.team === 'home' ? 'Player' : 'Opponent');

    this.el.textContent = nameText;
    this.el.style.left = `${x}px`;
    this.el.style.top = `${y - 4}px`;
    this.el.style.display = 'block';
  }

  dispose() {
    if (this.el && this.el.parentNode) {
      this.el.parentNode.removeChild(this.el);
    }
  }
}
