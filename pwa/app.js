(() => {
  'use strict';

  // --- PWA Registration & Android Chrome Install Prompt ---
  let deferredInstallPrompt = null;
  const installBtn = document.getElementById('install-pwa-btn');

  if ('serviceWorker' in navigator) {
    window.addEventListener('load', () => {
      navigator.serviceWorker.register('./sw.js').catch(() => {});
    });
  }

  window.addEventListener('beforeinstallprompt', (event) => {
    event.preventDefault();
    deferredInstallPrompt = event;
    installBtn.classList.remove('hidden');
  });

  installBtn.addEventListener('click', async () => {
    if (!deferredInstallPrompt) return;
    deferredInstallPrompt.prompt();
    await deferredInstallPrompt.userChoice;
    deferredInstallPrompt = null;
    installBtn.classList.add('hidden');
  });

  window.addEventListener('appinstalled', () => {
    installBtn.classList.add('hidden');
    const guide = document.getElementById('a2hs-guide');
    if (guide) guide.classList.add('hidden');
  });

  // --- Persisted Free-to-Play Profile ---
  const STORAGE_KEY = 'royal_carrom_pro_pwa_v1';
  const defaultProfile = {
    username: 'Royal Striker',
    avatar: '👑',
    coins: 1250,
    elo: 1200,
    wins: 0,
    played: 0,
    muted: false,
    lastClaimDate: ''
  };

  function loadProfile() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      return raw ? { ...defaultProfile, ...JSON.parse(raw) } : { ...defaultProfile };
    } catch {
      return { ...defaultProfile };
    }
  }

  let profile = loadProfile();
  function saveProfile() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(profile));
    } catch {}
  }

  function rankTitle(elo) {
    if (elo >= 1700) return 'Royal Sovereign';
    if (elo >= 1500) return 'Grandmaster';
    if (elo >= 1350) return 'Duke';
    return 'Knight';
  }

  // --- Web Audio Synthesized Sound Effects ---
  let audioCtx = null;
  function getAudioCtx() {
    if (profile.muted) return null;
    if (!audioCtx) {
      const Ctx = window.AudioContext || window.webkitAudioContext;
      if (Ctx) audioCtx = new Ctx();
    }
    if (audioCtx && audioCtx.state === 'suspended') {
      audioCtx.resume().catch(() => {});
    }
    return audioCtx;
  }

  function playTone(freq, duration, type = 'triangle', gainPeak = 0.25) {
    const ctx = getAudioCtx();
    if (!ctx) return;
    const now = ctx.currentTime;
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(freq, now);
    osc.frequency.exponentialRampToValueAtTime(Math.max(40, freq * 0.45), now + duration);
    gain.gain.setValueAtTime(gainPeak, now);
    gain.gain.exponentialRampToValueAtTime(0.001, now + duration);
    osc.connect(gain);
    gain.connect(ctx.destination);
    osc.start(now);
    osc.stop(now + duration);
  }

  const sounds = {
    hit: (p) => playTone(260 + p * 120, 0.08, 'triangle', 0.22),
    clack: (p) => playTone(520 + p * 180, 0.05, 'sine', 0.16),
    wall: () => playTone(165, 0.06, 'sine', 0.14),
    pocket: () => { playTone(380, 0.09, 'sine', 0.24); setTimeout(() => playTone(560, 0.11, 'sine', 0.18), 55); },
    foul: () => playTone(140, 0.24, 'sawtooth', 0.2),
    win: () => { [523, 659, 784, 1046].forEach((f, i) => setTimeout(() => playTone(f, 0.16, 'triangle', 0.22), i * 95)); }
  };

  // --- Physics Constants & State ---
  const COIN_R = 0.025;
  const STRIKER_R = 0.0325;
  const POCKET_R = 0.0435;
  const POCKET_OFF = 0.056;
  const POCKETS = [
    [POCKET_OFF, POCKET_OFF],
    [1 - POCKET_OFF, POCKET_OFF],
    [POCKET_OFF, 1 - POCKET_OFF],
    [1 - POCKET_OFF, 1 - POCKET_OFF]
  ];
  const BASE_MIN = 0.185;
  const BASE_MAX = 0.815;
  const MAX_SPEED = 2.5;
  const SEATS = ['BOTTOM', 'RIGHT', 'TOP', 'LEFT'];

  let selectedDiff = 'MEDIUM';
  let game = null;
  let rafId = null;

  function strikerCoords(seat, pos) {
    const c = Math.max(BASE_MIN, Math.min(BASE_MAX, pos));
    if (seat === 'BOTTOM') return { x: c, y: 0.835 };
    if (seat === 'TOP') return { x: c, y: 0.165 };
    if (seat === 'RIGHT') return { x: 0.835, y: c };
    return { x: 0.165, y: c };
  }

  function nextSeat(seat, is4P) {
    if (!is4P) return seat === 'BOTTOM' ? 'TOP' : 'BOTTOM';
    return SEATS[(SEATS.indexOf(seat) + 1) % 4];
  }

  function sideFor(seat, is4P) {
    if (is4P) return (seat === 'BOTTOM' || seat === 'TOP') ? 'WHITE' : 'BLACK';
    return seat === 'BOTTOM' ? 'WHITE' : 'BLACK';
  }

  function createRack() {
    const pieces = [{ id: 1, type: 'QUEEN', x: 0.5, y: 0.5, vx: 0, vy: 0, pocketed: false }];
    let id = 2;
    const spacing = COIN_R * 2.08;
    for (let i = 0; i < 6; i++) {
      const a = (i * 60 - 90) * Math.PI / 180;
      pieces.push({
        id: id++,
        type: i % 2 === 0 ? 'WHITE' : 'BLACK',
        x: 0.5 + spacing * Math.cos(a),
        y: 0.5 + spacing * Math.sin(a),
        vx: 0, vy: 0, pocketed: false
      });
    }
    for (let i = 0; i < 12; i++) {
      const a = (i * 30 - 90) * Math.PI / 180;
      const dist = i % 2 === 0 ? spacing * 2 : spacing * Math.sqrt(3);
      pieces.push({
        id: id++,
        type: i % 2 === 0 ? 'WHITE' : 'BLACK',
        x: 0.5 + dist * Math.cos(a),
        y: 0.5 + dist * Math.sin(a),
        vx: 0, vy: 0, pocketed: false
      });
    }
    return pieces;
  }

  function isOverlapping(x, y, pieces) {
    const minD = STRIKER_R + COIN_R + 0.003;
    return pieces.some((p) => !p.pocketed && Math.hypot(p.x - x, p.y - y) < minD);
  }

  function findFreePos(seat, desired, pieces) {
    const clamped = Math.max(BASE_MIN, Math.min(BASE_MAX, desired));
    let xy = strikerCoords(seat, clamped);
    if (!isOverlapping(xy.x, xy.y, pieces)) return clamped;
    for (let i = 1; i <= 50; i++) {
      const up = Math.min(BASE_MAX, clamped + i * 0.012);
      xy = strikerCoords(seat, up);
      if (!isOverlapping(xy.x, xy.y, pieces)) return up;
      const dn = Math.max(BASE_MIN, clamped - i * 0.012);
      xy = strikerCoords(seat, dn);
      if (!isOverlapping(xy.x, xy.y, pieces)) return dn;
    }
    return clamped;
  }

  function startMatch(mode) {
    if (rafId) cancelAnimationFrame(rafId);
    const is4P = mode === '4P_AI' || mode === '4P_PASS';
    const pieces = createRack();
    const pos = findFreePos('BOTTOM', 0.5, pieces);
    const xy = strikerCoords('BOTTOM', pos);
    const seatNames = is4P
      ? (mode === '4P_AI'
          ? { BOTTOM: profile.username, RIGHT: `${selectedDiff} East`, TOP: 'Partner Bot', LEFT: `${selectedDiff} West` }
          : { BOTTOM: profile.username, RIGHT: 'Player 2 (E)', TOP: 'Player 3 (N)', LEFT: 'Player 4 (W)' })
      : { BOTTOM: profile.username, TOP: mode === 'VS_AI' ? `${selectedDiff} Bot` : 'Player 2' };

    game = {
      mode,
      is4P,
      difficulty: selectedDiff,
      pieces,
      seat: 'BOTTOM',
      seatNames,
      queenStatus: 'ON_BOARD', // ON_BOARD, PENDING_WHITE, PENDING_BLACK, COVERED_WHITE, COVERED_BLACK
      striker: { x: xy.x, y: xy.y, sliderPos: pos, vx: 0, vy: 0, pocketed: false, aiming: false, aimX: 0, aimY: 0 },
      shotInProgress: false,
      aiThinking: false,
      winner: null,
      banner: `${seatNames.BOTTOM}'s Turn • Slide & Pull Striker`,
      pocketedThisShot: [],
      strikerPocketed: false,
      preQueen: 'ON_BOARD',
      shooterSeat: 'BOTTOM'
    };

    showScreen('match');
    updateMatchUI();
    drawBoard();
  }

  function isHumanTurn() {
    if (!game || game.winner || game.shotInProgress || game.aiThinking) return false;
    if (game.mode === '2P_PASS' || game.mode === '4P_PASS') return true;
    return game.seat === 'BOTTOM';
  }

  function centerReturnSpot(pieces) {
    const minD = COIN_R * 2.08;
    const active = pieces.filter((p) => !p.pocketed);
    if (!active.some((p) => Math.hypot(p.x - 0.5, p.y - 0.5) < minD)) return { x: 0.5, y: 0.5 };
    for (let r = 1; r <= 7; r++) {
      const rad = r * minD * 0.65;
      for (let s = 0; s < 16; s++) {
        const a = (s * 2 * Math.PI) / 16;
        const cx = 0.5 + rad * Math.cos(a);
        const cy = 0.5 + rad * Math.sin(a);
        if (!active.some((p) => Math.hypot(p.x - cx, p.y - cy) < minD)) return { x: cx, y: cy };
      }
    }
    return { x: 0.5, y: 0.5 };
  }

  function stepPhysics(dt) {
    const sub = 4;
    const sdt = dt / sub;
    const s = game.striker;
    let maxCoinImpact = 0;
    let maxWallImpact = 0;

    for (let step = 0; step < sub; step++) {
      if (!s.pocketed) {
        s.x += s.vx * sdt;
        s.y += s.vy * sdt;
        const sp = Math.hypot(s.vx, s.vy);
        if (sp > 0.015) {
          const ns = Math.max(0, sp * Math.max(0, 1 - 1.45 * sdt) - 0.62 * sdt);
          const sc = ns / sp;
          s.vx *= sc; s.vy *= sc;
        } else { s.vx = 0; s.vy = 0; }

        if (POCKETS.some(([px, py]) => Math.hypot(s.x - px, s.y - py) <= POCKET_R * 0.88)) {
          s.pocketed = true; s.vx = 0; s.vy = 0;
          game.strikerPocketed = true;
          sounds.foul();
        } else {
          if (s.x < STRIKER_R) { s.x = STRIKER_R; maxWallImpact = Math.max(maxWallImpact, -s.vx); s.vx = -s.vx * 0.78; }
          if (s.x > 1 - STRIKER_R) { s.x = 1 - STRIKER_R; maxWallImpact = Math.max(maxWallImpact, s.vx); s.vx = -s.vx * 0.78; }
          if (s.y < STRIKER_R) { s.y = STRIKER_R; maxWallImpact = Math.max(maxWallImpact, -s.vy); s.vy = -s.vy * 0.78; }
          if (s.y > 1 - STRIKER_R) { s.y = 1 - STRIKER_R; maxWallImpact = Math.max(maxWallImpact, s.vy); s.vy = -s.vy * 0.78; }
        }
      }

      for (const p of game.pieces) {
        if (p.pocketed) continue;
        p.x += p.vx * sdt;
        p.y += p.vy * sdt;
        const sp = Math.hypot(p.vx, p.vy);
        if (sp > 0.015) {
          const ns = Math.max(0, sp * Math.max(0, 1 - 1.45 * sdt) - 0.62 * sdt);
          const sc = ns / sp;
          p.vx *= sc; p.vy *= sc;
        } else { p.vx = 0; p.vy = 0; }

        if (POCKETS.some(([px, py]) => Math.hypot(p.x - px, p.y - py) <= POCKET_R * 0.88)) {
          p.pocketed = true; p.vx = 0; p.vy = 0;
          game.pocketedThisShot.push(p.type);
          sounds.pocket();
          continue;
        }
        if (p.x < COIN_R) { p.x = COIN_R; maxWallImpact = Math.max(maxWallImpact, -p.vx); p.vx = -p.vx * 0.78; }
        if (p.x > 1 - COIN_R) { p.x = 1 - COIN_R; maxWallImpact = Math.max(maxWallImpact, p.vx); p.vx = -p.vx * 0.78; }
        if (p.y < COIN_R) { p.y = COIN_R; maxWallImpact = Math.max(maxWallImpact, -p.vy); p.vy = -p.vy * 0.78; }
        if (p.y > 1 - COIN_R) { p.y = 1 - COIN_R; maxWallImpact = Math.max(maxWallImpact, p.vy); p.vy = -p.vy * 0.78; }
      }

      if (!s.pocketed) {
        for (const p of game.pieces) {
          if (p.pocketed) continue;
          const imp = collide(s, STRIKER_R, 2.4, p, COIN_R, 1.0);
          maxCoinImpact = Math.max(maxCoinImpact, imp);
        }
      }
      for (let i = 0; i < game.pieces.length; i++) {
        const a = game.pieces[i];
        if (a.pocketed) continue;
        for (let j = i + 1; j < game.pieces.length; j++) {
          const b = game.pieces[j];
          if (b.pocketed) continue;
          const imp = collide(a, COIN_R, 1.0, b, COIN_R, 1.0);
          maxCoinImpact = Math.max(maxCoinImpact, imp);
        }
      }
    }

    if (maxCoinImpact > 0.2) sounds.clack(Math.min(1, maxCoinImpact / 1.8));
    else if (maxWallImpact > 0.25) sounds.wall();

    const moving = (!s.pocketed && Math.hypot(s.vx, s.vy) > 0.015) ||
      game.pieces.some((p) => !p.pocketed && Math.hypot(p.vx, p.vy) > 0.015);
    return moving;
  }

  function collide(a, ra, ma, b, rb, mb) {
    const dx = b.x - a.x;
    const dy = b.y - a.y;
    const minD = ra + rb;
    const distSq = dx * dx + dy * dy;
    if (distSq >= minD * minD) return 0;
    const dist = Math.max(0.0001, Math.sqrt(distSq));
    const nx = dx / dist, ny = dy / dist;
    const invA = 1 / ma, invB = 1 / mb, invSum = invA + invB;
    const corr = (minD - dist) / invSum;
    a.x -= nx * corr * invA; a.y -= ny * corr * invA;
    b.x += nx * corr * invB; b.y += ny * corr * invB;
    const vn = (b.vx - a.vx) * nx + (b.vy - a.vy) * ny;
    if (vn > 0) return 0;
    const j = -(1 + 0.87) * vn / invSum;
    a.vx -= j * nx * invA; a.vy -= j * ny * invA;
    b.vx += j * nx * invB; b.vy += j * ny * invB;
    return -vn;
  }

  function launchShot(vx, vy) {
    game.shotInProgress = true;
    game.aiThinking = false;
    game.pocketedThisShot = [];
    game.strikerPocketed = false;
    game.preQueen = game.queenStatus;
    game.shooterSeat = game.seat;
    game.striker.vx = vx;
    game.striker.vy = vy;
    game.striker.aiming = false;
    sounds.hit(Math.min(1, Math.hypot(vx, vy) / MAX_SPEED));

    const loop = () => {
      const moving = stepPhysics(1 / 60);
      drawBoard();
      if (moving) {
        rafId = requestAnimationFrame(loop);
      } else {
        finishShot();
      }
    };
    rafId = requestAnimationFrame(loop);
  }

  function finishShot() {
    game.shotInProgress = false;
    const shooterSeat = game.shooterSeat;
    const shooterSide = sideFor(shooterSeat, game.is4P);
    const shooterName = game.seatNames[shooterSeat] || shooterSeat;
    const ownCount = game.pocketedThisShot.filter((t) => t === shooterSide).length;
    const gotQueen = game.pocketedThisShot.includes('QUEEN');
    const pendingMe = (shooterSide === 'WHITE' && game.preQueen === 'PENDING_WHITE') ||
                      (shooterSide === 'BLACK' && game.preQueen === 'PENDING_BLACK');

    let nextS = shooterSeat;
    let msg = '';

    if (game.strikerPocketed) {
      const ret = game.pieces.find((p) => p.type === shooterSide && p.pocketed);
      if (ret) {
        const sp = centerReturnSpot(game.pieces);
        ret.x = sp.x; ret.y = sp.y; ret.vx = 0; ret.vy = 0; ret.pocketed = false;
      }
      if (gotQueen || pendingMe) {
        const q = game.pieces.find((p) => p.type === 'QUEEN');
        if (q) {
          const sp = centerReturnSpot(game.pieces);
          q.x = sp.x; q.y = sp.y; q.vx = 0; q.vy = 0; q.pocketed = false;
        }
        game.queenStatus = 'ON_BOARD';
      }
      nextS = nextSeat(shooterSeat, game.is4P);
      msg = `${shooterName} fouled! Turn passes.`;
    } else if (pendingMe) {
      if (ownCount > 0) {
        game.queenStatus = shooterSide === 'WHITE' ? 'COVERED_WHITE' : 'COVERED_BLACK';
        msg = `${shooterName} COVERED THE QUEEN (+3)!`;
      } else {
        const q = game.pieces.find((p) => p.type === 'QUEEN');
        if (q) {
          const sp = centerReturnSpot(game.pieces);
          q.x = sp.x; q.y = sp.y; q.vx = 0; q.vy = 0; q.pocketed = false;
        }
        game.queenStatus = 'ON_BOARD';
        nextS = nextSeat(shooterSeat, game.is4P);
        msg = `Queen cover missed — Queen returned!`;
      }
    } else if (gotQueen) {
      if (ownCount > 0) {
        game.queenStatus = shooterSide === 'WHITE' ? 'COVERED_WHITE' : 'COVERED_BLACK';
        msg = `${shooterName} pocketed & covered Queen!`;
      } else {
        game.queenStatus = shooterSide === 'WHITE' ? 'PENDING_WHITE' : 'PENDING_BLACK';
        msg = `${shooterName} pocketed Queen! Sink ${shooterSide} next to cover.`;
      }
    } else if (ownCount > 0) {
      msg = `${shooterName} sank ${ownCount} coin${ownCount > 1 ? 's' : ''}! Bonus shot.`;
    } else {
      nextS = nextSeat(shooterSeat, game.is4P);
      msg = `${game.seatNames[nextS] || nextS}'s Turn (${sideFor(nextS, game.is4P)})`;
    }

    const whiteLeft = game.pieces.filter((p) => p.type === 'WHITE' && !p.pocketed).length;
    const blackLeft = game.pieces.filter((p) => p.type === 'BLACK' && !p.pocketed).length;
    const queenPending = game.queenStatus === 'PENDING_WHITE' || game.queenStatus === 'PENDING_BLACK';

    if (!queenPending && (whiteLeft === 0 || blackLeft === 0)) {
      game.winner = whiteLeft === 0 ? 'WHITE' : 'BLACK';
      sounds.win();
      const wonByUser = game.winner === 'WHITE';
      const reward = wonByUser ? (game.mode === 'VS_AI' || game.mode === '4P_AI' ? ({ EASY: 50, MEDIUM: 100, HARD: 200 }[game.difficulty] + (game.is4P ? 50 : 0)) : 50) : 15;
      profile.played += 1;
      if (wonByUser) {
        profile.wins += 1;
        profile.elo += 24;
      } else {
        profile.elo = Math.max(900, profile.elo - 12);
      }
      profile.coins += reward;
      saveProfile();
      refreshProfileUI();
      const wLabel = game.is4P ? (game.winner === 'WHITE' ? 'Team White (S & N)' : 'Team Black (E & W)') : (game.winner === 'WHITE' ? game.seatNames.BOTTOM : game.seatNames.TOP);
      game.banner = `${wLabel} Wins!`;
      updateMatchUI();
      drawBoard();
      showModal(`${wLabel} Wins!`, `<p>${wLabel} cleared the board and earned <b>+${reward} Royal Coins</b>.</p>`, [
        { label: 'Back to Lobby', cls: 'outline-gold-btn', fn: () => { closeModal(); showScreen('home'); } },
        { label: 'Play Again', cls: 'gold-btn', fn: () => { closeModal(); startMatch(game.mode); } }
      ]);
      return;
    }

    game.seat = nextS;
    const pos = findFreePos(nextS, 0.5, game.pieces);
    const xy = strikerCoords(nextS, pos);
    game.striker = { x: xy.x, y: xy.y, sliderPos: pos, vx: 0, vy: 0, pocketed: false, aiming: false, aimX: 0, aimY: 0 };
    game.banner = msg;
    updateMatchUI();
    drawBoard();

    if (!isHumanTurn()) {
      scheduleAiTurn();
    }
  }

  function scheduleAiTurn() {
    game.aiThinking = true;
    const aiSeat = game.seat;
    const aiSide = sideFor(aiSeat, game.is4P);
    game.banner = `${game.seatNames[aiSeat] || aiSeat} is aiming (${aiSide})...`;
    updateMatchUI();

    setTimeout(() => {
      if (!game || game.winner) return;
      const own = game.pieces.filter((p) => !p.pocketed && p.type === aiSide);
      const queen = game.pieces.find((p) => !p.pocketed && p.type === 'QUEEN');
      const target = own.length ? own[Math.floor(Math.random() * Math.min(3, own.length))] : queen;
      const pos = findFreePos(aiSeat, 0.35 + Math.random() * 0.3, game.pieces);
      const xy = strikerCoords(aiSeat, pos);
      game.striker.sliderPos = pos;
      game.striker.x = xy.x;
      game.striker.y = xy.y;

      let bestAngle = Math.atan2(0.5 - xy.y, 0.5 - xy.x);
      if (target) {
        let bestPocket = POCKETS[0];
        let bestDist = Infinity;
        for (const pk of POCKETS) {
          const d = Math.hypot(pk[0] - target.x, pk[1] - target.y);
          if (d < bestDist) { bestDist = d; bestPocket = pk; }
        }
        const dx = bestPocket[0] - target.x, dy = bestPocket[1] - target.y;
        const len = Math.max(0.01, Math.hypot(dx, dy));
        const gx = target.x - (dx / len) * (COIN_R + STRIKER_R);
        const gy = target.y - (dy / len) * (COIN_R + STRIKER_R);
        bestAngle = Math.atan2(gy - xy.y, gx - xy.x);
      }

      const jitter = ({ EASY: 0.17, MEDIUM: 0.05, HARD: 0.012 }[game.difficulty]) * (Math.random() * 2 - 1);
      const angle = bestAngle + jitter;
      const speed = 1.65 + Math.random() * 0.55;
      launchShot(Math.cos(angle) * speed, Math.sin(angle) * speed);
    }, 650);
  }

  // --- Canvas Rendering & Touch Controls ---
  const canvas = document.getElementById('carrom-canvas');
  const ctx = canvas.getContext('2d');
  const slider = document.getElementById('striker-slider');

  function drawBoard() {
    if (!game) return;
    const w = canvas.width, h = canvas.height;
    ctx.clearRect(0, 0, w, h);

    // Outer frame
    ctx.fillStyle = '#2B170A';
    ctx.fillRect(0, 0, w, h);
    ctx.strokeStyle = '#D4AF37';
    ctx.lineWidth = 4;
    ctx.strokeRect(10, 10, w - 20, h - 20);

    // Playing surface
    const pad = 26;
    const grad = ctx.createRadialGradient(w * 0.5, h * 0.5, 40, w * 0.5, h * 0.5, w * 0.65);
    grad.addColorStop(0, '#F5DFAF');
    grad.addColorStop(1, '#DFBA78');
    ctx.fillStyle = grad;
    ctx.fillRect(pad, pad, w - pad * 2, h - pad * 2);

    // Center star & circle
    ctx.strokeStyle = 'rgba(130, 38, 38, 0.72)';
    ctx.lineWidth = 2.5;
    ctx.beginPath();
    ctx.arc(w * 0.5, h * 0.5, w * 0.135, 0, Math.PI * 2);
    ctx.stroke();
    ctx.beginPath();
    ctx.arc(w * 0.5, h * 0.5, COIN_R * w * 1.12, 0, Math.PI * 2);
    ctx.stroke();

    // 4 Baselines
    const active = !game.shotInProgress && !game.winner ? game.seat : null;
    drawBaseline(BASE_MIN * w, 0.835 * h, BASE_MAX * w, 0.835 * h, active === 'BOTTOM');
    drawBaseline(BASE_MIN * w, 0.165 * h, BASE_MAX * w, 0.165 * h, active === 'TOP');
    drawBaseline(0.165 * w, BASE_MIN * h, 0.165 * w, BASE_MAX * h, active === 'LEFT');
    drawBaseline(0.835 * w, BASE_MIN * h, 0.835 * w, BASE_MAX * h, active === 'RIGHT');

    // Pockets
    for (const [px, py] of POCKETS) {
      ctx.fillStyle = '#090B10';
      ctx.beginPath();
      ctx.arc(px * w, py * h, POCKET_R * w, 0, Math.PI * 2);
      ctx.fill();
      ctx.strokeStyle = '#C6972F';
      ctx.lineWidth = 2.5;
      ctx.stroke();
    }

    // Pieces
    for (const p of game.pieces) {
      if (p.pocketed) continue;
      drawDisc(p.x * w, p.y * h, COIN_R * w, p.type);
    }

    // Striker + Aiming Guide
    const s = game.striker;
    if (!s.pocketed) {
      if (s.aiming && isHumanTurn()) {
        const pull = Math.hypot(s.aimX, s.aimY);
        if (pull > 0.015) {
          const sx = s.x * w, sy = s.y * h;
          const dirX = -s.aimX / pull, dirY = -s.aimY / pull;
          ctx.save();
          ctx.setLineDash([8, 6]);
          ctx.strokeStyle = 'rgba(245, 224, 150, 0.9)';
          ctx.lineWidth = 3;
          ctx.beginPath();
          ctx.moveTo(sx, sy);
          ctx.lineTo(sx + dirX * Math.min(260, pull * 1300), sy + dirY * Math.min(260, pull * 1300));
          ctx.stroke();
          ctx.restore();

          // Power pull ring
          ctx.strokeStyle = '#D4AF37';
          ctx.lineWidth = 2.5;
          ctx.beginPath();
          ctx.arc(sx, sy, (STRIKER_R + pull * 0.45) * w, 0, Math.PI * 2);
          ctx.stroke();
        }
      }
      drawDisc(s.x * w, s.y * h, STRIKER_R * w, 'STRIKER');
    }
  }

  function drawBaseline(x1, y1, x2, y2, highlight) {
    ctx.strokeStyle = highlight ? '#D4AF37' : 'rgba(65, 38, 18, 0.48)';
    ctx.lineWidth = highlight ? 4 : 2;
    ctx.beginPath();
    ctx.moveTo(x1, y1);
    ctx.lineTo(x2, y2);
    ctx.stroke();
    [ [x1, y1], [x2, y2] ].forEach(([cx, cy]) => {
      ctx.fillStyle = highlight ? '#D4AF37' : '#A93226';
      ctx.beginPath();
      ctx.arc(cx, cy, 8, 0, Math.PI * 2);
      ctx.fill();
    });
  }

  function drawDisc(x, y, r, type) {
    ctx.save();
    ctx.beginPath();
    ctx.arc(x, y, r, 0, Math.PI * 2);
    if (type === 'WHITE') {
      ctx.fillStyle = '#F7EFE0';
      ctx.fill();
      ctx.strokeStyle = '#C8B084';
      ctx.lineWidth = 2;
      ctx.stroke();
    } else if (type === 'BLACK') {
      ctx.fillStyle = '#1D222E';
      ctx.fill();
      ctx.strokeStyle = '#6A7184';
      ctx.lineWidth = 2;
      ctx.stroke();
    } else if (type === 'QUEEN') {
      ctx.fillStyle = '#D93848';
      ctx.fill();
      ctx.strokeStyle = '#F5E096';
      ctx.lineWidth = 2.2;
      ctx.stroke();
    } else {
      ctx.fillStyle = '#D4AF37';
      ctx.fill();
      ctx.strokeStyle = '#0C0F16';
      ctx.lineWidth = 3;
      ctx.stroke();
      ctx.beginPath();
      ctx.arc(x, y, r * 0.55, 0, Math.PI * 2);
      ctx.strokeStyle = '#FFF3C4';
      ctx.lineWidth = 2;
      ctx.stroke();
    }
    ctx.restore();
  }

  let dragMode = null;
  function canvasNormPos(ev) {
    const rect = canvas.getBoundingClientRect();
    return {
      x: (ev.clientX - rect.left) / rect.width,
      y: (ev.clientY - rect.top) / rect.height
    };
  }

  canvas.addEventListener('pointerdown', (ev) => {
    if (!isHumanTurn()) return;
    canvas.setPointerCapture(ev.pointerId);
    const pt = canvasNormPos(ev);
    const s = game.striker;
    if (Math.hypot(pt.x - s.x, pt.y - s.y) <= STRIKER_R * 2.8) {
      dragMode = 'AIM';
      s.aiming = true;
    } else {
      dragMode = 'SLIDE';
      const desired = (game.seat === 'BOTTOM' || game.seat === 'TOP') ? pt.x : pt.y;
      moveStrikerSlider(desired);
    }
  });

  canvas.addEventListener('pointermove', (ev) => {
    if (!dragMode || !isHumanTurn()) return;
    const pt = canvasNormPos(ev);
    const s = game.striker;
    if (dragMode === 'AIM') {
      const dx = pt.x - s.x, dy = pt.y - s.y;
      const dist = Math.hypot(dx, dy);
      const scale = dist > 0.24 ? 0.24 / dist : 1;
      s.aimX = dx * scale;
      s.aimY = dy * scale;
      drawBoard();
    } else if (dragMode === 'SLIDE') {
      const desired = (game.seat === 'BOTTOM' || game.seat === 'TOP') ? pt.x : pt.y;
      moveStrikerSlider(desired);
    }
  });

  canvas.addEventListener('pointerup', () => {
    if (!dragMode) return;
    const mode = dragMode;
    dragMode = null;
    if (mode === 'AIM' && isHumanTurn()) {
      const s = game.striker;
      const mag = Math.hypot(s.aimX, s.aimY);
      if (mag >= 0.025 && !isOverlapping(s.x, s.y, game.pieces)) {
        const power = Math.min(1, Math.max(0.15, mag / 0.24));
        const sp = power * MAX_SPEED;
        launchShot((-s.aimX / mag) * sp, (-s.aimY / mag) * sp);
      } else {
        s.aiming = false; s.aimX = 0; s.aimY = 0;
        drawBoard();
      }
    }
  });

  function moveStrikerSlider(pos) {
    if (!isHumanTurn()) return;
    const clamped = Math.max(BASE_MIN, Math.min(BASE_MAX, pos));
    const xy = strikerCoords(game.seat, clamped);
    game.striker.sliderPos = clamped;
    game.striker.x = xy.x;
    game.striker.y = xy.y;
    slider.value = Math.round(clamped * 1000);
    drawBoard();
  }

  slider.addEventListener('input', () => {
    moveStrikerSlider(Number(slider.value) / 1000);
  });

  // --- UI Navigation & Binding ---
  const screens = {
    home: document.getElementById('screen-home'),
    match: document.getElementById('screen-match'),
    profile: document.getElementById('screen-profile')
  };

  function showScreen(name) {
    Object.entries(screens).forEach(([k, el]) => el.classList.toggle('active', k === name));
    document.getElementById('bottom-nav').classList.toggle('hidden', name === 'match');
    document.querySelectorAll('.nav-btn').forEach((b) => b.classList.toggle('active', b.dataset.nav === name));
  }

  function updateMatchUI() {
    if (!game) return;
    const whiteScore = game.pieces.filter((p) => p.type === 'WHITE' && p.pocketed).length + (game.queenStatus === 'COVERED_WHITE' ? 3 : 0);
    const blackScore = game.pieces.filter((p) => p.type === 'BLACK' && p.pocketed).length + (game.queenStatus === 'COVERED_BLACK' ? 3 : 0);
    document.getElementById('p1-name').textContent = game.is4P ? 'Team White' : game.seatNames.BOTTOM;
    document.getElementById('p2-name').textContent = game.is4P ? 'Team Black' : game.seatNames.TOP;
    document.getElementById('p1-pts').textContent = `${whiteScore} pts`;
    document.getElementById('p2-pts').textContent = `${blackScore} pts`;
    const activeSide = sideFor(game.seat, game.is4P);
    document.getElementById('score-p1-box').classList.toggle('active', activeSide === 'WHITE');
    document.getElementById('score-p2-box').classList.toggle('active', activeSide === 'BLACK');

    const qLabels = {
      ON_BOARD: 'Queen: Board',
      PENDING_WHITE: 'Cover Queen (White)',
      PENDING_BLACK: 'Cover Queen (Black)',
      COVERED_WHITE: 'Queen: White (+3)',
      COVERED_BLACK: 'Queen: Black (+3)'
    };
    document.getElementById('queen-status-badge').textContent = qLabels[game.queenStatus];
    document.getElementById('turn-banner').textContent = game.banner;

    const strip = document.getElementById('four-player-strip');
    strip.classList.toggle('hidden', !game.is4P);
    if (game.is4P) {
      strip.querySelectorAll('.seat-pill').forEach((el) => {
        const s = el.dataset.seat;
        const short = { BOTTOM: 'S', RIGHT: 'E', TOP: 'N', LEFT: 'W' }[s];
        el.textContent = `${short}: ${game.seatNames[s]}`;
        el.classList.toggle('active', game.seat === s);
      });
    }

    const modeTitles = {
      VS_AI: `Vs ${game.difficulty} AI`,
      '2P_PASS': '2 Player Carrom',
      '4P_AI': `4P vs ${game.difficulty} Bots`,
      '4P_PASS': '4P Same Device'
    };
    document.getElementById('match-mode-label').textContent = modeTitles[game.mode];
    slider.disabled = !isHumanTurn();
    slider.value = Math.round(game.striker.sliderPos * 1000);
    document.getElementById('slider-label').textContent =
      (game.seat === 'BOTTOM' || game.seat === 'TOP') ? 'Slide Striker Horizontally' : 'Slide Striker Vertically';
  }

  function refreshProfileUI() {
    document.getElementById('header-coins').textContent = `${profile.coins.toLocaleString()} Coins`;
    document.getElementById('home-username').textContent = profile.username;
    document.getElementById('home-avatar').textContent = profile.avatar;
    document.getElementById('home-stats').textContent = `${rankTitle(profile.elo)} • ELO ${profile.elo} • ${profile.wins} Wins`;
    document.getElementById('sound-toggle-btn').textContent = profile.muted ? '🔇' : '🔊';
    document.getElementById('profile-name-input').value = profile.username;
    document.getElementById('stat-coins').textContent = profile.coins;
    document.getElementById('stat-elo').textContent = profile.elo;
    document.getElementById('stat-wins').textContent = profile.wins;
    document.getElementById('stat-played').textContent = profile.played;

    const today = new Date().toISOString().slice(0, 10);
    const canClaim = profile.lastClaimDate !== today;
    const claimBtn = document.getElementById('claim-daily-btn');
    claimBtn.disabled = !canClaim;
    claimBtn.textContent = canClaim ? 'Claim +150' : 'Claimed';
    document.getElementById('daily-title').textContent = canClaim ? 'Daily Royal Bonus Ready!' : 'Daily Bonus Claimed!';
  }

  function showModal(title, html, actions) {
    document.getElementById('modal-title').textContent = title;
    document.getElementById('modal-body').innerHTML = html;
    const box = document.getElementById('modal-actions');
    box.innerHTML = '';
    actions.forEach((a) => {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = a.cls;
      btn.textContent = a.label;
      btn.addEventListener('click', a.fn);
      box.appendChild(btn);
    });
    document.getElementById('modal-overlay').classList.remove('hidden');
  }

  function closeModal() {
    document.getElementById('modal-overlay').classList.add('hidden');
  }

  // Wire buttons
  document.querySelectorAll('.diff-chip').forEach((chip) => {
    chip.addEventListener('click', () => {
      selectedDiff = chip.dataset.diff;
      document.querySelectorAll('.diff-chip').forEach((c) => c.classList.toggle('active', c === chip));
      const label = selectedDiff[0] + selectedDiff.slice(1).toLowerCase();
      document.getElementById('play-vs-ai-btn').textContent = `Play vs ${label} AI`;
    });
  });

  document.getElementById('play-vs-ai-btn').addEventListener('click', () => startMatch('VS_AI'));
  document.getElementById('play-2p-btn').addEventListener('click', () => startMatch('2P_PASS'));
  document.getElementById('play-4p-ai-btn').addEventListener('click', () => startMatch('4P_AI'));
  document.getElementById('play-4p-pass-btn').addEventListener('click', () => startMatch('4P_PASS'));
  document.getElementById('exit-match-btn').addEventListener('click', () => {
    if (rafId) cancelAnimationFrame(rafId);
    showScreen('home');
  });
  document.getElementById('restart-match-btn').addEventListener('click', () => startMatch(game.mode));

  document.getElementById('sound-toggle-btn').addEventListener('click', () => {
    profile.muted = !profile.muted;
    saveProfile();
    refreshProfileUI();
  });

  document.getElementById('claim-daily-btn').addEventListener('click', () => {
    const today = new Date().toISOString().slice(0, 10);
    if (profile.lastClaimDate === today) return;
    profile.lastClaimDate = today;
    profile.coins += 150;
    saveProfile();
    refreshProfileUI();
    sounds.pocket();
  });

  document.getElementById('rules-btn').addEventListener('click', () => {
    showModal('Royal Carrom & Queen Rules', `
      <p><b>1. Teams:</b> In 2P, Player 1 shoots White and Player 2/AI shoots Black. In 4P Team Doubles, South &amp; North team up on White against East &amp; West on Black.</p>
      <p><b>2. Queen (+3 pts):</b> Pocket the Crimson Queen, then sink one of your coins on the same or immediate next shot to cover it.</p>
      <p><b>3. Striker Foul:</b> Pocketing the striker returns one of your coins (and an uncovered Queen) to the center.</p>
      <p><b>4. Free-to-Play:</b> 100% skill-based virtual coins only.</p>
    `, [{ label: 'Got It', cls: 'gold-btn', fn: closeModal }]);
  });

  document.querySelectorAll('.nav-btn').forEach((btn) => {
    btn.addEventListener('click', () => showScreen(btn.dataset.nav));
  });

  document.querySelectorAll('.av-opt').forEach((btn) => {
    btn.addEventListener('click', () => {
      profile.avatar = btn.dataset.av;
      document.querySelectorAll('.av-opt').forEach((b) => b.classList.toggle('active', b === btn));
    });
  });

  document.getElementById('save-profile-btn').addEventListener('click', () => {
    const name = document.getElementById('profile-name-input').value.trim();
    if (name) profile.username = name;
    saveProfile();
    refreshProfileUI();
    showScreen('home');
  });

  refreshProfileUI();
})();
