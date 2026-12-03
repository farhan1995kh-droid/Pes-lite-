// src/stadium/stadiumAudio.js
/**
 * Subtitle-free Stadium Ambience, Fan Roar, Pitch SFX & 2-Person Audio Commentary Engine.
 * Uses Web Audio API + Web Speech API (audio only; never creates or updates any DOM subtitle/caption).
 */

export const COMMENTARY_BANK = {
  drury: {
    label: 'Peter Drury',
    leadPitch: 1.05,
    leadRate: 1.02,
    analystPitch: 0.92,
    analystRate: 0.96,
    lines: {
      kickoff: [
        'Under the towering tiers of Spotify Camp Nou, the stage is set—every touch carries weight, every pass carries promise. We are underway!',
        'The roar rises across Spotify Camp Nou and the ball is rolling—let the drama unfold!'
      ],
      chance: [
        'Threaded through a needle eye into space... struck cleanly across the goal—oh, inches wide of the upright!',
        'A sweeping move into the danger zone... let fly toward goal—so close to lifting the roof off!'
      ],
      save: [
        'A stinging strike on target—and a magnificent stop to keep the net intact!'
      ],
      post: [
        'Off the woodwork! That rattled the frame of the goal!'
      ],
      goal: [
        'GOALLLL! Pure poetry in motion! A moment frozen in time in front of a roaring stadium!',
        'GOALLLL! Unbelievable strike—Spotify Camp Nou erupts into pure ecstasy!'
      ],
      foul: [
        'The referee blows the whistle—a firm challenge stops the play right there.'
      ]
    },
    analystLines: {
      kickoff: [
        'Notice how high the front line is holding its shape early on—they want to compress the midfield before the opposition can settle.'
      ],
      chance: [
        'That was a smart blind-side run; the full-back got caught ball-watching and left the channel wide open.'
      ],
      save: [
        'Great body position and quick reflex set—he read the angle early and parried to safety.'
      ],
      post: [
        'By mere millimeters—the keeper was beaten, and only the post saved them there.'
      ],
      goal: [
        'Look at the timing of the third-man run—the defender committed to the ball carrier a split second too early.'
      ],
      foul: [
        'Late arrival in the challenge—good decision to halt momentum before tempers flare.'
      ]
    }
  },

  tyler: {
    label: 'Martin Tyler',
    leadPitch: 0.96,
    leadRate: 0.98,
    analystPitch: 0.88,
    analystRate: 0.95,
    lines: {
      kickoff: [
        'And we kick off. A measured start in front of a massive crowd here.',
        'The match is underway—early positioning sets the tone.'
      ],
      chance: [
        'Into the box... low strike—just past the far post!',
        'Workable opening on the edge of the area... effort just wide.'
      ],
      save: [
        'Into the box... low strike—and a strong stop by the keeper! Parry away from danger.'
      ],
      post: [
        'Off the post! So close to breaking the deadlock.'
      ],
      goal: [
        'It is in! Clinical finish right into the corner—and that changes the complexion of the match!'
      ],
      foul: [
        'Free kick given right there—a mistimed tackle breaks up the rhythm.'
      ]
    },
    analystLines: {
      kickoff: [
        'Early signs show a compact mid-block—they are happy to cede possession outside dangerous zones and protect the box.'
      ],
      chance: [
        'Good movement off the ball to create the lane, just lacking a fraction of precision on the finish.'
      ],
      save: [
        'Good body position from the goalkeeper there—stayed big and didn’t go down early.'
      ],
      post: [
        'A fraction of an inch away—the angles were right, the bounce just didn’t favor them.'
      ],
      goal: [
        'Once they won the second ball in midfield, the transition was immediate and ruthless.'
      ],
      foul: [
        'A necessary stop to reset their defensive shape after losing possession.'
      ]
    }
  },

  champion: {
    label: 'Jon Champion',
    leadPitch: 1.02,
    leadRate: 1.08,
    analystPitch: 0.94,
    analystRate: 1.0,
    lines: {
      kickoff: [
        'The whistle blows and we are off—high tempo right from the first ten seconds!'
      ],
      chance: [
        'Quick one-two on the edge of the area, curling effort toward the far post—just over the bar!'
      ],
      save: [
        'Crisp shot through traffic—pushed away by the keeper!'
      ],
      post: [
        'Smacked against the upright—what a let-off!'
      ],
      goal: [
        'WHAT A STRIKE! Hammered home and the crowd erupts!'
      ],
      foul: [
        'Whistle goes—heavy contact in the challenge.'
      ]
    },
    analystLines: {
      kickoff: [
        'They are pressing in pairs whenever the ball goes wide—trying to force a hurried clearance.'
      ],
      chance: [
        'Great tempo in tight spaces, though leaning back slightly took the sting out of the finish.'
      ],
      save: [
        'Sharp reaction to pick the ball up late and divert it out of danger.'
      ],
      post: [
        'That was hit with real venom—the frame of the goal took the punishment.'
      ],
      goal: [
        'That came from winning the duel on the touchline and attacking the space before the back four could reset.'
      ],
      foul: [
        'They tried to snuff out the counter early—a clear foul to halt the break.'
      ]
    }
  },

  hudson: {
    label: 'Ray Hudson',
    leadPitch: 1.12,
    leadRate: 1.12,
    analystPitch: 0.91,
    analystRate: 0.97,
    lines: {
      kickoff: [
        'We are rolling, magisterial! The atmosphere is electric and the ball is alive!'
      ],
      chance: [
        'Oh, velvet touch! Dancing past a challenge and unleashing a rocket—just wide!'
      ],
      save: [
        'Thunderbolt of a shot—denied by an acrobatic stop!'
      ],
      post: [
        'Oh, velvet touch! Dancing past a challenge and unleashing a rocket—oooh, off the post!'
      ],
      goal: [
        'SCORCHING GOAL! Sensational, outrageous finish—pure magic on the grass!'
      ],
      foul: [
        'Oof, crunching contact—the referee steps in immediately!'
      ]
    },
    analystLines: {
      kickoff: [
        'They are looking to switch play quickly from flank to flank to stretch the defensive block.'
      ],
      chance: [
        'Brilliant close control under pressure there—he kept his balance just enough to get the shot off.'
      ],
      save: [
        'Remarkable agility to get across the goal-mouth and tip that away.'
      ],
      post: [
        'Pure artistry in the build-up, just a whisker away from a screamer.'
      ],
      goal: [
        'He spotted the goalkeeper’s weight shifting to the near post and picked the far corner cleanly.'
      ],
      foul: [
        'Over-committed into the tackle—gives the attacking side a chance to relieve pressure.'
      ]
    }
  }
};

export class StadiumAudioEngine {
  constructor(options = {}) {
    this.ctx = null;
    this.masterGain = null;
    this.crowdGain = null;
    this.crowdFilter = null;
    this.chantGain = null;
    this.sfxGain = null;

    this.volumes = {
      master: options.masterVolume ?? 0.85,
      crowd: options.crowdVolume ?? 0.72,
      sfx: options.sfxVolume ?? 0.85,
      commentary: options.commentaryVolume ?? 0.95
    };

    this.styleKey = COMMENTARY_BANK[options.style] ? options.style : 'drury';
    this.commentaryEnabled = options.commentaryEnabled ?? true;
    this.muted = false;
    this.isStarted = false;
    this.lastCommentTime = 0;
  }

  /**
   * Must be called on a user gesture (tap/click/kickoff) so Web Audio & Speech unlock cleanly.
   */
  unlock() {
    if (this.isStarted) {
      if (this.ctx && this.ctx.state === 'suspended') {
        this.ctx.resume().catch(() => {});
      }
      return;
    }

    if (typeof window === 'undefined') return;
    const AudioCtx = window.AudioContext || window.webkitAudioContext;
    if (!AudioCtx) return;

    this.ctx = new AudioCtx();

    this.masterGain = this.ctx.createGain();
    this.crowdGain = this.ctx.createGain();
    this.chantGain = this.ctx.createGain();
    this.sfxGain = this.ctx.createGain();

    // Bandpass filter for stadium crowd murmur & fan roar
    this.crowdFilter = this.ctx.createBiquadFilter();
    this.crowdFilter.type = 'bandpass';
    this.crowdFilter.frequency.value = 520;
    this.crowdFilter.Q.value = 0.65;

    this.crowdFilter.connect(this.crowdGain);
    this.crowdGain.connect(this.masterGain);
    this.chantGain.connect(this.masterGain);
    this.sfxGain.connect(this.masterGain);
    this.masterGain.connect(this.ctx.destination);

    this.applyVolumes();
    this._startContinuousCrowdBed();
    this._startSupporterChantPulse();
    this.isStarted = true;
  }

  applyVolumes() {
    if (!this.ctx || !this.masterGain) return;
    const now = this.ctx.currentTime;
    const m = this.muted ? 0 : this.volumes.master;
    this.masterGain.gain.setTargetAtTime(m, now, 0.05);
    this.crowdGain.gain.setTargetAtTime(this.volumes.crowd * 0.35, now, 0.08);
    this.sfxGain.gain.setTargetAtTime(this.volumes.sfx, now, 0.05);
  }

  setVolume(channel, value) {
    const clamped = Math.max(0, Math.min(1, value));
    if (channel in this.volumes) {
      this.volumes[channel] = clamped;
      this.applyVolumes();
    }
  }

  setCommentaryStyle(styleKey) {
    if (COMMENTARY_BANK[styleKey]) {
      this.styleKey = styleKey;
    }
  }

  setCommentaryEnabled(enabled) {
    this.commentaryEnabled = Boolean(enabled);
    if (!this.commentaryEnabled && typeof window !== 'undefined' && 'speechSynthesis' in window) {
      window.speechSynthesis.cancel();
    }
  }

  _createNoiseBuffer(seconds = 3) {
    const length = Math.floor(this.ctx.sampleRate * seconds);
    const buffer = this.ctx.createBuffer(1, length, this.ctx.sampleRate);
    const data = buffer.getChannelData(0);
    let lastOut = 0;
    for (let i = 0; i < length; i++) {
      const white = Math.random() * 2 - 1;
      // Pink-ish warmth for stadium crowd
      data[i] = (lastOut + 0.04 * white) / 1.04;
      lastOut = data[i];
      data[i] *= 2.8;
    }
    return buffer;
  }

  _startContinuousCrowdBed() {
    const noiseBuffer = this._createNoiseBuffer(4);
    const src = this.ctx.createBufferSource();
    src.buffer = noiseBuffer;
    src.loop = true;
    src.connect(this.crowdFilter);
    src.start();
  }

  _startSupporterChantPulse() {
    // Rhythmic low-mid terrace chant swell in the background
    const osc = this.ctx.createOscillator();
    const chantFilter = this.ctx.createBiquadFilter();
    osc.type = 'sawtooth';
    osc.frequency.value = 115;

    chantFilter.type = 'lowpass';
    chantFilter.frequency.value = 260;

    this.chantGain.gain.value = 0.0;
    osc.connect(chantFilter);
    chantFilter.connect(this.chantGain);
    osc.start();

    this._chantOsc = osc;
  }

  /**
   * Modulates crowd murmur, supporter chant & excitement (0..1) dynamically during play.
   */
  updateAtmosphere(excitement = 0.25, timeSec = 0) {
    if (!this.ctx || this.muted || !this.isStarted) return;
    const now = this.ctx.currentTime;
    const clamped = Math.max(0, Math.min(1, excitement));

    // Higher excitement -> slightly brighter roar & louder crowd bed
    const targetFreq = 460 + clamped * 520 + Math.sin(timeSec * 1.4) * 45;
    const targetCrowdLevel = (0.22 + clamped * 0.68) * this.volumes.crowd;
    this.crowdFilter.frequency.setTargetAtTime(targetFreq, now, 0.15);
    this.crowdGain.gain.setTargetAtTime(targetCrowdLevel, now, 0.15);

    // Subtle rhythmic chant wave when match is lively
    const chantPulse = (Math.sin(timeSec * 3.2) * 0.5 + 0.5) * clamped * 0.045 * this.volumes.crowd;
    this.chantGain.gain.setTargetAtTime(chantPulse, now, 0.12);
  }

  /**
   * Burst of stadium fan roar / gasp / celebration cheer.
   */
  triggerFanRoar(intensity = 0.9, durationSec = 2.4) {
    if (!this.ctx || this.muted) return;
    this.unlock();

    const now = this.ctx.currentTime;
    const roarBuf = this._createNoiseBuffer(Math.max(1, durationSec));
    const src = this.ctx.createBufferSource();
    src.buffer = roarBuf;

    const filter = this.ctx.createBiquadFilter();
    filter.type = 'bandpass';
    filter.frequency.setValueAtTime(580, now);
    filter.frequency.exponentialRampToValueAtTime(920, now + durationSec * 0.25);
    filter.frequency.exponentialRampToValueAtTime(420, now + durationSec);
    filter.Q.value = 0.7;

    const gain = this.ctx.createGain();
    const peak = Math.min(1.0, intensity) * 0.65 * this.volumes.crowd * this.volumes.master;
    gain.gain.setValueAtTime(0.001, now);
    gain.gain.linearRampToValueAtTime(peak, now + 0.18);
    gain.gain.exponentialRampToValueAtTime(0.001, now + durationSec);

    src.connect(filter);
    filter.connect(gain);
    gain.connect(this.ctx.destination);
    src.start(now);
    src.stop(now + durationSec + 0.05);
  }

  /**
   * Pitch SFX: 'kick' | 'shot' | 'whistle' | 'post' | 'gasp'
   */
  playSfx(type = 'kick', power = 0.7) {
    if (!this.ctx || this.muted) return;
    this.unlock();

    const now = this.ctx.currentTime;
    const vol = Math.min(1, power) * this.volumes.sfx * this.volumes.master;

    if (type === 'kick' || type === 'shot') {
      const osc = this.ctx.createOscillator();
      const gain = this.ctx.createGain();
      osc.type = 'sine';
      const startFreq = type === 'shot' ? 165 : 130;
      osc.frequency.setValueAtTime(startFreq, now);
      osc.frequency.exponentialRampToValueAtTime(38, now + 0.14);

      gain.gain.setValueAtTime(vol * 0.75, now);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.15);

      osc.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start(now);
      osc.stop(now + 0.16);
    } else if (type === 'post') {
      const osc = this.ctx.createOscillator();
      const gain = this.ctx.createGain();
      osc.type = 'triangle';
      osc.frequency.setValueAtTime(540, now);
      osc.frequency.exponentialRampToValueAtTime(210, now + 0.28);

      gain.gain.setValueAtTime(vol * 0.6, now);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.3);

      osc.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start(now);
      osc.stop(now + 0.32);
    } else if (type === 'whistle') {
      const osc = this.ctx.createOscillator();
      const lfo = this.ctx.createOscillator();
      const lfoGain = this.ctx.createGain();
      const gain = this.ctx.createGain();

      osc.type = 'sine';
      osc.frequency.setValueAtTime(2750, now);

      // Pea-whistle trill
      lfo.type = 'sine';
      lfo.frequency.value = 34;
      lfoGain.gain.value = 95;
      lfo.connect(lfoGain);
      lfoGain.connect(osc.frequency);

      gain.gain.setValueAtTime(0.001, now);
      gain.gain.linearRampToValueAtTime(vol * 0.28, now + 0.02);
      gain.gain.setValueAtTime(vol * 0.28, now + 0.34);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.45);

      osc.connect(gain);
      gain.connect(this.ctx.destination);
      lfo.start(now);
      osc.start(now);
      lfo.stop(now + 0.46);
      osc.stop(now + 0.46);
    } else if (type === 'gasp') {
      this.triggerFanRoar(0.65, 0.9);
    }
  }

  _speakLine(text, { pitch = 1.0, rate = 1.0, role = 'lead' } = {}) {
    if (!this.commentaryEnabled || this.muted) return;
    if (typeof window === 'undefined' || !('speechSynthesis' in window)) return;

    const utter = new SpeechSynthesisUtterance(text);
    utter.lang = 'en-GB';
    utter.pitch = pitch;
    utter.rate = rate;
    utter.volume = Math.max(0, Math.min(1, this.volumes.commentary * this.volumes.master));

    // Pick available English voices if present so Lead and Analyst sound distinct
    const voices = window.speechSynthesis.getVoices();
    const enVoices = voices.filter((v) => v.lang && v.lang.toLowerCase().startsWith('en'));
    if (enVoices.length >= 2) {
      utter.voice = role === 'analyst' ? enVoices[1] : enVoices[0];
    } else if (enVoices.length === 1) {
      utter.voice = enVoices[0];
    }

    window.speechSynthesis.speak(utter);
  }

  /**
   * Triggers 2-person audio commentary (Lead Play-by-Play + Pitch-Side Analyst)
   * with NO on-screen subtitles or captions.
   * `eventType`: 'kickoff' | 'chance' | 'save' | 'post' | 'goal' | 'foul'
   */
  triggerDualCommentary(eventType = 'chance', options = {}) {
    if (!this.commentaryEnabled || this.muted) return;

    const nowMs = performance.now();
    const minGapMs = options.force ? 0 : 2800;
    if (nowMs - this.lastCommentTime < minGapMs) return;
    this.lastCommentTime = nowMs;

    const pack = COMMENTARY_BANK[this.styleKey] || COMMENTARY_BANK.drury;
    const leadPool = pack.lines[eventType] || pack.lines.chance;
    const analystPool = pack.analystLines[eventType] || pack.analystLines.chance;

    const leadLine = leadPool[Math.floor(Math.random() * leadPool.length)];
    const analystLine = analystPool[Math.floor(Math.random() * analystPool.length)];

    if (options.interrupt && typeof window !== 'undefined' && 'speechSynthesis' in window) {
      window.speechSynthesis.cancel();
    }

    // 1. Lead Play-by-Play speaks first
    this._speakLine(leadLine, {
      pitch: pack.leadPitch,
      rate: pack.leadRate,
      role: 'lead'
    });

    // 2. Pitch-Side Analyst follows shortly after for tactical breakdown
    const includeAnalyst = options.includeAnalyst !== false;
    if (includeAnalyst && analystLine) {
      const delayMs = eventType === 'goal' ? 2100 : 1500;
      setTimeout(() => {
        if (!this.commentaryEnabled || this.muted) return;
        this._speakLine(analystLine, {
          pitch: pack.analystPitch,
          rate: pack.analystRate,
          role: 'analyst'
        });
      }, delayMs);
    }
  }
}
