// src/gameplay/squadsAndMotm.js
/**
 * Full Squads for Argentina (National Team) & FC Barcelona (Club),
 * Pre-Match Lineup selector, and Post-Match Man of the Match (MOTM) calculator.
 */

export const SQUADS_DB = {
  argentina: {
    id: 'argentina',
    name: 'Argentina',
    short: 'ARG',
    type: 'national',
    formation: '4-3-3',
    jerseyColor: 0x75aadb,
    accentColor: 0xffffff,
    shortsColor: 0x0f172a,
    sockColor: 0xf8fafc,
    bootColor: 0x38bdf8,
    players: [
      { id: 'arg_23', num: 23, name: 'E. Martínez', pos: 'GK', ovr: 89, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_12', num: 12, name: 'G. Rulli', pos: 'GK', ovr: 83, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_1',  num: 1,  name: 'J. Musso', pos: 'GK', ovr: 82, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_13', num: 13, name: 'C. Romero', pos: 'CB', ovr: 88, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_6',  num: 6,  name: 'Li. Martínez', pos: 'CB', ovr: 86, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_19', num: 19, name: 'N. Otamendi', pos: 'CB', ovr: 82, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_2',  num: 2,  name: 'L. Balerdi', pos: 'CB', ovr: 81, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_25', num: 25, name: 'F. Medina', pos: 'CB', ovr: 81, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_26', num: 26, name: 'N. Molina', pos: 'RB', ovr: 84, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_4',  num: 4,  name: 'G. Montiel', pos: 'RB', ovr: 81, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_3',  num: 3,  name: 'N. Tagliafico', pos: 'LB', ovr: 82, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_7',  num: 7,  name: 'R. De Paul', pos: 'CM', ovr: 86, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_20', num: 20, name: 'A. Mac Allister', pos: 'CM', ovr: 88, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_24', num: 24, name: 'E. Fernández', pos: 'CMF', ovr: 86, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_5',  num: 5,  name: 'L. Paredes', pos: 'DMF', ovr: 83, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_11', num: 11, name: 'G. Lo Celso', pos: 'AMF', ovr: 83, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_14', num: 14, name: 'E. Palacios', pos: 'CM', ovr: 84, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_8',  num: 8,  name: 'V. Barco', pos: 'LB', ovr: 81, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_10', num: 10, name: 'L. Messi', pos: 'RWF', ovr: 108, specialTag: 'BEST IN THE WORLD', rating: 7.6, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_9',  num: 9,  name: 'J. Álvarez', pos: 'CF', ovr: 88, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_22', num: 22, name: 'La. Martínez', pos: 'CF', ovr: 89, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_15', num: 15, name: 'N. González', pos: 'LWF', ovr: 84, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_16', num: 16, name: 'T. Almada', pos: 'AMF', ovr: 83, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_17', num: 17, name: 'G. Simeone', pos: 'RWF', ovr: 82, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_18', num: 18, name: 'Nico Paz', pos: 'AMF', ovr: 83, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'arg_21', num: 21, name: 'J. M. López', pos: 'CF', ovr: 81, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 }
    ]
  },

  barcelona: {
    id: 'barcelona',
    name: 'FC Barcelona',
    short: 'BAR',
    type: 'club',
    formation: '4-3-3',
    jerseyColor: 0x004d98,
    accentColor: 0xa50044,
    shortsColor: 0x0f172a,
    sockColor: 0x004d98,
    bootColor: 0xfacc15,
    players: [
      { id: 'bar_1',  num: 1,  name: 'Joan Garcia', pos: 'GK', ovr: 86, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_13', num: 13, name: 'W. Szczęsny', pos: 'GK', ovr: 84, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_25', num: 25, name: 'D. Livaković', pos: 'GK', ovr: 83, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_2',  num: 2,  name: 'João Cancelo', pos: 'RB', ovr: 86, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_3',  num: 3,  name: 'A. Balde', pos: 'LB', ovr: 85, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_5',  num: 5,  name: 'Pau Cubarsí', pos: 'CB', ovr: 86, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_12', num: 12, name: 'Xavi Espart', pos: 'RB', ovr: 79, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_15', num: 15, name: 'A. Christensen', pos: 'CB', ovr: 84, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_18', num: 18, name: 'Gerard Martín', pos: 'LB', ovr: 80, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_23', num: 23, name: 'J. Koundé', pos: 'RB', ovr: 87, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_24', num: 24, name: 'Eric García', pos: 'CB', ovr: 83, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_4',  num: 4,  name: 'Brian Fariñas', pos: 'CMF', ovr: 79, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_6',  num: 6,  name: 'Gavi', pos: 'CM', ovr: 86, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_7',  num: 7,  name: 'Fermín López', pos: 'AMF', ovr: 85, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_8',  num: 8,  name: 'Pedri', pos: 'CM', ovr: 90, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_16', num: 16, name: 'Rodri', pos: 'DMF', ovr: 91, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_20', num: 20, name: 'Dani Olmo', pos: 'AMF', ovr: 87, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_21', num: 21, name: 'F. de Jong', pos: 'CMF', ovr: 87, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_22', num: 22, name: 'Marc Bernal', pos: 'DMF', ovr: 83, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_9',  num: 9,  name: 'Gabriel Jesus', pos: 'CF', ovr: 85, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_10', num: 10, name: 'Lamine Yamal', pos: 'RWF', ovr: 90, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_11', num: 11, name: 'Raphinha', pos: 'LWF', ovr: 89, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_14', num: 14, name: 'K. Adeyemi', pos: 'LWF', ovr: 84, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_17', num: 17, name: 'A. Gordon', pos: 'LWF', ovr: 85, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_19', num: 19, name: 'R. Bardghji', pos: 'RWF', ovr: 81, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_27', num: 27, name: 'Jesse Bisiwu', pos: 'FW', ovr: 78, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'bar_29', num: 29, name: 'H. Abdelkarim', pos: 'FW', ovr: 78, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 }
    ]
  },

  bangladesh: {
    id: 'bangladesh',
    name: 'Bangladesh',
    short: 'BAN',
    type: 'national',
    formation: '4-3-3',
    // Home Kit: Iconic Green with Red accents; Away Kit: White / Crimson Red
    jerseyColor: 0x15803d,
    accentColor: 0xdc2626,
    shortsColor: 0x0f172a,
    sockColor: 0x15803d,
    bootColor: 0xfacc15,
    awayKit: {
      jerseyColor: 0xf8fafc,
      accentColor: 0xb91c1c,
      shortsColor: 0x991b1b,
      sockColor: 0xf8fafc
    },
    players: [
      { id: 'ban_1',  num: 1,  name: 'Mehedi Hasan Srabon', pos: 'GK',  ovr: 79, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_2',  num: 2,  name: 'Zidane Yousuf',        pos: 'DF',  ovr: 76, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_3',  num: 3,  name: 'Rahmat Mia',          pos: 'DF',  ovr: 78, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_4',  num: 4,  name: 'Topu Barman',         pos: 'DF',  ovr: 81, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_5',  num: 5,  name: 'Md Ridoy',            pos: 'MF',  ovr: 78, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_6',  num: 6,  name: 'Jamal Bhuyan',        pos: 'MF',  ovr: 80, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_7',  num: 7,  name: 'Shekh Morsalin',      pos: 'FW',  ovr: 81, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_8',  num: 8,  name: 'Hamza Choudhury',     pos: 'MF',  ovr: 85, rating: 7.2, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_9',  num: 9,  name: 'Shuki Itofusa',       pos: 'FW',  ovr: 77, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_10', num: 10, name: 'Rakib Hossain',       pos: 'FW',  ovr: 81, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_11', num: 11, name: 'Foysal Ahmed Fahim',  pos: 'FW',  ovr: 79, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_12', num: 12, name: 'Bishwanath Ghosh',    pos: 'DF',  ovr: 78, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_13', num: 13, name: 'Mitul Marma',         pos: 'GK',  ovr: 78, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_14', num: 14, name: 'Tariq Kazi',          pos: 'DF',  ovr: 80, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_15', num: 15, name: 'Fahamedul Islam',     pos: 'FW',  ovr: 80, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_16', num: 16, name: 'Md Sohel Rana',       pos: 'MF',  ovr: 77, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_17', num: 17, name: 'Sohel Rana',          pos: 'MF',  ovr: 79, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_18', num: 18, name: 'Sujon Hossain',       pos: 'GK',  ovr: 75, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_19', num: 19, name: 'Zayyan Ahmed',        pos: 'DF',  ovr: 78, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_20', num: 20, name: 'Farhaan Ali Wahid',   pos: 'FW',  ovr: 78, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_21', num: 21, name: 'Quazem Shah',         pos: 'MF',  ovr: 77, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_22', num: 22, name: 'Md Saad Uddin',       pos: 'DF',  ovr: 79, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_23', num: 23, name: 'Shamit Shome',        pos: 'MF',  ovr: 82, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_24', num: 24, name: 'Abdullah Omar Sajib', pos: 'DF',  ovr: 76, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_25', num: 25, name: 'Md Taj Uddin',        pos: 'DF',  ovr: 77, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_26', num: 26, name: 'Mahe Khan',           pos: 'FW',  ovr: 76, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_27', num: 27, name: 'Mohammad Ibrahim',    pos: 'FW',  ovr: 78, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 },
      { id: 'ban_28', num: 28, name: 'Minhazul Karim Shadin', pos: 'FW', ovr: 77, rating: 7.0, goals: 0, assists: 0, saves: 0, keyPasses: 0 }
    ]
  }
};

function positionGroup(pos = '') {
  const p = String(pos).toUpperCase();
  if (p === 'GK') return 'GK';
  if (['CB', 'LB', 'RB', 'DF', 'LWB', 'RWB'].includes(p)) return 'DEF';
  if (['CM', 'CMF', 'DMF', 'AMF', 'LMF', 'RMF', 'MF'].includes(p)) return 'MID';
  return 'FWD';
}

/**
 * Clones a squad so match stats (goals, assists, saves, ratings) mutate cleanly per match,
 * selecting a balanced 4-3-3 Starting XI (1 GK, 4 DEF, 3 MID, 3 FWD by highest OVR).
 */
export function createMatchSquadState(teamKey) {
  const base = SQUADS_DB[teamKey] || SQUADS_DB.barcelona;
  const players = base.players.map((p) => ({
    ...p,
    starter: false,
    rating: p.rating ?? 7.0,
    goals: 0,
    assists: 0,
    saves: 0,
    keyPasses: 0
  }));

  const quotas = { GK: 1, DEF: 4, MID: 3, FWD: 3 };
  const starterIds = new Set();

  for (const [group, count] of Object.entries(quotas)) {
    const picked = players
      .filter((p) => positionGroup(p.pos) === group)
      .sort((a, b) => b.ovr - a.ovr)
      .slice(0, count);
    for (const p of picked) starterIds.add(p.id);
  }

  if (starterIds.size < 11) {
    const remaining = players
      .filter((p) => !starterIds.has(p.id))
      .sort((a, b) => b.ovr - a.ovr);
    for (const p of remaining) {
      if (starterIds.size >= 11) break;
      starterIds.add(p.id);
    }
  }

  for (const p of players) {
    p.starter = starterIds.has(p.id);
  }

  return {
    ...base,
    players
  };
}

/**
 * Records a match event and dynamically updates player match rating (5.0 - 10.0 scale).
 */
export function recordPlayerEvent(squadState, playerId, eventType) {
  if (!squadState) return;
  const player = squadState.players.find((p) => p.id === playerId);
  if (!player) return;

  if (eventType === 'goal') {
    player.goals += 1;
    player.rating = Math.min(10.0, +(player.rating + 1.1).toFixed(1));
  } else if (eventType === 'assist') {
    player.assists += 1;
    player.rating = Math.min(10.0, +(player.rating + 0.7).toFixed(1));
  } else if (eventType === 'save') {
    player.saves += 1;
    player.rating = Math.min(10.0, +(player.rating + 0.4).toFixed(1));
  } else if (eventType === 'key_pass') {
    player.keyPasses += 1;
    player.rating = Math.min(10.0, +(player.rating + 0.25).toFixed(1));
  }
}

/**
 * Computes Man of the Match across both squads at full-time.
 */
export function computeManOfTheMatch(homeSquad, awaySquad, score) {
  const candidates = [
    ...(homeSquad?.players || []).map((p) => ({ ...p, teamName: homeSquad.name, teamShort: homeSquad.short })),
    ...(awaySquad?.players || []).map((p) => ({ ...p, teamName: awaySquad.name, teamShort: awaySquad.short }))
  ];

  // Ensure meaningful rating spread if match ended 0-0 with few logged events
  for (const c of candidates) {
    if (c.goals === 0 && c.assists === 0 && c.saves === 0 && c.keyPasses === 0) {
      const ovrBonus = ((c.ovr - 80) / 100) * 0.6;
      c.rating = Math.min(9.9, +(7.0 + ovrBonus + Math.random() * 0.4).toFixed(1));
    }
  }

  candidates.sort((a, b) => {
    const scoreA = a.rating + a.goals * 1.2 + a.assists * 0.8 + a.saves * 0.35;
    const scoreB = b.rating + b.goals * 1.2 + b.assists * 0.8 + b.saves * 0.35;
    return scoreB - scoreA;
  });

  const winner = candidates[0] || {
    name: 'L. Messi',
    pos: 'RWF',
    ovr: 108,
    rating: 9.4,
    goals: 1,
    assists: 1,
    keyPasses: 2,
    teamName: 'Argentina',
    teamShort: 'ARG'
  };

  return {
    player: winner,
    scoreText: `${homeSquad?.short || 'HOME'} ${score?.home ?? 0} - ${score?.away ?? 0} ${awaySquad?.short || 'AWAY'}`,
    summary: `${winner.name} (${winner.teamShort}, ${winner.pos}) • Rating ${winner.rating.toFixed(1)} • ${winner.goals}G ${winner.assists}A`
  };
}

function escapeHtml(value) {
  return String(value ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

/**
 * Renders Pre-Match Lineup overlay (swap starters/subs) + Post-Match Man of the Match overlay
 * into a target DOM container.
 */
export class LineupAndMotmOverlay {
  constructor(hostEl, callbacks = {}) {
    this.host = hostEl;
    this.callbacks = callbacks;
    this.rootEl = document.createElement('div');
    this.rootEl.style.cssText = `
      position: fixed; inset: 0; z-index: 40; display: none;
      align-items: center; justify-content: center;
      background: rgba(4, 10, 22, 0.84); backdrop-filter: blur(6px);
      font-family: system-ui, -apple-system, sans-serif; color: #f8fafc; padding: 14px;
    `;
    this.host.appendChild(this.rootEl);
  }

  hide() {
    this.rootEl.style.display = 'none';
    this.rootEl.innerHTML = '';
  }

  /**
   * Opens Pre-Match Lineup screen where user can toggle starters/substitutes & start match.
   */
  openPreMatchLineup(homeSquad, awaySquad, onStartMatch) {
    let activeSide = 'home';
    let selectedStarterIdx = null;

    const render = () => {
      const squad = activeSide === 'home' ? homeSquad : awaySquad;
      const starters = squad.players.filter((p) => p.starter);
      const subs = squad.players.filter((p) => !p.starter);

      this.rootEl.style.display = 'flex';
      this.rootEl.innerHTML = `
        <div style="width:100%;max-width:760px;max-height:92vh;overflow-y:auto;background:#0b1528;border:1px solid rgba(56,189,248,0.35);border-radius:14px;padding:16px;">
          <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap;margin-bottom:12px;">
            <div>
              <div style="font-size:11px;letter-spacing:1.2px;color:#38bdf8;font-weight:700;">PRE-MATCH TEAM LINEUP</div>
              <div style="font-size:18px;font-weight:800;">${escapeHtml(homeSquad.name)} vs ${escapeHtml(awaySquad.name)}</div>
            </div>
            <div style="display:flex;gap:8px;">
              <button id="tab-home" style="padding:7px 14px;border-radius:8px;border:none;cursor:pointer;font-weight:700;background:${activeSide==='home'?'#0284c7':'#1e293b'};color:#fff;">${escapeHtml(homeSquad.name)}</button>
              <button id="tab-away" style="padding:7px 14px;border-radius:8px;border:none;cursor:pointer;font-weight:700;background:${activeSide==='away'?'#0284c7':'#1e293b'};color:#fff;">${escapeHtml(awaySquad.name)}</button>
            </div>
          </div>

          <div style="font-size:12px;color:#94a3b8;margin-bottom:10px;">
            Formation: <strong style="color:#facc15;">${escapeHtml(squad.formation)}</strong> — Tap a starter or sub to swap into Starting XI.
          </div>

          <div style="font-size:12px;font-weight:700;color:#38bdf8;margin-bottom:6px;">STARTING XI (${starters.length}/11)</div>
          <div id="starters-grid" style="display:grid;grid-template-columns:repeat(auto-fill,minmax(150px,1fr));gap:6px;margin-bottom:14px;"></div>

          <div style="font-size:12px;font-weight:700;color:#facc15;margin-bottom:6px;">SUBSTITUTES (${subs.length})</div>
          <div id="subs-grid" style="display:grid;grid-template-columns:repeat(auto-fill,minmax(150px,1fr));gap:6px;margin-bottom:16px;"></div>

          <div style="display:flex;justify-content:flex-end;gap:10px;">
            <button id="btn-kickoff" style="padding:10px 22px;border-radius:10px;border:none;cursor:pointer;font-weight:800;font-size:14px;background:linear-gradient(90deg,#0284c7,#2563eb);color:#fff;">KICK OFF MATCH</button>
          </div>
        </div>
      `;

      const startersGrid = this.rootEl.querySelector('#starters-grid');
      const subsGrid = this.rootEl.querySelector('#subs-grid');

      starters.forEach((p) => {
        const isPicked = selectedStarterIdx === p.id;
        const card = document.createElement('button');
        card.type = 'button';
        card.style.cssText = `
          text-align:left;padding:8px 10px;border-radius:8px;cursor:pointer;
          background:${isPicked ? '#1d4ed8' : '#111e36'};
          border:1px solid ${isPicked ? '#facc15' : 'rgba(148,163,184,0.2)'};
          color:#f8fafc;
        `;
        const meta = document.createElement('div');
        meta.style.cssText = 'font-size:10px;color:#94a3b8;';
        meta.textContent = `#${p.num} · ${p.pos} · OVR ${p.ovr}`;
        const label = document.createElement('div');
        label.style.cssText = 'font-size:13px;font-weight:700;';
        label.textContent = p.name;
        card.append(meta, label);
        card.onclick = () => {
          selectedStarterIdx = selectedStarterIdx === p.id ? null : p.id;
          render();
        };
        startersGrid.appendChild(card);
      });

      subs.forEach((p) => {
        const card = document.createElement('button');
        card.type = 'button';
        card.style.cssText = `
          text-align:left;padding:8px 10px;border-radius:8px;cursor:pointer;
          background:#0f172a;border:1px solid rgba(148,163,184,0.16);color:#e2e8f0;
        `;
        const meta = document.createElement('div');
        meta.style.cssText = 'font-size:10px;color:#94a3b8;';
        meta.textContent = `#${p.num} · ${p.pos} · OVR ${p.ovr}`;
        const label = document.createElement('div');
        label.style.cssText = 'font-size:13px;font-weight:600;';
        label.textContent = p.name;
        card.append(meta, label);
        card.onclick = () => {
          if (selectedStarterIdx) {
            const starterObj = squad.players.find((x) => x.id === selectedStarterIdx);
            if (starterObj) {
              starterObj.starter = false;
              p.starter = true;
              selectedStarterIdx = null;
              render();
            }
          }
        };
        subsGrid.appendChild(card);
      });

      this.rootEl.querySelector('#tab-home').onclick = () => {
        activeSide = 'home';
        selectedStarterIdx = null;
        render();
      };
      this.rootEl.querySelector('#tab-away').onclick = () => {
        activeSide = 'away';
        selectedStarterIdx = null;
        render();
      };
      this.rootEl.querySelector('#btn-kickoff').onclick = () => {
        this.hide();
        if (onStartMatch) onStartMatch(homeSquad, awaySquad);
      };
    };

    render();
  }

  /**
   * Opens Post-Match Man of the Match screen.
   */
  openManOfTheMatch(motmResult, onPlayAgain) {
    const p = motmResult.player;
    this.rootEl.style.display = 'flex';
    this.rootEl.innerHTML = `
      <div style="width:100%;max-width:440px;background:linear-gradient(160deg,#0f172a,#0b1d3a);border:2px solid #facc15;border-radius:16px;padding:20px;text-align:center;">
        <div style="font-size:11px;letter-spacing:1.6px;color:#facc15;font-weight:800;">MAN OF THE MATCH</div>
        <div style="font-size:13px;color:#94a3b8;margin-top:4px;">${escapeHtml(motmResult.scoreText)}</div>
        <div style="margin:16px auto;padding:14px;border-radius:12px;background:rgba(2,132,199,0.18);border:1px solid rgba(56,189,248,0.4);">
          <div style="font-size:22px;font-weight:900;color:#fff;">${escapeHtml(p.name)}</div>
          <div style="font-size:12px;color:#38bdf8;font-weight:700;margin-top:2px;">${escapeHtml(p.teamName)} · ${escapeHtml(p.pos)} · OVR ${escapeHtml(p.ovr)}</div>
          <div style="font-size:28px;font-weight:900;color:#facc15;margin-top:8px;">★ ${Number(p.rating).toFixed(1)}</div>
          <div style="font-size:12px;color:#e2e8f0;margin-top:4px;">Goals: <strong>${escapeHtml(p.goals)}</strong> · Assists: <strong>${escapeHtml(p.assists)}</strong> · Key Passes: <strong>${escapeHtml(p.keyPasses ?? 0)}</strong></div>
        </div>
        <button id="btn-rematch" style="width:100%;padding:11px;border-radius:10px;border:none;cursor:pointer;font-weight:800;font-size:14px;background:#facc15;color:#0f172a;">PLAY ANOTHER MATCH</button>
      </div>
    `;

    this.rootEl.querySelector('#btn-rematch').onclick = () => {
      this.hide();
      if (onPlayAgain) onPlayAgain();
    };
  }
}
