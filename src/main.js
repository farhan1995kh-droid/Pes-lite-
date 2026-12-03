// src/main.js
import { CampNouMatchController } from './gameplay/matchController.js';
import { IntegratedCampNouMatch } from './match/fullMatchWithLineupAndMotm.js';

export { CampNouMatchController, IntegratedCampNouMatch };

export function mountCampNouMatch(containerId = 'game-stage', options = {}) {
  if (typeof document === 'undefined') return null;
  const container = document.getElementById(containerId);
  if (!container) return null;

  const game = new IntegratedCampNouMatch(container, {
    homeTeamKey: 'argentina',
    awayTeamKey: 'barcelona',
    lightingMode: 'night',
    commentaryStyle: 'drury',
    commentaryEnabled: true, // Audio only; zero on-screen subtitles
    matchDurationSec: 120,
    ...options
  });

  if (options.skipLineup) {
    game.startMatchLoop();
  } else {
    // Opens Pre-Match Lineup first -> Kick Off -> Full-time Man of the Match screen
    game.openPreMatchAndPlay();
  }
  return game;
}

if (typeof document !== 'undefined' && document.getElementById('game-stage')) {
  window.campNouMatch = mountCampNouMatch('game-stage');
}
