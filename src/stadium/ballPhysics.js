// src/stadium/ballPhysics.js
import * as THREE from 'three';

/**
 * Creates a 3D football mesh (classic panel look + clean rotation).
 */
export function createBallMesh(radius = 0.115) {
  const geo = new THREE.SphereGeometry(radius, 24, 24);
  const mat = new THREE.MeshStandardMaterial({
    color: 0xffffff,
    roughness: 0.35,
    metalness: 0.05
  });
  const mesh = new THREE.Mesh(geo, mat);
  mesh.castShadow = true;

  // Subtle dark accent band so spin/roll is visibly readable on screen
  const bandGeo = new THREE.TorusGeometry(radius * 0.995, radius * 0.09, 10, 28);
  bandGeo.rotateX(Math.PI / 2);
  const bandMat = new THREE.MeshStandardMaterial({
    color: 0x0f172a,
    roughness: 0.5
  });
  const band = new THREE.Mesh(bandGeo, bandMat);
  mesh.add(band);

  return mesh;
}

/**
 * 3D Ball Physics Engine:
 * - pos: Vector3 (x = across pitch, y = height above turf >= radius, z = along pitch)
 * - vel: Vector3 (m/s)
 * - spin: Vector3 (angular spin vector; spin.y controls horizontal curl/Magnus bend)
 */
export class BallPhysicsEngine {
  constructor(mesh, options = {}) {
    this.mesh = mesh;
    this.radius = options.radius ?? 0.115;
    this.gravity = options.gravity ?? 22.5; // Crisp football gravity (m/s^2)
    this.restitution = options.restitution ?? 0.62; // Ground bounce elasticity
    this.rollingDrag = options.rollingDrag ?? 2.4; // Turf rolling deceleration
    this.airDrag = options.airDrag ?? 0.28;
    this.magnusFactor = options.magnusFactor ?? 0.38;

    this.pitchHalfW = (options.pitchWidth ?? 68) / 2;
    this.pitchHalfL = (options.pitchLength ?? 105) / 2;

    this.pos = new THREE.Vector3(0, this.radius, 0);
    this.vel = new THREE.Vector3(0, 0, 0);
    this.spin = new THREE.Vector3(0, 0, 0); // spin.y = horizontal curl

    this.owner = null;
    this.lastTouchPlayer = null;
    this.isStunningShot = false;
    this.postHitCooldown = 0;

    this._rollAxis = new THREE.Vector3();

    this.syncMesh();
  }

  resetToCenter() {
    this.pos.set(0, this.radius, 0);
    this.vel.set(0, 0, 0);
    this.spin.set(0, 0, 0);
    this.owner = null;
    this.isStunningShot = false;
    this.syncMesh();
  }

  /**
   * Per-frame 3D physics update (gravity, Magnus curl, ground bounce, turf friction, roll).
   */
  update(dt, callbacks = {}) {
    const safeDt = Math.min(dt, 0.05);
    if (this.postHitCooldown > 0) {
      this.postHitCooldown = Math.max(0, this.postHitCooldown - safeDt);
    }

    // 1. Magnus / Curl force in air (spin.y bends velocity horizontally)
    const speedSq = this.vel.x * this.vel.x + this.vel.z * this.vel.z;
    if (speedSq > 0.25 && Math.abs(this.spin.y) > 0.01) {
      // Perpendicular vector in XZ plane
      const perpX = -this.vel.z;
      const perpZ = this.vel.x;
      const curlAccel = this.spin.y * this.magnusFactor * Math.sqrt(speedSq);
      this.vel.x += perpX * curlAccel * safeDt;
      this.vel.z += perpZ * curlAccel * safeDt;
      this.spin.y *= Math.exp(-1.1 * safeDt);
    }

    // 2. Air drag & Gravity
    const airFactor = Math.exp(-this.airDrag * safeDt);
    this.vel.x *= airFactor;
    this.vel.z *= airFactor;

    const isAirborne = this.pos.y > this.radius + 0.01 || this.vel.y > 0.1;
    if (isAirborne) {
      this.vel.y -= this.gravity * safeDt;
    }

    // 3. Integrate position
    this.pos.x += this.vel.x * safeDt;
    this.pos.y += this.vel.y * safeDt;
    this.pos.z += this.vel.z * safeDt;

    // 4. Turf contact & bounce
    if (this.pos.y <= this.radius) {
      this.pos.y = this.radius;

      if (this.vel.y < -1.4) {
        // Bounce off grass
        this.vel.y = -this.vel.y * this.restitution;
        this.vel.x *= 0.88;
        this.vel.z *= 0.88;
        if (callbacks.onBounce) callbacks.onBounce(this.pos);
      } else {
        // Rolling on turf
        this.vel.y = 0;
        const speed = Math.hypot(this.vel.x, this.vel.z);
        if (speed > 0.02) {
          const newSpeed = Math.max(0, speed - this.rollingDrag * safeDt);
          const scale = newSpeed / speed;
          this.vel.x *= scale;
          this.vel.z *= scale;
        } else {
          this.vel.x = 0;
          this.vel.z = 0;
          this.isStunningShot = false;
        }
      }
    }

    // 5. Goalpost & crossbar check (7.32m wide, 2.44m high at z = +-pitchHalfL)
    this._checkGoalFrame(callbacks);

    // 6. Visual sphere rolling rotation from ground velocity
    const horizSpeed = Math.hypot(this.vel.x, this.vel.z);
    if (horizSpeed > 0.05) {
      const rollAngle = (horizSpeed * safeDt) / this.radius;
      // Axis perpendicular to movement direction in XZ
      this._rollAxis.set(this.vel.z, 0, -this.vel.x).normalize();
      this.mesh.rotateOnWorldAxis(this._rollAxis, rollAngle);
    }

    this.syncMesh();
  }

  _checkGoalFrame(callbacks) {
    if (this.postHitCooldown > 0) return;
    const goalHalfW = 7.32 / 2;
    const goalHeight = 2.44;
    const postRadius = 0.08 + this.radius;

    const goalLines = [-this.pitchHalfL, this.pitchHalfL];
    for (const gz of goalLines) {
      const postsX = [-goalHalfW, goalHalfW];
      for (const px of postsX) {
        const dist = Math.hypot(this.pos.x - px, this.pos.z - gz);
        if (dist < postRadius && this.pos.y < goalHeight) {
          const nx = (this.pos.x - px) / Math.max(0.001, dist);
          const nz = (this.pos.z - gz) / Math.max(0.001, dist);
          const dot = this.vel.x * nx + this.vel.z * nz;
          if (dot < 0) {
            this.vel.x = (this.vel.x - 2 * dot * nx) * 0.78;
            this.vel.z = (this.vel.z - 2 * dot * nz) * 0.78;
            this.postHitCooldown = 0.2;
            if (callbacks.onPostHit) callbacks.onPostHit(this.pos);
          }
        }
      }

      // Crossbar check
      if (
        Math.abs(this.pos.x) <= goalHalfW + this.radius &&
        Math.abs(this.pos.z - gz) <= postRadius &&
        Math.abs(this.pos.y - goalHeight) <= postRadius
      ) {
        this.vel.y = -Math.abs(this.vel.y) * 0.72 - 1.2;
        this.vel.z = -this.vel.z * 0.72;
        this.postHitCooldown = 0.2;
        if (callbacks.onPostHit) callbacks.onPostHit(this.pos);
      }
    }
  }

  syncMesh() {
    this.mesh.position.copy(this.pos);
  }
}

/**
 * Football Action Controller:
 * - executePass: ground pass toward aim direction or best teammate in aim cone
 * - executeThroughBall: forward-leading pass ahead of a teammate's run path
 * - executeStunningShot: high-power, lofted + curling strike toward target/aim
 */
export class MatchActionController {
  constructor(ballEngine) {
    this.ball = ballEngine;
  }

  _canPlayerKick(player) {
    if (!player) return false;
    const dist = Math.hypot(player.pos.x - this.ball.pos.x, player.pos.z - this.ball.pos.z);
    return this.ball.owner === player || dist <= 1.35;
  }

  _releaseBallFromPlayer(player) {
    if (this.ball.owner === player) {
      this.ball.owner = null;
      player.hasBall = false;
    }
    this.ball.lastTouchPlayer = player;
    player.touchCooldown = 0.24;
    player.triggerKick(Math.random() > 0.35);
  }

  /**
   * 1. Ground Pass (with smart teammate assist inside aim cone)
   */
  executePass(passer, aimDir, teammates = [], power = 0.65) {
    if (!this._canPlayerKick(passer)) return false;

    const p = THREE.MathUtils.clamp(power, 0.25, 1.0);
    const dir = this._resolveAimDir(passer, aimDir);

    // Find best teammate aligned with aim vector
    let bestMate = null;
    let bestScore = -Infinity;

    for (const mate of teammates) {
      if (!mate || mate === passer) continue;
      const toMateX = mate.pos.x - passer.pos.x;
      const toMateZ = mate.pos.z - passer.pos.z;
      const dist = Math.hypot(toMateX, toMateZ);
      if (dist < 2.0 || dist > 48.0) continue;

      const ux = toMateX / dist;
      const uz = toMateZ / dist;
      const dot = ux * dir.x + uz * dir.z;
      if (dot > 0.58) {
        const score = dot * 2.0 - Math.abs(dist - (10 + p * 22)) * 0.02;
        if (score > bestScore) {
          bestScore = score;
          bestMate = mate;
        }
      }
    }

    let targetX = passer.pos.x + dir.x * (9 + p * 20);
    let targetZ = passer.pos.z + dir.z * (9 + p * 20);

    if (bestMate) {
      // Lead slightly ahead of teammate's velocity
      targetX = bestMate.pos.x + bestMate.vel.x * 0.25;
      targetZ = bestMate.pos.z + bestMate.vel.z * 0.25;
    }

    const dx = targetX - this.ball.pos.x;
    const dz = targetZ - this.ball.pos.z;
    const dist = Math.max(0.5, Math.hypot(dx, dz));
    const passSpeed = THREE.MathUtils.clamp(dist * 0.95 + p * 6.5, 9.5, 23.5);

    this._releaseBallFromPlayer(passer);
    this.ball.isStunningShot = false;
    this.ball.spin.set(0, 0, 0);
    this.ball.vel.set((dx / dist) * passSpeed, 0.35 + p * 0.6, (dz / dist) * passSpeed);
    return true;
  }

  /**
   * 2. Through Ball (pushes pass into open space ahead of a running teammate)
   */
  executeThroughBall(passer, aimDir, teammates = [], power = 0.75) {
    if (!this._canPlayerKick(passer)) return false;

    const p = THREE.MathUtils.clamp(power, 0.35, 1.0);
    const dir = this._resolveAimDir(passer, aimDir);

    let runner = null;
    let bestScore = -Infinity;

    for (const mate of teammates) {
      if (!mate || mate === passer) continue;
      const toMateX = mate.pos.x - passer.pos.x;
      const toMateZ = mate.pos.z - passer.pos.z;
      const dist = Math.hypot(toMateX, toMateZ);
      if (dist < 4.0 || dist > 55.0) continue;

      const ux = toMateX / dist;
      const uz = toMateZ / dist;
      const align = ux * dir.x + uz * dir.z;
      const mateSpeed = Math.hypot(mate.vel.x, mate.vel.z);

      if (align > 0.45) {
        const score = align * 2.2 + mateSpeed * 0.15;
        if (score > bestScore) {
          bestScore = score;
          runner = mate;
        }
      }
    }

    let leadX;
    let leadZ;

    if (runner) {
      const leadTime = 0.65 + p * 0.55;
      const runnerSpeed = Math.hypot(runner.vel.x, runner.vel.z);
      const runDirX = runnerSpeed > 0.8 ? runner.vel.x / runnerSpeed : dir.x;
      const runDirZ = runnerSpeed > 0.8 ? runner.vel.z / runnerSpeed : dir.z;

      leadX = runner.pos.x + runner.vel.x * leadTime + runDirX * (3.5 + p * 4.0);
      leadZ = runner.pos.z + runner.vel.z * leadTime + runDirZ * (3.5 + p * 4.0);
    } else {
      const leadDist = 14 + p * 18;
      leadX = passer.pos.x + dir.x * leadDist;
      leadZ = passer.pos.z + dir.z * leadDist;
    }

    // Clamp inside pitch bounds
    leadX = THREE.MathUtils.clamp(leadX, -this.ball.pitchHalfW + 1.5, this.ball.pitchHalfW - 1.5);
    leadZ = THREE.MathUtils.clamp(leadZ, -this.ball.pitchHalfL + 1.5, this.ball.pitchHalfL - 1.5);

    const dx = leadX - this.ball.pos.x;
    const dz = leadZ - this.ball.pos.z;
    const dist = Math.max(1.0, Math.hypot(dx, dz));
    const speed = THREE.MathUtils.clamp(dist * 1.15 + p * 6.0, 13.0, 26.5);

    this._releaseBallFromPlayer(passer);
    this.ball.isStunningShot = false;
    this.ball.spin.set(0, 0, 0);
    // Slight loft so it glides past defenders onto the runner
    this.ball.vel.set((dx / dist) * speed, 1.35 + p * 1.1, (dz / dist) * speed);
    return true;
  }

  /**
   * 3. Stunning Shot (high velocity, controlled loft arc + curl/spin toward goal)
   * `attackDirZ`: -1 if attacking North (-Z) goal, +1 if attacking South (+Z) goal.
   */
  executeStunningShot(shooter, aimDir, attackDirZ = -1, power = 0.85, curlInput = 0) {
    if (!this._canPlayerKick(shooter)) return false;

    const p = THREE.MathUtils.clamp(power, 0.35, 1.0);
    const dir = this._resolveAimDir(shooter, aimDir);

    // Aim toward target goal mouth with lateral placement from aimDir.x
    const targetGoalZ = attackDirZ * this.ball.pitchHalfL;
    const lateralAim = THREE.MathUtils.clamp(dir.x * 3.4, -3.1, 3.1);

    const dx = lateralAim - this.ball.pos.x;
    const dz = targetGoalZ - this.ball.pos.z;
    const dist = Math.max(2.0, Math.hypot(dx, dz));

    const ux = dx / dist;
    const uz = dz / dist;

    // Stunning shot hits hard with crisp lift & Magnus curl
    const shotSpeed = 22.0 + p * 14.5; // up to ~36.5 m/s
    const loftVy = 2.4 + p * 5.6;

    // Curl bends shot around keeper/defenders
    const effectiveCurl = Math.abs(curlInput) > 0.05 ? curlInput : (lateralAim >= 0 ? -0.65 : 0.65);

    this._releaseBallFromPlayer(shooter);
    this.ball.isStunningShot = true;
    this.ball.spin.set(0, effectiveCurl * (0.7 + p * 0.8), 0);
    this.ball.vel.set(ux * shotSpeed, loftVy, uz * shotSpeed);
    return true;
  }

  _resolveAimDir(player, aimDir) {
    if (aimDir && Math.hypot(aimDir.x || 0, aimDir.z || 0) > 0.08) {
      const len = Math.hypot(aimDir.x, aimDir.z);
      return { x: aimDir.x / len, z: aimDir.z / len };
    }
    return {
      x: Math.sin(player.yaw),
      z: Math.cos(player.yaw)
    };
  }
}
