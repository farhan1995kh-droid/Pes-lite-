// src/gameplay/matchController.js
import * as THREE from 'three';
import { buildPitchAndGoals } from '../stadium/pitchBuilder.js';
import { buildCampNouBowlAndRoof } from '../stadium/bowlAndRoofBuilder.js';
import { StadiumAudioEngine } from '../stadium/stadiumAudio.js';
import {
  createFootballerRig,
  FootballerController,
  BallHolderNameplate
} from './playerPhysicsAndAnim.js';
import { createBallMesh, BallPhysicsEngine, MatchActionController } from './ballAndActions.js';

export const DEFAULT_MATCH_CONFIG = {
  pitch: { width: 68, length: 105, stripeCount: 18 },
  bowl: {
    tiers: 3,
    baseRadiusX: 68,
    baseRadiusZ: 86,
    tierHeight: 9.5,
    tierStepOut: 6.5,
    homeColor: 0x004d98,
    awayAccent: 0xa50044,
    neutralSeats: 0x1e293b
  },
  lighting: {
    night: { sky: 0x070d19, ambient: 0.45, sun: 1.4, floodIntensity: 2.6 },
    day: { sky: 0x7dd3fc, ambient: 0.85, sun: 2.2, floodIntensity: 0.5 }
  }
};

export class CampNouMatchController {
  constructor(containerEl, options = {}) {
    this.container = containerEl;
    this.config = options.config || DEFAULT_MATCH_CONFIG;
    this.lightingMode = options.lightingMode || 'night';
    this.onScoreChange = options.onScoreChange || null;
    this.onClockTick = options.onClockTick || null;

    this.homeTeam = options.homeTeam || {
      name: 'FC Barcelona',
      short: 'BAR',
      jerseyColor: 0x004d98,
      accentColor: 0xa50044,
      shortsColor: 0x0f172a,
      sockColor: 0x004d98,
      bootColor: 0xfacc15,
      attackDirZ: -1 // Attacks North (-Z)
    };

    this.awayTeam = options.awayTeam || {
      name: 'Real Madrid',
      short: 'RMA',
      jerseyColor: 0xf8fafc,
      accentColor: 0x1e293b,
      shortsColor: 0xf8fafc,
      sockColor: 0xf8fafc,
      bootColor: 0x38bdf8,
      attackDirZ: 1 // Attacks South (+Z)
    };

    // Match state
    this.score = { home: 0, away: 0 };
    this.matchClockSec = 0;
    this.goalCooldown = 0;
    this.crowdExcitement = 0.28;
    this.isPaused = false;
    this.rafId = null;
    this.lastFrameTime = 0;
    this.elapsedSec = 0;
    this.kickoffAnnounced = false;
    this.aiActionCooldown = 0;

    // Input state (updated by touch joystick / keyboard / buttons)
    this.input = {
      moveX: 0,
      moveZ: 0,
      sprint: false,
      shotPower: 0.85,
      curlInput: 0
    };

    this._initRendererAndScene();
    this._initStadium();
    this._initBall();
    this._initSquads();
    this._initAudio(options);
    this.nameplate = this.container ? new BallHolderNameplate(this.container) : null;
    this._bindEvents();
  }

  _initRendererAndScene() {
    const width = Math.max(1, this.container?.clientWidth || window.innerWidth);
    const height = Math.max(1, this.container?.clientHeight || window.innerHeight);

    this.renderer = new THREE.WebGLRenderer({
      antialias: true,
      powerPreference: 'high-performance'
    });
    this.renderer.setSize(width, height);
    this.renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));
    this.renderer.shadowMap.enabled = true;
    this.renderer.shadowMap.type = THREE.PCFSoftShadowMap;
    this.renderer.outputColorSpace = THREE.SRGBColorSpace;

    if (this.container) {
      this.container.innerHTML = '';
      this.container.appendChild(this.renderer.domElement);
    }

    this.scene = new THREE.Scene();
    const preset = this.config.lighting?.[this.lightingMode] || {
      sky: 0x070d19,
      ambient: 0.45,
      sun: 1.4
    };
    this.scene.background = new THREE.Color(preset.sky);
    this.scene.fog = new THREE.FogExp2(preset.sky, 0.0018);

    this.camera = new THREE.PerspectiveCamera(42, width / height, 0.5, 450);
    this.camera.position.set(0, 32, 62);
    this.camera.lookAt(0, 0, -4);

    const ambient = new THREE.AmbientLight(0xffffff, preset.ambient);
    this.scene.add(ambient);

    const sunLight = new THREE.DirectionalLight(0xfff7ed, preset.sun);
    sunLight.position.set(42, 76, 32);
    sunLight.castShadow = true;
    sunLight.shadow.mapSize.set(1024, 1024);
    this.scene.add(sunLight);
  }

  _initStadium() {
    const { group: pitchGroup, updateBallShadow } = buildPitchAndGoals(this.config);
    const { group: bowlGroup, updateCrowd } = buildCampNouBowlAndRoof(
      this.config,
      this.lightingMode
    );

    this.updateBallShadow = updateBallShadow;
    this.updateCrowd = updateCrowd;
    this.scene.add(pitchGroup, bowlGroup);
  }

  _initBall() {
    const ballMesh = createBallMesh(0.115);
    this.scene.add(ballMesh);

    this.ballEngine = new BallPhysicsEngine(ballMesh, {
      radius: 0.115,
      pitchWidth: this.config.pitch.width,
      pitchLength: this.config.pitch.length
    });

    this.actions = new MatchActionController(this.ballEngine);
  }

  _initSquads() {
    this.homePlayers = [];
    this.awayPlayers = [];

    // Compact 6v6 layout for crisp mobile performance + lively space
    const homeOffsets = [
      { x: 0, z: 36, role: 'ST', name: 'Gabriel Jesus', ballControl: 96, sprintSpeed: 10.6 },
      { x: -12, z: 22, role: 'LW', name: 'Raphinha', ballControl: 92, sprintSpeed: 10.4 },
      { x: 12, z: 22, role: 'RW', name: 'Lamine Yamal', ballControl: 94, sprintSpeed: 10.5 },
      { x: -7, z: 8, role: 'CM', name: 'Pedri', ballControl: 88, sprintSpeed: 9.8 },
      { x: 7, z: 8, role: 'CM', name: 'F. de Jong', ballControl: 87, sprintSpeed: 9.8 },
      { x: 0, z: -6, role: 'CB', name: 'Pau Cubarsí', ballControl: 80, sprintSpeed: 9.2 }
    ];

    const awayOffsets = [
      { x: 0, z: -24, role: 'ST', name: 'K. Mbappé', ballControl: 88, sprintSpeed: 10.1 },
      { x: -12, z: -12, role: 'LW', name: 'Vinícius Jr', ballControl: 86, sprintSpeed: 10.0 },
      { x: 12, z: -12, role: 'RW', name: 'Rodrygo', ballControl: 86, sprintSpeed: 10.0 },
      { x: 0, z: 4, role: 'CM', name: 'J. Bellingham', ballControl: 84, sprintSpeed: 9.5 },
      { x: -9, z: 18, role: 'CB', name: 'A. Rüdiger', ballControl: 78, sprintSpeed: 9.0 },
      { x: 9, z: 18, role: 'CB', name: 'É. Militão', ballControl: 78, sprintSpeed: 9.0 }
    ];

    homeOffsets.forEach((slot, idx) => {
      const rig = createFootballerRig({
        jerseyColor: this.homeTeam.jerseyColor,
        accentColor: this.homeTeam.accentColor,
        shortsColor: this.homeTeam.shortsColor,
        sockColor: this.homeTeam.sockColor,
        bootColor: this.homeTeam.bootColor
      });
      this.scene.add(rig.root);
      if (rig.contactShadow) this.scene.add(rig.contactShadow);

      const ctrl = new FootballerController(
        rig,
        { x: slot.x, z: slot.z },
        {
          initialYaw: Math.PI, // Facing North (-Z)
          ballControl: slot.ballControl,
          sprintSpeed: slot.sprintSpeed
        }
      );
      ctrl.homeSlot = { x: slot.x, z: slot.z };
      ctrl.role = slot.role;
      ctrl.team = 'home';
      ctrl.index = idx;
      ctrl.playerData = { name: slot.name, pos: slot.role };
      this.homePlayers.push(ctrl);
    });

    awayOffsets.forEach((slot, idx) => {
      const rig = createFootballerRig({
        jerseyColor: this.awayTeam.jerseyColor,
        accentColor: this.awayTeam.accentColor,
        shortsColor: this.awayTeam.shortsColor,
        sockColor: this.awayTeam.sockColor,
        bootColor: this.awayTeam.bootColor
      });
      this.scene.add(rig.root);
      if (rig.contactShadow) this.scene.add(rig.contactShadow);

      const ctrl = new FootballerController(
        rig,
        { x: slot.x, z: slot.z },
        {
          initialYaw: 0, // Facing South (+Z)
          ballControl: slot.ballControl,
          sprintSpeed: slot.sprintSpeed
        }
      );
      ctrl.homeSlot = { x: slot.x, z: slot.z };
      ctrl.role = slot.role;
      ctrl.team = 'away';
      ctrl.index = idx;
      ctrl.playerData = { name: slot.name, pos: slot.role };
      this.awayPlayers.push(ctrl);
    });

    this.controlledPlayer = this.homePlayers[0];

    // Subtle curved ring indicator under active controlled footballer
    const ringGeo = new THREE.RingGeometry(0.56, 0.72, 32);
    ringGeo.rotateX(-Math.PI / 2);
    const ringMat = new THREE.MeshBasicMaterial({
      color: 0x00e5ff,
      transparent: true,
      opacity: 0.85,
      side: THREE.DoubleSide
    });
    this.activeRing = new THREE.Mesh(ringGeo, ringMat);
    this.activeRing.position.set(0, 0.04, 0);
    this.scene.add(this.activeRing);

    this.resetPositionsForKickoff();
  }

  _initAudio(options) {
    this.audio = new StadiumAudioEngine({
      style: options.commentaryStyle || 'drury',
      commentaryEnabled: options.commentaryEnabled ?? true,
      masterVolume: options.masterVolume ?? 0.85,
      crowdVolume: options.crowdVolume ?? 0.72,
      sfxVolume: options.sfxVolume ?? 0.85,
      commentaryVolume: options.commentaryVolume ?? 0.95
    });
  }

  _bindEvents() {
    this._onResize = () => {
      if (!this.renderer || !this.camera) return;
      const w = Math.max(1, this.container?.clientWidth || window.innerWidth);
      const h = Math.max(1, this.container?.clientHeight || window.innerHeight);
      this.camera.aspect = w / h;
      this.camera.updateProjectionMatrix();
      this.renderer.setSize(w, h);
    };

    this._onFirstGesture = () => {
      this.audio.unlock();
      if (!this.kickoffAnnounced) {
        this.kickoffAnnounced = true;
        this.audio.playSfx('whistle', 0.85);
        this.audio.triggerDualCommentary('kickoff', { force: true, interrupt: true });
      }
    };

    if (typeof window !== 'undefined') {
      window.addEventListener('resize', this._onResize);
      window.addEventListener('pointerdown', this._onFirstGesture, { once: true });
      window.addEventListener('keydown', this._onFirstGesture, { once: true });
    }
  }

  resetPositionsForKickoff() {
    this.ballEngine.resetToCenter();

    this.homePlayers.forEach((p) => {
      const zKickoff = p.role === 'ST' ? 2.5 : Math.max(6, p.homeSlot.z);
      p.pos.set(p.homeSlot.x, 0, zKickoff);
      p.vel.set(0, 0, 0);
      p.yaw = Math.PI;
      p.hasBall = false;
      p.syncTransform(0);
    });

    this.awayPlayers.forEach((p) => {
      const zKickoff = p.role === 'ST' ? -4.5 : Math.min(-6, p.homeSlot.z);
      p.pos.set(p.homeSlot.x, 0, zKickoff);
      p.vel.set(0, 0, 0);
      p.yaw = 0;
      p.hasBall = false;
      p.syncTransform(0);
    });

    this.controlledPlayer = this.homePlayers[0];
  }

  // ---- Public Control Hooks (Touch / Gamepad / Keyboard) ----

  setMoveInput(x = 0, z = 0, sprint = false) {
    this.input.moveX = THREE.MathUtils.clamp(x, -1, 1);
    this.input.moveZ = THREE.MathUtils.clamp(z, -1, 1);
    this.input.sprint = Boolean(sprint);
  }

  passBall(power = 0.65) {
    this.audio.unlock();
    const aimDir = this._currentAimDir();
    const ok = this.actions.executePass(this.controlledPlayer, aimDir, this.homePlayers, power);
    if (ok) {
      this.audio.playSfx('kick', power);
    }
    return ok;
  }

  throughBall(power = 0.8) {
    this.audio.unlock();
    const aimDir = this._currentAimDir();
    const ok = this.actions.executeThroughBall(
      this.controlledPlayer,
      aimDir,
      this.homePlayers,
      power
    );
    if (ok) {
      this.audio.playSfx('kick', Math.min(1, power + 0.1));
      this.crowdExcitement = Math.min(1, this.crowdExcitement + 0.18);
    }
    return ok;
  }

  stunningShot(power = 0.92, curlInput = 0) {
    this.audio.unlock();
    const aimDir = this._currentAimDir();
    const ok = this.actions.executeStunningShot(
      this.controlledPlayer,
      aimDir,
      this.homeTeam.attackDirZ,
      power,
      curlInput
    );
    if (ok) {
      this.audio.playSfx('shot', power);
      this.crowdExcitement = Math.min(1, this.crowdExcitement + 0.35);
      this.audio.triggerDualCommentary('chance');
    }
    return ok;
  }

  slideTackleOrSwitch() {
    this.audio.unlock();
    if (this.ballEngine.owner === this.controlledPlayer) return false;

    const distToBall = Math.hypot(
      this.controlledPlayer.pos.x - this.ballEngine.pos.x,
      this.controlledPlayer.pos.z - this.ballEngine.pos.z
    );

    if (distToBall < 5.5) {
      const aimVec = new THREE.Vector3(
        this.ballEngine.pos.x - this.controlledPlayer.pos.x,
        0,
        this.ballEngine.pos.z - this.controlledPlayer.pos.z
      );
      const tackled = this.controlledPlayer.triggerSlideTackle(aimVec);
      if (tackled) {
        this.audio.playSfx('kick', 0.45);
      }
      return tackled;
    }

    return this.switchControlledPlayer();
  }

  switchControlledPlayer() {
    let best = this.controlledPlayer;
    let bestDist = Infinity;
    for (const p of this.homePlayers) {
      const d = Math.hypot(p.pos.x - this.ballEngine.pos.x, p.pos.z - this.ballEngine.pos.z);
      if (d < bestDist) {
        bestDist = d;
        best = p;
      }
    }
    this.controlledPlayer = best;
    return true;
  }

  setCommentaryStyle(styleKey) {
    this.audio.setCommentaryStyle(styleKey);
  }

  setCommentaryEnabled(enabled) {
    this.audio.setCommentaryEnabled(enabled);
  }

  setVolume(channel, value) {
    this.audio.setVolume(channel, value);
  }

  setPaused(paused) {
    this.isPaused = Boolean(paused);
  }

  _currentAimDir() {
    if (Math.hypot(this.input.moveX, this.input.moveZ) > 0.1) {
      return { x: this.input.moveX, z: this.input.moveZ };
    }
    return {
      x: Math.sin(this.controlledPlayer.yaw),
      z: Math.cos(this.controlledPlayer.yaw)
    };
  }

  // ---- Main Loop & AI ----

  start() {
    if (this.rafId !== null) return;
    this.lastFrameTime = performance.now();

    const loop = (now) => {
      this.rafId = requestAnimationFrame(loop);
      const dt = Math.min(0.05, Math.max(0.001, (now - this.lastFrameTime) / 1000));
      this.lastFrameTime = now;

      if (!this.isPaused) {
        this._stepSimulation(dt);
      }
      this._renderScene();
    };

    this.rafId = requestAnimationFrame(loop);
  }

  stop() {
    if (this.rafId !== null) {
      cancelAnimationFrame(this.rafId);
      this.rafId = null;
    }
  }

  dispose() {
    this.stop();
    if (typeof window !== 'undefined') {
      window.removeEventListener('resize', this._onResize);
      window.removeEventListener('pointerdown', this._onFirstGesture);
      window.removeEventListener('keydown', this._onFirstGesture);
    }
    this.audio.setCommentaryEnabled(false);
    this.nameplate?.dispose();
    this.renderer?.dispose();
  }

  _stepSimulation(dt) {
    this.elapsedSec += dt;
    this.matchClockSec += dt;
    if (this.onClockTick) this.onClockTick(this.matchClockSec);

    if (this.aiActionCooldown > 0) {
      this.aiActionCooldown = Math.max(0, this.aiActionCooldown - dt);
    }

    if (this.goalCooldown > 0) {
      this.goalCooldown = Math.max(0, this.goalCooldown - dt);
      if (this.goalCooldown === 0) {
        this.resetPositionsForKickoff();
      }
    }

    // Auto-switch to teammate who receives the ball
    if (this.ballEngine.owner && this.ballEngine.owner.team === 'home') {
      this.controlledPlayer = this.ballEngine.owner;
    }

    // 1. Update Home Team (controlled player + intelligent off-ball support runs)
    for (const p of this.homePlayers) {
      if (p === this.controlledPlayer) {
        p.update(dt, this.input, this.ballEngine, this.elapsedSec);
      } else {
        const aiInput = this._computeTeammateAI(p);
        p.update(dt, aiInput, this.ballEngine, this.elapsedSec);
      }
      this._clampPlayerToPitch(p);
    }

    // 2. Update Away Team (pressing, marking, counter-attacking)
    for (const p of this.awayPlayers) {
      const aiInput = this._computeOpponentAI(p);
      p.update(dt, aiInput, this.ballEngine, this.elapsedSec);
      this._clampPlayerToPitch(p);
    }

    // 3. Update 3D Ball Physics
    this.ballEngine.update(dt, {
      onPostHit: () => {
        this.audio.playSfx('post', 0.9);
        this.audio.triggerFanRoar(0.75, 1.4);
        this.crowdExcitement = Math.min(1, this.crowdExcitement + 0.45);
        this.audio.triggerDualCommentary('post', { force: true, interrupt: true });
      }
    });

    // 4. Goal & Pitch Boundary Checks
    this._checkGoalsAndBounds();

    // 5. Dynamic Crowd Atmosphere & Excitement Decay
    const inDangerBox = Math.abs(this.ballEngine.pos.z) > this.ballEngine.pitchHalfL - 22;
    const targetExcitement = this.goalCooldown > 0 ? 1.0 : inDangerBox ? 0.62 : 0.28;
    this.crowdExcitement = THREE.MathUtils.lerp(this.crowdExcitement, targetExcitement, dt * 1.6);
    this.audio.updateAtmosphere(this.crowdExcitement, this.elapsedSec);

    // 6. Active player ring tracking
    this.activeRing.position.set(this.controlledPlayer.pos.x, 0.04, this.controlledPlayer.pos.z);
  }

  _computeTeammateAI(player) {
    const ballPos = this.ballEngine.pos;
    const homeHasBall = this.ballEngine.owner?.team === 'home';

    let targetX = player.homeSlot.x * 0.7 + ballPos.x * 0.35;
    let targetZ = player.homeSlot.z * 0.55 + ballPos.z * 0.45;

    if (homeHasBall) {
      // Attacking support runs forward into open channels
      targetZ += this.homeTeam.attackDirZ * (player.role === 'CB' ? 4 : 14);
    }

    return this._steerToward(player, targetX, targetZ, false);
  }

  _computeOpponentAI(player) {
    const ballPos = this.ballEngine.pos;
    const isOwner = this.ballEngine.owner === player;

    if (isOwner) {
      const targetGoalZ = this.awayTeam.attackDirZ * this.ballEngine.pitchHalfL;
      const distToGoal = Math.abs(targetGoalZ - player.pos.z);
      if (distToGoal < 24 && this.aiActionCooldown <= 0) {
        this.actions.executeStunningShot(
          player,
          { x: (Math.random() - 0.5) * 0.5, z: this.awayTeam.attackDirZ },
          this.awayTeam.attackDirZ,
          0.78,
          (Math.random() - 0.5) * 0.8
        );
        this.audio.playSfx('shot', 0.8);
        this.audio.triggerDualCommentary('chance');
        this.aiActionCooldown = 1.6;
        return { moveX: 0, moveZ: 0, sprint: false };
      }
      return this._steerToward(player, 0, targetGoalZ * 0.75, true);
    }

    // Nearest defender presses ball carrier; others hold shape
    let closest = this.awayPlayers[0];
    let minD = Infinity;
    for (const a of this.awayPlayers) {
      const d = Math.hypot(a.pos.x - ballPos.x, a.pos.z - ballPos.z);
      if (d < minD) {
        minD = d;
        closest = a;
      }
    }

    if (player === closest) {
      return this._steerToward(player, ballPos.x, ballPos.z, minD > 4.5);
    }

    const targetX = player.homeSlot.x * 0.65 + ballPos.x * 0.35;
    const targetZ = player.homeSlot.z * 0.5 + ballPos.z * 0.5;
    return this._steerToward(player, targetX, targetZ, false);
  }

  _steerToward(player, tx, tz, sprint) {
    const dx = tx - player.pos.x;
    const dz = tz - player.pos.z;
    const dist = Math.hypot(dx, dz);
    if (dist < 1.2) return { moveX: 0, moveZ: 0, sprint: false };
    return {
      moveX: dx / dist,
      moveZ: dz / dist,
      sprint: sprint && dist > 3.5
    };
  }

  _clampPlayerToPitch(player) {
    const maxW = this.ballEngine.pitchHalfW + 1.5;
    const maxL = this.ballEngine.pitchHalfL + 1.5;
    player.pos.x = THREE.MathUtils.clamp(player.pos.x, -maxW, maxW);
    player.pos.z = THREE.MathUtils.clamp(player.pos.z, -maxL, maxL);
  }

  _checkGoalsAndBounds() {
    if (this.goalCooldown > 0) return;

    const halfW = this.ballEngine.pitchHalfW;
    const halfL = this.ballEngine.pitchHalfL;
    const goalHalfW = 7.32 / 2;
    const goalHeight = 2.44;
    const b = this.ballEngine.pos;

    // North goal (-Z): Home team scores
    if (b.z < -halfL - 0.15 && Math.abs(b.x) < goalHalfW && b.y < goalHeight) {
      this._handleGoal('home');
      return;
    }

    // South goal (+Z): Away team scores
    if (b.z > halfL + 0.15 && Math.abs(b.x) < goalHalfW && b.y < goalHeight) {
      this._handleGoal('away');
      return;
    }

    // Keep ball cleanly inside pitch bounds with bounce-back
    if (Math.abs(b.x) > halfW) {
      b.x = Math.sign(b.x) * halfW;
      this.ballEngine.vel.x *= -0.55;
    }
    if (Math.abs(b.z) > halfL && Math.abs(b.x) >= goalHalfW) {
      b.z = Math.sign(b.z) * halfL;
      this.ballEngine.vel.z *= -0.55;
    }
  }

  _handleGoal(scoringTeam) {
    this.score[scoringTeam] += 1;
    this.goalCooldown = 3.2;
    this.crowdExcitement = 1.0;

    this.audio.triggerFanRoar(1.0, 3.2);
    this.audio.triggerDualCommentary('goal', { force: true, interrupt: true });

    if (this.onScoreChange) {
      this.onScoreChange({ ...this.score, scorer: scoringTeam });
    }
  }

  _renderScene() {
    const ballPos = this.ballEngine.pos;
    this.updateBallShadow(ballPos);
    this.updateCrowd(this.elapsedSec, this.crowdExcitement);

    // Classic PES broadcast camera smoothly tracking ball across Spotify Camp Nou
    const targetCamX = THREE.MathUtils.clamp(ballPos.x * 0.52, -26, 26);
    const targetCamZ = THREE.MathUtils.clamp(ballPos.z * 0.42 + 54, 24, 78);
    this.camera.position.x = THREE.MathUtils.lerp(this.camera.position.x, targetCamX, 0.06);
    this.camera.position.z = THREE.MathUtils.lerp(this.camera.position.z, targetCamZ, 0.05);
    this.camera.lookAt(ballPos.x * 0.55, 0.9, ballPos.z * 0.45);

    this.renderer.render(this.scene, this.camera);

    if (this.nameplate) {
      const holder =
        this.ballEngine.owner ||
        [...this.homePlayers, ...this.awayPlayers].find((p) => p.hasBall) ||
        null;
      this.nameplate.update(
        holder,
        this.camera,
        this.renderer.domElement.clientWidth || window.innerWidth,
        this.renderer.domElement.clientHeight || window.innerHeight
      );
    }
  }
}
