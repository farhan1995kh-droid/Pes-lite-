// src/match/integratedCampNouMatch.js
import * as THREE from 'three';
import { buildPitchAndGoals } from '../stadium/pitchBuilder.js';
import { buildCampNouBowlAndRoof } from '../stadium/bowlAndRoofBuilder.js';
import { StadiumAudioEngine } from '../stadium/stadiumAudio.js';
import {
  createFootballerRig,
  FootballerController,
  BallHolderNameplate
} from '../gameplay/playerPhysicsAndAnim.js';
import { createBallMesh, BallPhysicsEngine, MatchActionController } from '../gameplay/ballAndActions.js';
import {
  createMatchSquadState,
  recordPlayerEvent,
  computeManOfTheMatch,
  LineupAndMotmOverlay
} from './lineupAndMotm.js';

export const CAMP_NOU_MATCH_CONFIG = {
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
    night: { sky: 0x070d19, ambient: 0.55, sun: 1.5, floodIntensity: 2.6 },
    day: { sky: 0x7dd3fc, ambient: 0.85, sun: 2.2, floodIntensity: 0.5 }
  }
};

export class IntegratedCampNouMatch {
  constructor(containerEl, options = {}) {
    this.container = containerEl;
    this.config = options.config || CAMP_NOU_MATCH_CONFIG;
    this.lightingMode = options.lightingMode || 'night';
    this.onHudUpdate = options.onHudUpdate || null;

    // Default: Home = Argentina (National Team) or Barcelona (Club); Away = Barcelona or Argentina
    const homeKey = options.homeTeamKey || 'argentina';
    const awayKey = options.awayTeamKey || 'barcelona';

    this.homeSquad = createMatchSquadState(homeKey);
    this.awaySquad = createMatchSquadState(awayKey);

    this.homeAttackDirZ = -1; // Attacks North (-Z)
    this.awayAttackDirZ = 1;  // Attacks South (+Z)

    this.matchDurationSec = options.matchDurationSec ?? 120;
    this.matchClockSec = 0;
    this.score = { home: 0, away: 0 };
    this.goalCooldown = 0;
    this.crowdExcitement = 0.25;
    this.isFinished = false;
    this.isPaused = true;

    this.rafId = null;
    this.lastFrameTime = 0;
    this.elapsedSec = 0;

    this.input = {
      moveX: 0,
      moveZ: 0,
      sprint: false,
      curlInput: 0
    };

    this._initRendererAndScene();
    this._initStadium();
    this._initBall();
    this._initAudio(options);
    this._initOverlay();
    this._spawnActiveLineupPlayers();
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
    this.renderer.outputColorSpace = THREE.SRGBColorSpace;

    if (this.container) {
      this.container.innerHTML = '';
      this.container.appendChild(this.renderer.domElement);
    }

    this.scene = new THREE.Scene();
    const preset = this.config.lighting?.[this.lightingMode] || {
      sky: 0x070d19,
      ambient: 0.55,
      sun: 1.5
    };
    this.scene.background = new THREE.Color(preset.sky);
    this.scene.fog = new THREE.FogExp2(preset.sky, 0.0018);

    this.camera = new THREE.PerspectiveCamera(42, width / height, 0.5, 450);
    this.camera.position.set(0, 19.5, 36);
    this.camera.lookAt(0, 0.7, 0);

    this.scene.add(new THREE.AmbientLight(0xffffff, preset.ambient));
    const sun = new THREE.DirectionalLight(0xfff7ed, preset.sun);
    sun.position.set(40, 75, 30);
    this.scene.add(sun);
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

  _initAudio(options) {
    this.audio = new StadiumAudioEngine({
      style: options.commentaryStyle || 'drury',
      commentaryEnabled: options.commentaryEnabled ?? true
    });
  }

  _initOverlay() {
    if (typeof document !== 'undefined' && document.body) {
      this.overlay = new LineupAndMotmOverlay(document.body);
      this.nameplate = new BallHolderNameplate(this.container || document.body);
    }
  }

  _clearSpawnedPlayers() {
    const all = [...(this.homePlayers || []), ...(this.awayPlayers || [])];
    for (const p of all) {
      if (p.rig?.root) this.scene.remove(p.rig.root);
      if (p.rig?.contactShadow) this.scene.remove(p.rig.contactShadow);
    }
    this.homePlayers = [];
    this.awayPlayers = [];
  }

  /**
   * Builds 3D pitch controllers from selected Starters (6 field players active for smooth 60 FPS).
   */
  _spawnActiveLineupPlayers() {
    this._clearSpawnedPlayers();

    const slots = [
      { x: 0, z: 34, sprintSpeed: 10.6, ballControl: 98 },   // Star forward (Messi / Lewandowski)
      { x: -12, z: 22, sprintSpeed: 10.3, ballControl: 90 }, // Left wing
      { x: 12, z: 22, sprintSpeed: 10.4, ballControl: 92 },  // Right wing
      { x: -7, z: 8, sprintSpeed: 9.7, ballControl: 89 },    // Midfield left
      { x: 7, z: 8, sprintSpeed: 9.7, ballControl: 88 },     // Midfield right
      { x: 0, z: -6, sprintSpeed: 9.2, ballControl: 82 }     // Center back
    ];

    const homeStarters = this.homeSquad.players.filter((p) => p.starter).slice(0, 6);
    const awayStarters = this.awaySquad.players.filter((p) => p.starter).slice(0, 6);

    homeStarters.forEach((rosterPlayer, idx) => {
      const slot = slots[idx] || slots[0];
      const rig = createFootballerRig({ ...this.homeSquad, scale: 1.22 });
      this.scene.add(rig.root, rig.contactShadow);

      const isMessi = rosterPlayer.id === 'arg_10';
      const ctrl = new FootballerController(
        rig,
        { x: slot.x, z: slot.z },
        {
          initialYaw: Math.PI,
          sprintSpeed: isMessi ? 10.9 : slot.sprintSpeed,
          ballControl: isMessi ? 99 : slot.ballControl
        }
      );
      ctrl.playerData = rosterPlayer;
      ctrl.team = 'home';
      ctrl.homeSlot = { x: slot.x, z: slot.z };
      this.homePlayers.push(ctrl);
    });

    awayStarters.forEach((rosterPlayer, idx) => {
      const slot = slots[idx] || slots[0];
      const rig = createFootballerRig({ ...this.awaySquad, scale: 1.22 });
      this.scene.add(rig.root, rig.contactShadow);

      const ctrl = new FootballerController(
        rig,
        { x: slot.x, z: -slot.z },
        {
          initialYaw: 0,
          sprintSpeed: slot.sprintSpeed * 0.98,
          ballControl: slot.ballControl
        }
      );
      ctrl.playerData = rosterPlayer;
      ctrl.team = 'away';
      ctrl.homeSlot = { x: slot.x, z: -slot.z };
      this.awayPlayers.push(ctrl);
    });

    // Prefer L. Messi if in Home Starting XI, else first home starter
    this.controlledPlayer =
      this.homePlayers.find((p) => p.playerData?.id === 'arg_10') || this.homePlayers[0];

    this.ballEngine.resetToCenter();
    if (this.controlledPlayer) {
      this.ballEngine.pos.set(
        this.controlledPlayer.pos.x,
        this.ballEngine.radius,
        this.controlledPlayer.pos.z - 0.65
      );
      this.ballEngine.syncMesh();
    }
  }

  /**
   * Opens Pre-Match Lineup modal first, then starts the match.
   */
  openPreMatchAndPlay() {
    this.pause();
    if (this.overlay) {
      this.overlay.openPreMatchLineup(this.homeSquad, this.awaySquad, () => {
        this._spawnActiveLineupPlayers();
        this.startMatchLoop();
      });
    } else {
      this._spawnActiveLineupPlayers();
      this.startMatchLoop();
    }
  }

  startMatchLoop() {
    this.audio.unlock();
    this.audio.playSfx('whistle', 0.85);
    this.audio.triggerDualCommentary('kickoff', { force: true });

    this.isFinished = false;
    this.isPaused = false;
    this.lastFrameTime = performance.now();

    const tick = (now) => {
      if (this.isPaused || this.isFinished) return;
      const dt = Math.min((now - this.lastFrameTime) / 1000, 0.05);
      this.lastFrameTime = now;

      this._step(dt);
      this.rafId = requestAnimationFrame(tick);
    };

    this.rafId = requestAnimationFrame(tick);
  }

  pause() {
    this.isPaused = true;
    if (this.rafId) {
      cancelAnimationFrame(this.rafId);
      this.rafId = null;
    }
  }

  // --- Controls ---

  setMoveInput(x, z, sprint = false) {
    this.input.moveX = x;
    this.input.moveZ = z;
    this.input.sprint = sprint;
  }

  passBall(power = 0.65) {
    this.audio.unlock();
    const aim = this._aimDir();
    const mates = this.homePlayers.filter((p) => p !== this.controlledPlayer);
    if (this.actions.executePass(this.controlledPlayer, aim, mates, power)) {
      if (this.controlledPlayer?.playerData) {
        recordPlayerEvent(this.homeSquad, this.controlledPlayer.playerData.id, 'key_pass');
      }
      this.audio.playSfx('kick', power);
    }
  }

  throughBall(power = 0.78) {
    this.audio.unlock();
    const aim = this._aimDir();
    const mates = this.homePlayers.filter((p) => p !== this.controlledPlayer);
    if (this.actions.executeThroughBall(this.controlledPlayer, aim, mates, power)) {
      if (this.controlledPlayer?.playerData) {
        recordPlayerEvent(this.homeSquad, this.controlledPlayer.playerData.id, 'key_pass');
      }
      this.audio.playSfx('kick', power);
    }
  }

  stunningShot(power = 0.92, curl = 0) {
    this.audio.unlock();
    const aim = this._aimDir();
    const effectiveCurl = Math.abs(curl) > 0.05 ? curl : this.input.curlInput;
    if (
      this.actions.executeStunningShot(
        this.controlledPlayer,
        aim,
        this.homeAttackDirZ,
        power,
        effectiveCurl
      )
    ) {
      this.audio.playSfx('shot', power);
      this.audio.triggerFanRoar(0.75, 1.3);
      this.crowdExcitement = Math.min(1, this.crowdExcitement + 0.35);
      this.audio.triggerDualCommentary('chance');
    }
  }

  slideTackleOrSwitch() {
    this.audio.unlock();
    const b = this.ballEngine.pos;
    const dist = Math.hypot(this.controlledPlayer.pos.x - b.x, this.controlledPlayer.pos.z - b.z);
    if (dist < 4.5 && this.ballEngine.owner?.team !== 'home') {
      const aim = this._aimDir();
      const aimVec = new THREE.Vector3(aim.x, 0, aim.z);
      if (this.controlledPlayer.triggerSlideTackle(aimVec)) {
        this.audio.playSfx('kick', 0.6);
      }
    } else {
      this.switchPlayer();
    }
  }

  switchPlayer() {
    const bx = this.ballEngine.pos.x;
    const bz = this.ballEngine.pos.z;
    let best = null;
    let bestDist = Infinity;
    for (const p of this.homePlayers) {
      if (p === this.controlledPlayer) continue;
      const d = Math.hypot(p.pos.x - bx, p.pos.z - bz);
      if (d < bestDist) {
        bestDist = d;
        best = p;
      }
    }
    if (best) this.controlledPlayer = best;
  }

  _aimDir() {
    const mag = Math.hypot(this.input.moveX, this.input.moveZ);
    if (mag > 0.1) {
      return { x: this.input.moveX / mag, z: this.input.moveZ / mag };
    }
    return {
      x: Math.sin(this.controlledPlayer?.yaw ?? 0),
      z: Math.cos(this.controlledPlayer?.yaw ?? 0)
    };
  }

  _computeAiInput(player, isOpponent) {
    const b = this.ballEngine.pos;
    const dx = b.x - player.pos.x;
    const dz = b.z - player.pos.z;
    const dist = Math.hypot(dx, dz);

    const mates = isOpponent ? this.awayPlayers : this.homePlayers;
    let closest = mates[0];
    let minD = Infinity;
    for (const m of mates) {
      const d = Math.hypot(b.x - m.pos.x, b.z - m.pos.z);
      if (d < minD) {
        minD = d;
        closest = m;
      }
    }

    if (player === closest || dist < 6.0) {
      if (this.ballEngine.owner === player) {
        const goalZ = isOpponent ? this.awayAttackDirZ * 48 : this.homeAttackDirZ * 48;
        const gdx = 0 - player.pos.x;
        const gdz = goalZ - player.pos.z;
        const glen = Math.max(0.001, Math.hypot(gdx, gdz));
        if (Math.abs(player.pos.z - goalZ) < 22) {
          this.actions.executeStunningShot(
            player,
            { x: gdx / glen, z: gdz / glen },
            isOpponent ? this.awayAttackDirZ : this.homeAttackDirZ,
            0.78
          );
          this.audio.playSfx('shot', 0.75);
        }
        return { moveX: gdx / glen, moveZ: gdz / glen, sprint: false };
      }

      const len = Math.max(0.001, dist);
      return { moveX: dx / len, moveZ: dz / len, sprint: dist > 10 };
    }

    const tx = THREE.MathUtils.clamp(player.homeSlot.x + b.x * 0.25, -30, 30);
    const tz = THREE.MathUtils.clamp(player.homeSlot.z + b.z * 0.3, -48, 48);
    const sdx = tx - player.pos.x;
    const sdz = tz - player.pos.z;
    const sdist = Math.hypot(sdx, sdz);
    if (sdist < 1.2) return { moveX: 0, moveZ: 0, sprint: false };
    return { moveX: sdx / sdist, moveZ: sdz / sdist, sprint: false };
  }

  _checkGoalsBoundsAndClock(dt) {
    if (this.goalCooldown > 0) {
      this.goalCooldown = Math.max(0, this.goalCooldown - dt);
    }

    this.matchClockSec += dt;
    if (this.matchClockSec >= this.matchDurationSec && !this.isFinished) {
      this._finishMatchAndShowMotm();
      return;
    }

    const halfW = this.config.pitch.width / 2;
    const halfL = this.config.pitch.length / 2;
    const goalHalfW = 7.32 / 2;
    const goalHeight = 2.44;
    const b = this.ballEngine.pos;
    const insideGoalMouth = Math.abs(b.x) < goalHalfW && b.y < goalHeight;

    if (this.goalCooldown <= 0 && b.z < -halfL && insideGoalMouth) {
      this.score.home += 1;
      const scorer =
        this.ballEngine.lastTouchPlayer?.team === 'home'
          ? this.ballEngine.lastTouchPlayer
          : this.controlledPlayer;
      if (scorer?.playerData) {
        recordPlayerEvent(this.homeSquad, scorer.playerData.id, 'goal');
      }
      this._onGoal();
      return;
    }

    if (this.goalCooldown <= 0 && b.z > halfL && insideGoalMouth) {
      this.score.away += 1;
      const scorer =
        this.ballEngine.lastTouchPlayer?.team === 'away'
          ? this.ballEngine.lastTouchPlayer
          : this.awayPlayers[0];
      if (scorer?.playerData) {
        recordPlayerEvent(this.awaySquad, scorer.playerData.id, 'goal');
      }
      this._onGoal();
      return;
    }

    if (Math.abs(b.x) > halfW - 0.4) {
      b.x = Math.sign(b.x) * (halfW - 0.4);
      this.ballEngine.vel.x *= -0.65;
    }
    if (Math.abs(b.z) > halfL - 0.4 && !insideGoalMouth) {
      b.z = Math.sign(b.z) * (halfL - 0.4);
      this.ballEngine.vel.z *= -0.65;
    }
  }

  _onGoal() {
    this.goalCooldown = 2.4;
    this.crowdExcitement = 1.0;
    this.audio.triggerFanRoar(1.0, 3.0);
    this.audio.triggerDualCommentary('goal', { interrupt: true, force: true });

    setTimeout(() => {
      if (!this.isFinished) {
        this.ballEngine.resetToCenter();
        this.audio.playSfx('whistle', 0.8);
      }
    }, 1700);
  }

  _finishMatchAndShowMotm() {
    this.isFinished = true;
    this.pause();
    this.audio.playSfx('whistle', 0.9);

    const motm = computeManOfTheMatch(this.homeSquad, this.awaySquad, this.score);
    if (this.overlay) {
      this.overlay.openManOfTheMatch(motm, () => {
        this.score = { home: 0, away: 0 };
        this.matchClockSec = 0;
        this.homeSquad = createMatchSquadState(this.homeSquad.id);
        this.awaySquad = createMatchSquadState(this.awaySquad.id);
        this.openPreMatchAndPlay();
      });
    }
  }

  _updateCamera(dt) {
    const b = this.ballEngine.pos;
    const blend = 1.0 - Math.exp(-5.5 * dt);
    this.camera.position.x = THREE.MathUtils.lerp(this.camera.position.x, b.x * 0.52, blend);
    this.camera.position.y = THREE.MathUtils.lerp(this.camera.position.y, 19.5, blend);
    this.camera.position.z = THREE.MathUtils.lerp(
      this.camera.position.z,
      THREE.MathUtils.clamp(b.z * 0.55 + 32, 16, 66),
      blend
    );
    this.camera.lookAt(b.x * 0.65, 0.7, b.z * 0.62);
  }

  _step(dt) {
    this.elapsedSec += dt;

    // Auto-switch to home teammate who gains possession
    if (this.ballEngine.owner && this.ballEngine.owner.team === 'home') {
      this.controlledPlayer = this.ballEngine.owner;
    }

    const halfW = this.config.pitch.width / 2 + 1.0;
    const halfL = this.config.pitch.length / 2 + 1.0;

    for (const p of this.homePlayers) {
      const moveInput = p === this.controlledPlayer ? this.input : this._computeAiInput(p, false);
      p.update(dt, moveInput, this.ballEngine, this.elapsedSec);
      p.pos.x = THREE.MathUtils.clamp(p.pos.x, -halfW, halfW);
      p.pos.z = THREE.MathUtils.clamp(p.pos.z, -halfL, halfL);
    }

    for (const p of this.awayPlayers) {
      const aiInput = this._computeAiInput(p, true);
      p.update(dt, aiInput, this.ballEngine, this.elapsedSec);
      p.pos.x = THREE.MathUtils.clamp(p.pos.x, -halfW, halfW);
      p.pos.z = THREE.MathUtils.clamp(p.pos.z, -halfL, halfL);
    }

    this.ballEngine.update(dt, {
      onPostHit: () => {
        this.audio.playSfx('post', 0.9);
        this.audio.triggerFanRoar(0.8, 1.4);
        this.crowdExcitement = Math.min(1, this.crowdExcitement + 0.45);
        this.audio.triggerDualCommentary('post', { force: true, interrupt: true });
      }
    });

    this._checkGoalsBoundsAndClock(dt);

    const nearBox = Math.abs(this.ballEngine.pos.z) > this.config.pitch.length / 2 - 20;
    const targetExcitement = this.goalCooldown > 0 ? 1.0 : nearBox ? 0.6 : 0.26;
    this.crowdExcitement = THREE.MathUtils.lerp(this.crowdExcitement, targetExcitement, dt * 1.8);
    this.audio.updateAtmosphere(this.crowdExcitement, this.elapsedSec);

    this.updateBallShadow(this.ballEngine.pos);
    this.updateCrowd(this.elapsedSec, this.crowdExcitement);
    this._updateCamera(dt);

    if (this.onHudUpdate) {
      this.onHudUpdate({
        score: { ...this.score },
        matchClockSec: this.matchClockSec,
        homeShort: this.homeSquad.short,
        awayShort: this.awaySquad.short,
        controlledPlayer: this.controlledPlayer?.playerData || null
      });
    }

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

  _bindEvents() {
    this._onResize = () => {
      if (!this.renderer || !this.camera) return;
      const w = Math.max(1, this.container?.clientWidth || window.innerWidth);
      const h = Math.max(1, this.container?.clientHeight || window.innerHeight);
      this.camera.aspect = w / h;
      this.camera.updateProjectionMatrix();
      this.renderer.setSize(w, h);
    };

    if (typeof window !== 'undefined') {
      window.addEventListener('resize', this._onResize);
    }
  }

  dispose() {
    this.pause();
    if (typeof window !== 'undefined') {
      window.removeEventListener('resize', this._onResize);
    }
    this.audio.setCommentaryEnabled(false);
    this.overlay?.hide();
    this.nameplate?.dispose();
    this.renderer?.dispose();
  }
}
