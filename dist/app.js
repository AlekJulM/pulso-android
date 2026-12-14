import {
  STORAGE_KEY,
  THEME_KEY,
  THEMES,
  MONTHS,
  WEEK_COLORS,
  HABIT_GROUPS,
  ROUTINE_TYPES,
  CATEGORIES,
  uid,
  todayISO,
  monthKey,
  dateKey,
  daysInMonth,
  weekday,
  pct,
  formatNumber as num,
  formatPercent as percent,
  formatMinutes as minutes,
  formatShortDuration,
  computeDurationLabel,
  weeklyStudyGoalMinutes,
  createInitialData,
  getMonth,
  isScheduled,
  isChecked,
  toggleCheck,
  monthStats,
  streak,
  totalXP,
  validateData,
} from './model.js';
import { enableDragScroll } from './drag-scroll.js';

const refreshCalendarDrag = enableDragScroll(document);

const $ = (selector, root = document) => root.querySelector(selector);
const escape = value =>
  String(value ?? '').replace(/[&<>"']/g, c => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;',
  }[c]));
const plural = (count, singular, pluralForm) => (count === 1 ? singular : pluralForm);

const WEEKDAY_SHORT = ['D', 'L', 'M', 'X', 'J', 'V', 'S'];
const WEEKDAY_NAMES = ['domingo', 'lunes', 'martes', 'miércoles', 'jueves', 'viernes', 'sábado'];

const THEME_META = {
  dark: { label: 'Oscuro', short: 'Oscuro', icon: 'moon', color: '#090a09', desc: 'Profundo y sereno' },
  light: { label: 'Blanco neutro', short: 'Claro', icon: 'sun', color: '#f5f6f4', desc: 'Limpio y luminoso' },
  rose: { label: 'Rosado', short: 'Rosado', icon: 'petal', color: '#fcf5f7', desc: 'Suave y editorial' },
};

const paths = {
  pulse: '<path d="M2 12h5l3-8 4 16 3-8h5"/>',
  grid: '<rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/>',
  target: '<circle cx="12" cy="12" r="9"/><circle cx="12" cy="12" r="5"/><circle cx="12" cy="12" r="1"/>',
  calendar: '<rect x="3" y="5" width="18" height="16" rx="3"/><path d="M16 3v4M8 3v4M3 11h18"/>',
  book: '<path d="M12 5c-3-2-6-2-10-1v15c4-1 7-1 10 1 3-2 6-2 10-1V4c-4-1-7-1-10 1Zm0 0v15"/>',
  arrow: '<path d="m9 5 7 7-7 7"/>',
  plus: '<path d="M12 5v14M5 12h14"/>',
  check: '<path d="m5 12 4 4L19 6"/>',
  close: '<path d="m6 6 12 12M6 18 18 6"/>',
  chart: '<path d="M4 3v17h17M8 15v-4m5 4V7m5 8V4"/>',
  clock: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>',
  flame: '<path d="M12 3c1 5 6 5 6 11a6 6 0 0 1-12 0c0-3 2-4 3-6 0 3 1 4 2 4 2-2 2-5 1-9Z"/>',
  download: '<path d="M12 3v12m-5-5 5 5 5-5M4 15v5h16v-5"/>',
  upload: '<path d="M12 16V4m-5 5 5-5 5 5M4 15v5h16v-5"/>',
  edit: '<path d="m15 4 5 5M3 21l5-1L21 7a2 2 0 0 0-5-5L3 15v6Z"/>',
  trash: '<path d="M3 6h18M9 6V3h6v3M5 6l1 15h12l1-15M10 10v7m4-7v7"/>',
  steps: '<path d="M8 3c3-1 4 4 3 6s-4 1-5-1-1-4 2-5Zm9 9c3 1 2 6 0 7s-4-1-4-3 1-5 4-4ZM7 12l-1 4m7 5 1-2"/>',
  bolt: '<path d="m13 2-9 12h7l-1 8 10-12h-7l1-8Z"/>',
  info: '<circle cx="12" cy="12" r="9"/><path d="M12 11v6m0-10v.1"/>',
  leaf: '<path d="M20 3C8 2 2 7 5 15s15 7 15-12ZM5 20 16 9"/>',
  spark: '<path d="m12 2 2.6 7.4L22 12l-7.4 2.6L12 22l-2.6-7.4L2 12l7.4-2.6L12 2Z"/>',
  menu: '<path d="M4 6h16M4 12h16M4 18h16"/>',
  shield: '<path d="m12 3 8 3v6c0 5-8 9-8 9s-8-4-8-9V6l8-3Z"/><path d="m8 12 3 3 5-6"/>',
  sliders: '<path d="M4 7h9m5 0h2M13 7a2 2 0 1 0 4 0 2 2 0 1 0-4 0ZM4 17h3m5 0h8M7 17a2 2 0 1 0 4 0 2 2 0 1 0-4 0Z"/>',
  moon: '<path d="M20 14.5A8 8 0 0 1 9.5 4a8 8 0 1 0 10.5 10.5Z"/>',
  sun: '<circle cx="12" cy="12" r="4"/><path d="M12 2v2m0 16v2M4.9 4.9l1.4 1.4m11.4 11.4 1.4 1.4M2 12h2m16 0h2M4.9 19.1l1.4-1.4m11.4-11.4 1.4-1.4"/>',
  petal: '<path d="M12 21s-7-4.4-7-10.2A4.3 4.3 0 0 1 12 7.5a4.3 4.3 0 0 1 7 3.3C19 16.6 12 21 12 21Z"/>',
  smartphone: '<rect x="7" y="2" width="10" height="20" rx="2.5"/><path d="M11 18h2"/>',
};

const icon = (name, cls = '') =>
  `<svg class="icon ${cls}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.75" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${paths[name] || paths.grid}</svg>`;

let storageError = false;
let data;
try {
  const stored = localStorage.getItem(STORAGE_KEY);
  data = stored ? validateData(JSON.parse(stored)) : createInitialData();
} catch {
  data = createInitialData();
  storageError = true;
}

const initialToday = todayISO();
const ui = {
  view: 'dashboard',
  year: data.preferences.year,
  month: data.preferences.month,
  day: Number(initialToday.slice(8)),
  week: 0,
  semester: Math.floor(data.preferences.month / 6),
  studyDay: Math.max(0, Math.min(4, new Date(`${initialToday}T12:00:00`).getDay() - 1)),
  mobileMenu: false,
  group: 'Todos',
};
ui.day = Math.min(ui.day, daysInMonth(ui.year, ui.month));

let toastTimeout;
let notesSaveTimeout;
let modalReturnFocus;
let pendingSyncRender = false;
let deferredInstallPrompt = null;

const record = () => getMonth(data, ui.year, ui.month);
const currentDate = () => dateKey(ui.year, ui.month, ui.day);
const stepGoal = () => data.profile.stepGoal;
const activeTheme = () => (THEMES.includes(data.preferences.theme) ? data.preferences.theme : 'dark');
const isMobileViewport = () => window.matchMedia('(max-width: 760px)').matches;

function applyThemeToDOM(theme) {
  const safeTheme = THEMES.includes(theme) ? theme : 'dark';
  document.documentElement.dataset.theme = safeTheme;
  const meta = document.querySelector('meta[name="theme-color"]');
  if (meta) meta.setAttribute('content', THEME_META[safeTheme].color);
  try {
    localStorage.setItem(THEME_KEY, safeTheme);
  } catch {
    // Ignore storage errors for theme mirror
  }
}

function setTheme(theme) {
  if (!THEMES.includes(theme) || data.preferences.theme === theme) return;
  data.preferences.theme = theme;
  applyThemeToDOM(theme);
  save();
  rerenderPreservingScroll(`[data-action="theme"][data-theme="${theme}"]`);
}

function save() {
  clearTimeout(notesSaveTimeout);
  notesSaveTimeout = undefined;
  data.preferences = { year: ui.year, month: ui.month, theme: activeTheme() };
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(data));
    localStorage.setItem(THEME_KEY, activeTheme());
    storageError = false;
    document.querySelectorAll('[data-save-status]').forEach(el => {
      el.innerHTML = '<span class="status-dot"></span> Guardado en este dispositivo';
    });
  } catch {
    storageError = true;
    document.querySelectorAll('[data-save-status]').forEach(el => {
      el.textContent = 'Sin guardar · exporta una copia';
    });
    toast('No hay espacio para guardar. Exporta una copia de tus datos.', true);
  }
}

function scheduleNotesSave() {
  clearTimeout(notesSaveTimeout);
  notesSaveTimeout = setTimeout(() => {
    notesSaveTimeout = undefined;
    save();
  }, 300);
}

function flushPendingSave() {
  if (notesSaveTimeout) save();
}

function toast(message, error = false) {
  const element = $('#toast');
  element.innerHTML = `${icon(error ? 'info' : 'check')}<span>${escape(message)}</span>`;
  element.className = `visible${error ? ' error' : ''}`;
  clearTimeout(toastTimeout);
  toastTimeout = setTimeout(() => {
    element.className = '';
  }, 3400);
}

function progress(value, color = 'var(--accent)', cls = '') {
  const clamped = Math.max(0, Math.min(100, value));
  return `<div class="progress ${cls}" role="progressbar" aria-label="Progreso" aria-valuenow="${Math.round(clamped)}" aria-valuemin="0" aria-valuemax="100"><span style="width:${clamped}%;background:${color}"></span></div>`;
}

function donut(value, size = 148, color = 'var(--accent)', label = 'Cumplimiento') {
  const clamped = Math.max(0, Math.min(100, value));
  const radius = 58;
  const circumference = 2 * Math.PI * radius;
  return `<div class="donut" style="width:${size}px;height:${size}px" role="img" aria-label="${escape(label)}: ${percent(clamped)}"><svg viewBox="0 0 140 140"><circle class="donut-track" cx="70" cy="70" r="${radius}"/><circle cx="70" cy="70" r="${radius}" stroke="${color}" stroke-dasharray="${circumference}" stroke-dashoffset="${circumference * (1 - clamped / 100)}" class="donut-value"/></svg><div class="donut-label"><strong>${percent(clamped)}</strong><span>${escape(label)}</span></div></div>`;
}

const empty = (title, text, action = '') =>
  `<div class="empty-state">${icon('leaf')}<strong>${escape(title)}</strong><p>${escape(text)}</p>${action}</div>`;

function navItem(view, name, glyph) {
  return `<button type="button" class="nav-item ${ui.view === view ? 'active' : ''}" data-action="navigate" data-view="${view}" ${ui.view === view ? 'aria-current="page"' : ''}>${icon(glyph)}<span>${name}</span>${ui.view === view ? '<span class="nav-dot"></span>' : ''}</button>`;
}

function themeSwitcher(compact = false) {
  const current = activeTheme();
  return `<div class="theme-switcher ${compact ? 'compact' : ''}" role="group" aria-label="Elegir tema visual">${THEMES.map(t => {
    const meta = THEME_META[t];
    return `<button type="button" class="theme-option ${current === t ? 'active' : ''}" data-action="theme" data-theme="${t}" aria-pressed="${current === t ? 'true' : 'false'}" title="Tema ${meta.label}">${icon(meta.icon)}<span>${meta.short}</span></button>`;
  }).join('')}</div>`;
}

function syncDrawerState() {
  const main = $('.app-main');
  const openOnMobile = ui.mobileMenu && isMobileViewport();
  if (main) main.inert = openOnMobile;
  document.body.classList.toggle('drawer-open', openOnMobile);
}

function render() {
  const today = todayISO();
  const todayDay = Number(today.slice(8));
  const todayMonthIdx = Number(today.slice(5, 7)) - 1;
  const stats = monthStats(data, ui.year, ui.month);
  const xp = totalXP(data);
  const level = Math.floor(xp / 500) + 1;
  const profile = data.profile;

  const titles = {
    dashboard: 'Vista general',
    schedule: 'Mi horario',
    study: 'Mi aprendizaje',
    goals: 'Mis objetivos',
    instructions: 'Guía de uso',
  };
  const subtitles = {
    dashboard: 'Seguimiento de hábitos. Pequeñas acciones que se convierten en grandes cambios.',
    schedule: 'Tiempo para lo que importa. Un plan editable que también deja espacio para vivir.',
    study: 'Mide lo que practicas. Recuerda lo que aprendes.',
    goals: 'Dale dirección a tu esfuerzo. Una meta, un paso, un logro.',
    instructions: 'Todo lo que necesitas para personalizar y usar PULSO a tu manera.',
  };

  $('#app').innerHTML = `
    <a class="skip-link" href="#main-content">Saltar al contenido</a>
    <div class="mobile-scrim ${ui.mobileMenu ? 'shown' : ''}" data-action="close-menu"></div>
    <aside id="primary-sidebar" class="sidebar ${ui.mobileMenu ? 'open' : ''}" aria-label="Menú lateral">
      <div class="sidebar-top">
        <a class="brand" href="#" data-action="navigate" data-view="dashboard"><span class="brand-mark">${icon('pulse')}</span>PULSO<span class="brand-period">.</span></a>
        <button type="button" class="icon-button sidebar-close" data-action="close-menu" aria-label="Cerrar menú">${icon('close')}</button>
      </div>
      <button type="button" class="workspace-card" data-action="edit-profile" title="Personalizar espacio, perfil y tema">
        <span class="workspace-avatar" aria-hidden="true">${escape(profile.avatar)}</span>
        <div><strong>${escape(profile.workspaceName)}</strong><small>${escape(profile.tagline)}</small></div>
        ${icon('sliders', 'workspace-gear')}
      </button>
      <div class="nav-section-label">TU ESPACIO</div>
      <nav aria-label="Navegación principal">
        ${navItem('dashboard', 'Vista general', 'grid')}
        ${navItem('schedule', 'Mi horario', 'calendar')}
        ${navItem('study', 'Aprendizaje', 'book')}
        ${navItem('goals', 'Objetivos', 'target')}
      </nav>
      <div class="sidebar-line"></div>
      <div class="nav-section-label">HERRAMIENTAS</div>
      <nav aria-label="Herramientas">
        <button type="button" class="nav-item" data-action="edit-profile">${icon('sliders')}<span>Personalizar</span></button>
        ${navItem('instructions', 'Cómo usar PULSO', 'info')}
        <button type="button" class="nav-item" data-action="export">${icon('download')}<span>Exportar mis datos</span></button>
        <button type="button" class="nav-item" data-action="import">${icon('upload')}<span>Importar respaldo</span></button>
        ${deferredInstallPrompt ? `<button type="button" class="nav-item install-item" data-action="install-pwa">${icon('smartphone')}<span>Instalar app</span></button>` : ''}
      </nav>
      <div class="sidebar-theme-mobile">
        <div class="nav-section-label">APARIENCIA</div>
        ${themeSwitcher(true)}
      </div>
      <div class="sidebar-bottom">
        <div class="level-card">
          <div class="level-symbol">${icon('bolt')}</div>
          <div>
            <small>TU SIGUIENTE VERSIÓN</small>
            <strong>Nivel ${String(level).padStart(2, '0')} · ${level < 3 ? 'Explorador' : level < 6 ? 'Constante' : 'Imparable'}</strong>
          </div>
          ${progress((xp % 500) / 5)}
          <div class="level-meta">
            <span>${num(xp % 500)} / 500 XP</span>
            <span>+10 XP por hábito</span>
          </div>
        </div>
        <button type="button" class="sidebar-footer" data-action="edit-profile" title="Editar tu perfil">
          <span class="avatar" aria-hidden="true">${escape(profile.avatar)}</span>
          <div><strong>${escape(profile.userName)}</strong><small>Cuenta local</small></div>
          <span class="online-indicator" aria-hidden="true"></span>
        </button>
      </div>
    </aside>
    <div class="app-main">
      <header class="topbar">
        <div class="breadcrumb">
          <button type="button" class="icon-button mobile-menu" data-action="menu" aria-label="Abrir menú" aria-controls="primary-sidebar" aria-expanded="${ui.mobileMenu}">${icon('menu')}</button>
          <span>${escape(profile.workspaceName)}</span>${icon('arrow')}<strong>${titles[ui.view]}</strong>
        </div>
        <div class="topbar-right">
          <span class="local-save" data-save-status>${storageError ? 'Sin guardar · exporta una copia' : '<span class="status-dot"></span> Guardado en este dispositivo'}</span>
          <span class="topbar-separator" aria-hidden="true"></span>
          <div class="topbar-theme">${themeSwitcher(false)}</div>
          <span class="topbar-separator" aria-hidden="true"></span>
          <button type="button" class="icon-button help-button" data-action="navigate" data-view="instructions" aria-label="Cómo usar PULSO">${icon('info')}</button>
          <button type="button" class="avatar-button" data-action="edit-profile" aria-label="Personalizar perfil"><span class="avatar small">${escape(profile.avatar)}</span></button>
        </div>
      </header>
      <main id="main-content" tabindex="-1">
        <div class="page-heading">
          <div>
            <div class="eyebrow">TU DISCIPLINA, EN OTRO NIVEL</div>
            <h1>${ui.view === 'dashboard' ? `${MONTHS[ui.month]}, a tu ritmo<span class="accent-dot">.</span>` : `${titles[ui.view]}<span class="accent-dot">.</span>`}</h1>
            <p>${subtitles[ui.view]}</p>
          </div>
          <div class="heading-actions">
            <button type="button" class="button secondary" data-action="today">${icon('calendar')}Hoy, ${todayDay} ${MONTHS[todayMonthIdx].slice(0, 3).toLowerCase()}</button>
            <button type="button" class="button primary" data-action="add-session">${icon('plus')}Registrar sesión</button>
          </div>
        </div>
        <div class="month-navigation">
          <div class="year-switch">
            <button type="button" class="icon-button" data-action="year-prev" aria-label="Año anterior">${icon('arrow', 'flip')}</button>
            <strong>${ui.year}</strong>
            <button type="button" class="icon-button" data-action="year-next" aria-label="Año siguiente">${icon('arrow')}</button>
          </div>
          <nav class="month-tabs" aria-label="Mes del año">
            ${MONTHS.map(
              (m, i) =>
                `<button type="button" class="month-tab ${i === ui.month ? 'active' : ''}" data-action="month" data-month="${i}" ${i === ui.month ? 'aria-current="date"' : ''}>${m.slice(0, 3)}<span class="full-month">${m.slice(3)}</span>${monthKey(ui.year, i) === today.slice(0, 7) ? '<span class="current-month-dot" aria-hidden="true"></span>' : ''}</button>`,
            ).join('')}
          </nav>
        </div>
        ${ui.view === 'dashboard' ? dashboard(stats, today) : ui.view === 'schedule' ? scheduleView() : ui.view === 'study' ? studyView(stats) : ui.view === 'goals' ? goalsView() : instructionsView()}
        <footer class="page-footer">
          <span>${icon('pulse')}Hecho para avanzar a tu ritmo.</span>
          <span>PULSO <span class="footer-dot">·</span> Funciona offline y guarda en este navegador.</span>
        </footer>
      </main>
    </div>`;

  const tabs = $('.month-tabs');
  const activeTab = $('.month-tab.active');
  if (tabs && activeTab) {
    tabs.scrollLeft +=
      activeTab.getBoundingClientRect().left -
      tabs.getBoundingClientRect().left -
      (tabs.clientWidth - activeTab.clientWidth) / 2;
  }
  syncDrawerState();
  refreshCalendarDrag();
}

function dashboard(stats, today) {
  const rec = record();
  const goal = stepGoal();
  const stepCount = rec.steps[ui.day] || 0;
  const currentStreak = streak(data);
  const filteredCount = stats.habits.filter(h => ui.group === 'Todos' || h.group === ui.group).length;
  const badgeText = ui.group === 'Todos' ? `${data.habits.length}` : `${filteredCount}/${data.habits.length}`;

  const isCurrentMonth = monthKey(ui.year, ui.month) === today.slice(0, 7);
  const todayStats = isCurrentMonth ? stats.daily[Number(today.slice(8)) - 1] : null;
  const weeklyGoalText = formatShortDuration(weeklyStudyGoalMinutes(data.studyPlan));

  const stepsHabit = data.habits.find(h => h.type === 'steps');
  const stepsGivesXP = Boolean(stepsHabit && isScheduled(stepsHabit, ui.year, ui.month, ui.day));
  const stepsCaption =
    stepCount >= goal
      ? stepsGivesXP
        ? '¡Meta diaria conseguida! +10 XP'
        : '¡Meta diaria conseguida!'
      : 'Tu meta diaria de movimiento';

  const activeCategoryBars = Object.entries(CATEGORIES)
    .map(([k, c]) => ({
      ...c,
      mins: rec.sessions.filter(s => s.category === k).reduce((n, s) => n + s.minutes, 0),
    }))
    .filter(c => c.mins > 0);

  const learningBarHtml =
    stats.minutes > 0
      ? `<div class="tiny-category-bars">${activeCategoryBars.map(c => `<span style="background:${c.color};flex:${c.mins}" title="${escape(c.name)}: ${minutes(c.mins)}"></span>`).join('')}</div>`
      : '<div class="tiny-category-bars is-empty" aria-hidden="true"><span></span></div>';

  const complianceNote = todayStats
    ? `Hoy: ${todayStats.done}/${todayStats.total} completados`
    : stats.done
      ? 'Cada check es un paso adelante'
      : 'Tu primer check empieza algo grande';

  return `
    <section class="month-caption">
      <div>
        <span class="section-indicator"></span>
        <h2>${MONTHS[ui.month]}<span> / Resumen mensual</span></h2>
      </div>
      <div class="streak-pill">${icon('flame')}<strong>${currentStreak} ${plural(currentStreak, 'día', 'días')}</strong><span>de racha</span></div>
    </section>
    <section class="kpi-grid" aria-label="Resumen de progreso">
      <article class="kpi-card">
        <div class="kpi-top"><span>Cumplimiento mensual</span><span class="kpi-icon accent-soft">${icon('chart')}</span></div>
        <div class="kpi-value">${percent(stats.percent)}<span class="kpi-unit">del mes</span></div>
        ${progress(stats.percent, 'var(--accent)')}
        <div class="kpi-bottom"><span class="kpi-status"><span class="tiny-dot accent-bg"></span><span>${complianceNote}</span></span></div>
      </article>
      <article class="kpi-card">
        <div class="kpi-top"><span>Hábitos completados</span><span class="kpi-icon peach-soft">${icon('check')}</span></div>
        <div class="kpi-value">${num(stats.done)}<span class="kpi-unit">/ ${num(stats.total)}</span></div>
        <div class="mini-checks" aria-hidden="true">${Array.from({ length: 16 }, (_, i) => `<span class="${(stats.percent / 100) * 16 > i ? 'filled' : ''}"></span>`).join('')}</div>
        <div class="kpi-bottom">${data.habits.length} ${plural(data.habits.length, 'hábito activo', 'hábitos activos')} <span class="dot-separator">·</span> ${daysInMonth(ui.year, ui.month)} días</div>
      </article>
      <article class="kpi-card">
        <div class="kpi-top"><span>Tiempo de aprendizaje</span><span class="kpi-icon purple-soft">${icon('clock')}</span></div>
        <div class="kpi-value">${Math.floor(stats.minutes / 60)}<span class="time-unit">h</span> ${String(stats.minutes % 60).padStart(2, '0')}<span class="time-unit">min</span></div>
        ${learningBarHtml}
        <div class="kpi-bottom">${rec.sessions.length} ${plural(rec.sessions.length, 'sesión', 'sesiones')} <span class="dot-separator">·</span> Meta: ${weeklyGoalText} / semana</div>
      </article>
      <article class="kpi-card steps-kpi">
        <div class="kpi-top"><span>Pasos · ${ui.day} de ${MONTHS[ui.month].toLowerCase()}</span><span class="kpi-icon cyan-soft">${icon('steps')}</span></div>
        <button type="button" class="steps-value" data-action="edit-steps" aria-label="Registrar pasos del día ${ui.day}">
          <span class="kpi-value">${num(stepCount)}<span class="kpi-unit">/ ${num(goal)}</span></span>${icon('edit')}
        </button>
        ${progress(pct(stepCount, goal), 'var(--accent-cyan)')}
        <div class="kpi-bottom">
          <span>${stepsCaption}</span>
          <button type="button" class="text-button" data-action="edit-steps">Registrar ${icon('arrow')}</button>
        </div>
      </article>
    </section>
    <div class="dashboard-primary">
      <section class="card habit-card">
        <div class="card-header">
          <div>
            <h2>Tu mapa de hábitos<span class="counter-badge">${badgeText}</span></h2>
            <p id="calendar-drag-help">Desliza o arrastra un espacio vacío para ver más días.</p>
          </div>
          <div class="card-header-actions">
            <label class="sr-only" for="habit-filter">Filtrar hábitos</label>
            <select id="habit-filter">${['Todos', ...HABIT_GROUPS].map(x => `<option ${ui.group === x ? 'selected' : ''}>${x}</option>`).join('')}</select>
            <button type="button" class="button small secondary" data-action="add-habit">${icon('plus')}Nuevo hábito</button>
          </div>
        </div>
        ${habitMatrix(stats)}
        <div class="matrix-bottom">
          <span>${icon('info')}Los días sin casilla son días de descanso.</span>
          <div>${WEEK_COLORS.map((c, i) => `<span class="week-legend"><i style="background:${c}"></i>S${i + 1}</span>`).join('')}</div>
        </div>
      </section>
      <aside class="dashboard-aside">
        <section class="card monthly-progress">
          <div class="card-header"><h2>Así va tu mes</h2>${icon('target', 'muted')}</div>
          ${donut(stats.percent, 156, 'var(--accent)', 'Cumplimiento')}
          <div class="donut-legend">
            <div><span><i class="tiny-dot accent-bg"></i>Completado</span><strong>${num(stats.done)}</strong></div>
            <div><span><i class="tiny-dot gray-bg"></i>Por completar</span><strong>${num(stats.incomplete)}</strong></div>
          </div>
          <div class="encouragement">${icon('spark')} Cada pequeño esfuerzo suma.</div>
        </section>
        ${ranking(stats)}
      </aside>
    </div>
    <div class="dashboard-secondary">${weeklySummary()}${monthlySummary()}${goalCard()}${notesCard()}</div>
    <section class="today-strip">
      <div class="today-strip-icon">${icon('calendar')}</div>
      <div>
        <span class="eyebrow">TU PLAN TIENE ESPACIO PARA TODO</span>
        <strong>Trabajo, movimiento y ${weeklyGoalText} semanales para crecer.</strong>
        <p>Lunes a viernes con intención. Fines de semana a tu ritmo.</p>
      </div>
      <div class="today-strip-tags"><span>🗣️ Idiomas</span><span>🎯 Enfoque profundo</span><span>👟 ${num(goal)} pasos</span></div>
      <button type="button" class="button secondary" data-action="navigate" data-view="schedule">Ver mi horario${icon('arrow')}</button>
    </section>`;
}

function habitMatrix(stats) {
  const rec = record();
  const goal = stepGoal();
  const totalDays = daysInMonth(ui.year, ui.month);
  const filtered = stats.habits.filter(h => ui.group === 'Todos' || h.group === ui.group);
  const gridStyle = `--days:${totalDays}`;

  let barChart = `<div class="matrix-row daily-chart" style="${gridStyle}"><div class="matrix-label daily-chart-label"><span class="chart-key">${icon('chart')} Ritmo diario</span><small>% de hábitos cumplidos</small></div>`;
  for (const d of stats.daily) {
    barChart += `<div class="day-bar-cell ${d.day === ui.day ? 'selected-day' : ''}" style="--week:${WEEK_COLORS[Math.floor((d.day - 1) / 7)]}"><span class="day-bar-percent">${Math.round(d.percent)}<small>%</small></span><div class="bar-track"><span style="height:${Math.max(4, d.percent)}%;opacity:${d.percent ? 1 : 0.2}"></span></div></div>`;
  }
  barChart += '<div class="progress-label">META<br><span>mensual</span></div></div>';

  const weeks = `<div class="matrix-row weeks-row" style="${gridStyle}"><div class="matrix-label">HÁBITO / FRECUENCIA</div>${Array.from(
    { length: Math.ceil(totalDays / 7) },
    (_, i) => {
      const span = Math.min(7, totalDays - i * 7);
      const label = span <= 2 ? `S${i + 1}` : `SEMANA ${i + 1}`;
      return `<div class="week-title" style="grid-column:span ${span};--week:${WEEK_COLORS[i]}" title="Semana ${i + 1}">${label}</div>`;
    },
  ).join('')}<div class="progress-label">PROGRESO</div></div>`;

  const days = `<div class="matrix-row days-row" style="${gridStyle}"><div class="matrix-label">${MONTHS[ui.month].toUpperCase()} ${ui.year}</div>${stats.daily
    .map(d => {
      const wd = weekday(ui.year, ui.month, d.day);
      return `<button type="button" class="day-heading ${d.day === ui.day ? 'selected' : ''} ${wd % 6 === 0 ? 'weekend' : ''}" data-action="select-day" data-day="${d.day}" aria-label="Seleccionar ${WEEKDAY_NAMES[wd]} ${d.day} de ${MONTHS[ui.month]}" aria-pressed="${d.day === ui.day ? 'true' : 'false'}"><span>${WEEKDAY_SHORT[wd]}</span><strong>${String(d.day).padStart(2, '0')}</strong></button>`;
    })
    .join('')}<div class="progress-label">HECHO / META</div></div>`;

  const rows = filtered
    .map((h, index) => {
      const freqLabel =
        h.days.length === 7
          ? 'Cada día'
          : h.days.length === 5 && ![0, 6].some(d => h.days.includes(d))
            ? 'Lun – Vie'
            : h.days.map(d => WEEKDAY_SHORT[d]).join(' · ');
      return `<div class="matrix-row habit-row" style="${gridStyle}">
        <div class="matrix-label habit-name">
          <span class="habit-number">${String(index + 1).padStart(2, '0')}</span>
          <span class="habit-emoji" aria-hidden="true">${escape(h.emoji)}</span>
          <button type="button" class="habit-edit" data-action="edit-habit" data-id="${escape(h.id)}" title="Editar ${escape(h.name)}">
            <span>${escape(h.name)}</span>
            <small>${freqLabel}</small>
            ${icon('edit')}
          </button>
        </div>
        ${stats.daily
          .map(
            d =>
              `<div class="check-cell ${Math.floor((d.day - 1) / 7) % 2 ? 'alternate-week' : ''} ${d.day === ui.day ? 'selected-column' : ''}" style="--week:${WEEK_COLORS[Math.floor((d.day - 1) / 7)]}">${
                isScheduled(h, ui.year, ui.month, d.day)
                  ? `<input type="checkbox" class="habit-check" data-habit="${escape(h.id)}" data-day="${d.day}" ${isChecked(h, rec, d.day, goal) ? 'checked' : ''} aria-label="${escape(h.name)}, ${d.day} de ${MONTHS[ui.month]}" title="${escape(h.name)} · ${d.day} ${MONTHS[ui.month]}${h.type === 'steps' ? ` · marcar registra ${num(goal)} pasos` : ''}">`
                  : '<span class="rest-mark" title="Día de descanso" aria-hidden="true">·</span>'
              }</div>`,
          )
          .join('')}
        <div class="habit-progress">${progress(h.percent, 'var(--accent)')}<span>${h.done}<small> / ${h.total}</small></span></div>
      </div>`;
    })
    .join('');

  const counts = ['Completados', 'Por completar']
    .map(
      (label, index) =>
        `<div class="matrix-row count-row" style="${gridStyle}"><div class="matrix-label"><i class="tiny-dot ${index ? 'gray-bg' : 'accent-bg'}"></i>${label}</div>${stats.daily.map(d => `<span class="daily-count ${!index && d.done ? 'nonzero' : ''}">${index ? d.total - d.done : d.done}</span>`).join('')}<span class="progress-spacer" aria-hidden="true"></span></div>`,
    )
    .join('');

  const width = totalDays * 28;
  const height = 56;
  const points = stats.daily.map((d, i) => [((i + 0.5) / totalDays) * width, height - 8 - d.percent * 0.4]);
  const line = points.map(([x, y], i) => `${i ? 'L' : 'M'}${x.toFixed(1)},${y.toFixed(1)}`).join(' ');
  const firstX = points[0]?.[0]?.toFixed(1) ?? '0';
  const lastX = points.at(-1)?.[0]?.toFixed(1) ?? String(width);

  const curve = `<div class="matrix-row consistency-row" style="${gridStyle}">
    <div class="matrix-label"><span class="chart-key">${icon('pulse')}Consistencia</span><small>Tu huella, día a día</small></div>
    <div class="consistency-chart" style="grid-column:span ${totalDays}">
      <svg viewBox="0 0 ${width} ${height}" preserveAspectRatio="none" role="img" aria-label="Curva de consistencia diaria de ${MONTHS[ui.month]}">
        <defs>
          <linearGradient id="area-fill" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" style="stop-color:var(--accent);stop-opacity:.26"/>
            <stop offset="100%" style="stop-color:var(--accent);stop-opacity:.02"/>
          </linearGradient>
        </defs>
        <path d="${line} L${lastX},${height} L${firstX},${height}Z" fill="url(#area-fill)"/>
        <path d="${line}" fill="none" stroke="var(--accent)" stroke-width="2" vector-effect="non-scaling-stroke"/>
      </svg>
    </div>
    <div class="progress-label">${percent(stats.percent)}</div>
  </div>`;

  return `<div class="matrix-scroll" tabindex="0" role="region" aria-label="Calendario interactivo de hábitos. Desplaza horizontalmente para ver todos los días." aria-describedby="calendar-drag-help"><div class="matrix-inner">${barChart}${weeks}${days}${rows || '<div class="matrix-empty">No hay hábitos en esta categoría.</div>'}${counts}${curve}</div></div>`;
}

function ranking(stats) {
  const sorted = [...stats.habits].sort((a, b) => b.percent - a.percent || b.done - a.done).slice(0, 10);
  return `<section class="card ranking-card">
    <div class="card-header"><div><h2>El podio de la constancia <span aria-hidden="true">🔥</span></h2><p>Tus 10 hábitos más consistentes</p></div></div>
    <div class="ranking-list">${
      sorted
        .map(
          (h, i) =>
            `<div class="ranking-row"><span class="rank ${i < 3 ? `rank-${i}` : ''}">${String(i + 1).padStart(2, '0')}</span><span class="ranking-emoji" aria-hidden="true">${escape(h.emoji)}</span><div class="ranking-name"><span>${escape(h.name)}</span>${progress(h.percent, i === 0 ? 'var(--accent)' : 'var(--bar-muted)')}</div><strong>${Math.round(h.percent)}<small>%</small></strong></div>`,
        )
        .join('') || '<div class="inline-empty">Agrega tu primer hábito para empezar.</div>'
    }</div>
  </section>`;
}

function weeklySummary() {
  const s = monthStats(data, ui.year, ui.month, ui.week);
  const totalDays = daysInMonth(ui.year, ui.month);
  return `<section class="card weekly-card">
    <div class="card-header">
      <div><span class="eyebrow">EL PROGRESO SE SUMA</span><h2>Tu semana, en perspectiva</h2></div>
      <label class="sr-only" for="week-filter">Seleccionar semana</label>
      <select id="week-filter">
        <option value="0">Todas las semanas</option>
        ${Array.from({ length: Math.ceil(totalDays / 7) }, (_, i) => `<option value="${i + 1}" ${ui.week === i + 1 ? 'selected' : ''}>Semana ${i + 1} · ${i * 7 + 1}–${Math.min((i + 1) * 7, totalDays)}</option>`).join('')}
      </select>
    </div>
    <div class="weekly-overview">
      ${donut(s.percent, 124, 'var(--accent-purple)', 'Completado')}
      <div class="week-metrics">
        <div><i class="tiny-dot purple-bg"></i><span>Completados</span><strong>${num(s.done)}</strong></div>
        <div><i class="tiny-dot gray-bg"></i><span>Por completar</span><strong>${num(s.incomplete)}</strong></div>
        <div><span>Total planificado</span><strong>${num(s.total)}</strong></div>
      </div>
    </div>
    <div class="week-breakdown">${
      s.habits
        .map(
          h =>
            `<div><span>${escape(h.emoji)} ${escape(h.name)}</span>${progress(h.percent, 'var(--accent-purple)')}<small>${h.done}/${h.total}</small></div>`,
        )
        .join('') || '<div class="inline-empty">Agrega hábitos para ver el desglose.</div>'
    }</div>
  </section>`;
}

function monthlySummary() {
  const months = Array.from({ length: 6 }, (_, i) => ui.semester * 6 + i);
  const semLabel = ui.semester === 0 ? 'Ene–Jun' : 'Jul–Dic';
  const nextSemLabel = ui.semester === 0 ? 'Jul–Dic' : 'Ene–Jun';
  return `<section class="card comparison-card">
    <div class="card-header">
      <div><span class="eyebrow">LA VISTA A LARGO PLAZO</span><h2>Mes a mes</h2></div>
      <div class="comparison-controls">
        <button type="button" class="subtle-tag subtle-button" data-action="toggle-semester" aria-label="Cambiar a semestre ${nextSemLabel}" title="Ver ${nextSemLabel}">${semLabel} · ${ui.year}</button>
      </div>
    </div>
    <p class="card-description">Tu constancia se convierte en una historia.</p>
    <div class="month-comparison">${months
      .map((m, i) => {
        const s = monthStats(data, ui.year, m);
        return `<button type="button" data-action="month" data-month="${m}" class="comparison-row ${m === ui.month ? 'selected' : ''}"><span>${MONTHS[m]}</span><div class="comparison-track"><div style="width:${s.percent}%;background:${WEEK_COLORS[i % 5]}"></div>${m === ui.month ? '<span class="current-caption">MES ACTIVO</span>' : ''}</div><strong>${percent(s.percent)}</strong></button>`;
      })
      .join('')}</div>
    <div class="comparison-tip">${icon('leaf')} No necesitas un mes perfecto. Solo seguir volviendo.</div>
  </section>`;
}

function goalCard(full = false) {
  const goals = record().goals;
  const done = goals.filter(g => g.done).length;
  return `<section class="card goals-card ${full ? 'expanded' : ''}">
    <div class="card-header">
      <div><span class="eyebrow">CON INTENCIÓN</span><h2>Objetivos de ${MONTHS[ui.month].toLowerCase()}</h2></div>
      <span class="counter-badge">${done}/${goals.length}</span>
    </div>
    ${progress(pct(done, goals.length), 'var(--accent-peach)')}
    <div class="goal-list">${
      goals
        .map(
          g =>
            `<div class="goal-row"><label><input type="checkbox" class="goal-check" data-goal="${escape(g.id)}" ${g.done ? 'checked' : ''}><span>${escape(g.text)}</span></label><div class="goal-actions"><button type="button" class="icon-button" data-action="edit-goal" data-id="${escape(g.id)}" aria-label="Editar objetivo ${escape(g.text)}">${icon('edit')}</button><button type="button" class="icon-button" data-action="delete-goal" data-id="${escape(g.id)}" aria-label="Eliminar objetivo ${escape(g.text)}">${icon('trash')}</button></div></div>`,
        )
        .join('') || '<div class="inline-empty">Haz espacio para tu siguiente meta.</div>'
    }</div>
    <button type="button" class="add-inline" data-action="add-goal">${icon('plus')}Añadir un objetivo</button>
  </section>`;
}

function notesCard() {
  const notes = record().notes;
  return `<section class="card notes-card">
    <div class="card-header"><div><span class="eyebrow">DESPEJA TU MENTE</span><h2>Notas y pequeñas ideas</h2></div>${icon('edit', 'muted')}</div>
    <textarea id="month-notes" aria-label="Notas de ${MONTHS[ui.month]}" placeholder="¿Qué tienes en mente?&#10;&#10;Ideas, recordatorios, algo que no quieres olvidar…" maxlength="30000">${escape(notes)}</textarea>
    <div class="notes-footer"><span>${icon('check')}Guardado automático</span><span id="notes-count">${num(notes.length)} caracteres</span></div>
  </section>`;
}

function scheduleView() {
  const plan = data.studyPlan[ui.studyDay] || data.studyPlan[0];
  const routine = data.routine;
  const startDay = routine[0]?.start || '07:00';
  const endDay = routine.at(-1)?.start || '23:00';
  const weeklyStudy = formatShortDuration(weeklyStudyGoalMinutes(data.studyPlan));
  const goal = stepGoal();
  const priorityLabel =
    CATEGORIES[plan.category].priority === 'Alta'
      ? 'Prioridad alta'
      : CATEGORIES[plan.category].priority === 'Media'
        ? 'Prioridad media'
        : 'Exploración flexible';

  return `
    <section class="schedule-banner">
      <div class="banner-intro">
        <div class="banner-symbol">${icon('calendar')}</div>
        <div>
          <h2>Una rutina con intención.</h2>
          <p>${escape(startDay)} inicio <span>·</span> ${escape(endDay)} cierre <span>·</span> De lunes a viernes</p>
        </div>
      </div>
      <div class="banner-stats">
        <div class="banner-stat"><strong>${weeklyStudy}</strong> <span>de estudio profundo / semana</span></div>
        <div class="banner-stat"><strong>${num(goal)}</strong> <span>pasos de meta cada día</span></div>
      </div>
    </section>
    <div class="schedule-layout">
      <section class="card routine-card">
        <div class="card-header">
          <div><span class="eyebrow">TU DÍA BASE</span><h2>Lunes a viernes</h2></div>
          <div class="card-header-actions">
            <span class="subtle-tag">${escape(startDay)} → ${escape(endDay)}</span>
            <button type="button" class="button small secondary" data-action="add-routine">${icon('plus')}Añadir bloque</button>
          </div>
        </div>
        ${
          routine.length
            ? `<div class="routine-list">${routine
                .map(
                  r =>
                    `<div class="routine-row ${r.type === 'Estudio' ? 'focus-row' : ''}">
                      <div class="routine-time"><strong>${escape(r.start)}</strong><span>${escape(r.end)}</span></div>
                      <div class="routine-marker" aria-hidden="true"></div>
                      <span class="routine-emoji" aria-hidden="true">${escape(r.emoji)}</span>
                      <div class="routine-content"><strong>${escape(r.title)}</strong><span>${escape(r.note || r.type)}</span></div>
                      <span class="duration">${escape(r.duration)}</span>
                      <div class="routine-actions">
                        <button type="button" class="icon-button" data-action="edit-routine" data-id="${escape(r.id)}" aria-label="Editar bloque ${escape(r.title)}">${icon('edit')}</button>
                        <button type="button" class="icon-button" data-action="delete-routine" data-id="${escape(r.id)}" aria-label="Eliminar bloque ${escape(r.title)}">${icon('trash')}</button>
                      </div>
                    </div>`,
                )
                .join('')}</div>`
            : empty(
                'Tu horario está vacío.',
                'Añade bloques de tiempo para diseñar tu día ideal de lunes a viernes.',
                `<button type="button" class="button secondary" data-action="add-routine">${icon('plus')}Crear primer bloque</button>`,
              )
        }
      </section>
      <div class="schedule-right">
        <section class="card study-plan-card">
          <div class="card-header">
            <div><span class="eyebrow">APRENDER CON DIRECCIÓN</span><h2>Tu foco de cada noche</h2></div>
            <button type="button" class="button small secondary" data-action="edit-study-day">${icon('edit')}Editar ${plan.day.toLowerCase()}</button>
          </div>
          <div class="weekday-tabs" role="tablist" aria-label="Días de estudio">${data.studyPlan
            .map(
              (p, i) =>
                `<button type="button" role="tab" aria-selected="${i === ui.studyDay ? 'true' : 'false'}" aria-label="${escape(p.day)}" class="${i === ui.studyDay ? 'active' : ''}" data-action="study-day" data-day="${i}">${escape(p.day.slice(0, 3))}</button>`,
            )
            .join('')}</div>
          <div class="study-focus" role="tabpanel">
            <div class="study-focus-head">
              <span class="focus-emoji" aria-hidden="true">${escape(plan.emoji)}</span>
              <span class="priority-tag">${priorityLabel}</span>
            </div>
            <h3>${escape(plan.title)}</h3>
            <div class="study-block"><span>${escape(plan.block1Time)}</span><strong>${escape(plan.block1)}</strong><small>${plan.block1Minutes} minutos</small></div>
            <div class="break-divider">${escape(plan.breakLabel)}</div>
            <div class="study-block"><span>${escape(plan.block2Time)}</span><strong>${escape(plan.block2)}</strong><small>${plan.block2Minutes} minutos</small></div>
            <p class="study-detail">${escape(plan.detail)}</p>
          </div>
        </section>
        <section class="card flexible-card">
          <div class="card-header"><h2>🗣️ Micro-sesiones entre bloques</h2><span class="subtle-tag">30–45 min / día</span></div>
          <p>Aprovecha los espacios libres del día con prácticas cortas. Divide tu objetivo en bloques de 10 + 15 + 15 minutos cuando tengas una jornada agitada.</p>
          <div class="english-tags"><span>Repaso</span><span>Audio / lectura</span><span>Práctica breve</span></div>
          <p class="small-copy">Úsalos para idiomas, lectura o tarjetas de repaso, y reserva los bloques profundos para tus proyectos que requieren máxima concentración.</p>
        </section>
        <section class="weekend-card">${icon('leaf')}<div><h3>El fin de semana es tuyo.</h3><p>Sábado libre: planes, proyectos o descanso. Domingo: revisión opcional de 20–30 min. Tu base de constancia está de lunes a viernes.</p></div></section>
      </div>
    </div>
    <section class="card priorities-card">
      <div class="card-header"><div><span class="eyebrow">UN CAMINO A LARGO PLAZO</span><h2>Tus prioridades</h2></div><span class="subtle-tag">${weeklyStudy} de estudio profundo / semana</span></div>
      <div class="priority-grid">
        <div><span class="priority-dot high"></span><h3>Tu próximo salto profesional</h3><small>PRIORIDAD ALTA</small><p>Tu habilidad principal, idiomas y proyectos aplicados que impulsan directamente tus metas actuales.</p></div>
        <div><span class="priority-dot medium"></span><h3>Las bases que multiplican</h3><small>PRIORIDAD MEDIA</small><p>Fundamentos teóricos y repaso estructurado. Una inversión duradera que fortalece todo lo demás.</p></div>
        <div><span class="priority-dot low"></span><h3>Curiosidad sin prisa</h3><small>LARGO PLAZO</small><p>Exploración creativa y proyectos personales: avanza paso a paso y disfruta el proceso.</p></div>
      </div>
    </section>`;
}

function studyView(stats) {
  const sessions = [...record().sessions].sort((a, b) => b.date.localeCompare(a.date));
  const grouped = Object.entries(CATEGORIES).map(([key, c]) => {
    const catSessions = sessions.filter(s => s.category === key);
    return { ...c, key, count: catSessions.length, minutes: catSessions.reduce((sum, s) => sum + s.minutes, 0) };
  });
  const weeks = Array.from(
    { length: Math.ceil(daysInMonth(ui.year, ui.month) / 7) },
    (_, i) => monthStats(data, ui.year, ui.month, i + 1).minutes,
  );
  const maxWeek = Math.max(165, ...weeks);

  return `
    <div class="learning-summary">
      <article class="card learning-total">
        <span class="eyebrow">${MONTHS[ui.month].toUpperCase()} EN CONOCIMIENTO</span>
        <h2>${minutes(stats.minutes)}</h2>
        <p>${sessions.length} ${plural(sessions.length, 'sesión registrada', 'sesiones registradas')}. Cada minuto cuenta.</p>
        <div class="learning-total-footer">${icon('book')} Tu progreso va mucho más allá de una racha.</div>
      </article>
      <section class="card learning-weeks">
        <div class="card-header"><h2>Minutos por semana</h2><span class="subtle-tag">Todas las áreas</span></div>
        <div class="learning-bars">${weeks
          .map(
            (v, i) =>
              `<div><strong>${num(v)}<small> min</small></strong><div class="learning-bar-track"><span style="height:${pct(v, maxWeek)}%;background:${WEEK_COLORS[i]}"></span></div><span>Semana ${i + 1}</span></div>`,
          )
          .join('')}</div>
      </section>
    </div>
    <div class="learning-categories">${grouped
      .map(
        c =>
          `<article class="card category-card" style="--category:${c.color}"><div class="category-card-top"><span class="category-dot"></span><span class="category-priority">${c.priority}</span></div><h3>${c.name}</h3><strong>${minutes(c.minutes)}</strong><small>${c.count} ${plural(c.count, 'sesión registrada', 'sesiones registradas')}</small></article>`,
      )
      .join('')}</div>
    <section class="card sessions-card">
      <div class="card-header">
        <div><h2>Mi bitácora de aprendizaje</h2><p>El tiempo que dedicas. Las cosas que ahora sabes.</p></div>
        <button type="button" class="button primary small" data-action="add-session">${icon('plus')}Registrar sesión</button>
      </div>
      ${
        sessions.length
          ? `<div class="session-list">${sessions
              .map(
                s =>
                  `<article class="session-row"><div class="session-date"><strong>${Number(s.date.slice(8))}</strong><span>${MONTHS[ui.month].slice(0, 3)}</span></div><span class="session-category-dot" style="background:${CATEGORIES[s.category].color}"></span><div class="session-content"><span class="session-category">${CATEGORIES[s.category].name}</span><p>${escape(s.learning) || 'Sesión de práctica y aprendizaje.'}</p></div><strong class="session-duration">${minutes(s.minutes)}</strong><div class="session-actions"><button type="button" class="icon-button" data-action="edit-session" data-id="${escape(s.id)}" aria-label="Editar sesión del ${Number(s.date.slice(8))}">${icon('edit')}</button><button type="button" class="icon-button" data-action="delete-session" data-id="${escape(s.id)}" aria-label="Eliminar sesión del ${Number(s.date.slice(8))}">${icon('trash')}</button></div></article>`,
              )
              .join('')}</div>`
          : empty(
              'Tu siguiente aprendizaje empieza aquí.',
              'Registra los minutos reales y una idea de lo que aprendiste. Al final del mes podrás ver cuánto avanzaste.',
              `<button type="button" class="button secondary" data-action="add-session">${icon('plus')}Mi primera sesión</button>`,
            )
      }
    </section>
    <div class="learning-tip">${icon('info')}Las sesiones miden tiempo real. Los checks de hábitos miden cumplimiento: puedes registrar ambos de forma independiente.</div>`;
}

function goalsView() {
  const goals = record().goals;
  const complete = goals.filter(g => g.done).length;
  return `
    <section class="goals-banner">
      <div>
        <span class="eyebrow">${MONTHS[ui.month].toUpperCase()} ${ui.year}</span>
        <h2>Cosas que quieres hacer realidad.</h2>
        <p>Que cada objetivo tenga un lugar. Y cada avance, su momento.</p>
      </div>
      <div>${donut(pct(complete, goals.length), 144, 'var(--accent-peach)', 'Conseguido')}</div>
    </section>
    <div class="goals-layout">${goalCard(true)}${notesCard()}</div>
    <section class="gentle-reminder">${icon('spark')}Avanzar también es ajustar el plan. Tus objetivos pueden cambiar contigo.</section>`;
}

function instructionsView() {
  const goal = stepGoal();
  const items = [
    [
      '01',
      'grid',
      'Un check, un paso adelante',
      'Selecciona el mes y marca tus hábitos. Mantén pulsado el botón izquierdo del mouse en un espacio vacío y arrastra a los lados para recorrer los días. En móvil, desliza con el dedo. Los porcentajes, gráficos y ranking cambian al instante.',
    ],
    [
      '02',
      'sliders',
      'Personaliza tu espacio y tema',
      'Elige entre los temas Oscuro, Blanco neutro y Rosado en un clic. Desde «Personalizar» puedes cambiar tu nombre, inicial/emoji, subtítulo y tu meta diaria de pasos.',
    ],
    [
      '03',
      'steps',
      `${num(goal)} pasos, cada día`,
      `Haz clic en un día del calendario y usa «Registrar» en la tarjeta de pasos. Al alcanzar ${num(goal)}, el hábito se marca automáticamente. Puedes ajustar esa meta en cualquier momento.`,
    ],
    [
      '04',
      'calendar',
      'Tu horario y estudio editables',
      'En Mi horario puedes añadir, editar o eliminar bloques de tu rutina diaria y personalizar el foco de estudio de lunes a viernes para adaptarlo a tu ritmo real.',
    ],
    [
      '05',
      'book',
      'Aprender es más que cumplir',
      'Registra sesiones con fecha, categoría, minutos reales y qué aprendiste. En Aprendizaje verás horas por área, semanas y tu bitácora detallada.',
    ],
    [
      '06',
      'smartphone',
      'Funciona offline e instalable (PWA)',
      'PULSO incluye soporte offline. Puedes instalarlo desde el menú del navegador en tu móvil o computadora para abrirlo como app y seguir registrando incluso sin internet.',
    ],
  ];

  return `
    <section class="instructions-hero">
      <span class="brand-mark">${icon('pulse')}</span>
      <div>
        <h2>Menos perfección. Más constancia.</h2>
        <p>PULSO convierte tus pequeñas acciones en una visión clara de tu progreso.</p>
      </div>
    </section>
    <div class="guide-grid">${items
      .map(
        ([n, i, title, body]) =>
          `<article class="card guide-card"><div class="guide-top"><span>${n}</span>${icon(i)}</div><h3>${title}</h3><p>${body}</p></article>`,
      )
      .join('')}</div>
    <div class="guide-bottom">
      <section class="card">
        <div class="card-header"><h2>${icon('shield')}Tus datos, contigo</h2></div>
        <p>Los datos se guardan en localStorage de este navegador y este dispositivo. No se envían a ningún servidor. Exporta un respaldo JSON periódicamente para conservar tu historial o llevarlo a otro equipo (compatible con respaldos v1 y v2).</p>
        <div class="guide-buttons">
          <button type="button" class="button secondary" data-action="export">${icon('download')}Exportar respaldo</button>
          <button type="button" class="button secondary" data-action="import">${icon('upload')}Importar respaldo</button>
        </div>
      </section>
      <section class="card">
        <div class="card-header"><h2>${icon('chart')}Cómo se calcula tu progreso</h2></div>
        <p>El porcentaje mensual es: checks completados ÷ casillas planificadas del mes × 100. Las semanas son bloques de 7 días (1–7, 8–14, etc.). El ranking usa el mismo cálculo por hábito.</p>
        <p>La racha cuenta días consecutivos con al menos un hábito marcado. Cada hábito aporta 10 XP, cada 15 minutos de aprendizaje aporta 5 XP y cada 500 XP subes de nivel.</p>
      </section>
    </div>`;
}

function openModal(title, subtitle, body, onSubmit, submitLabel = 'Guardar cambios') {
  flushPendingSave();
  modalReturnFocus = document.activeElement;
  $('#app').inert = true;
  $('#modal-root').innerHTML = `
    <div class="modal-backdrop">
      <section class="modal" role="dialog" aria-modal="true" aria-labelledby="modal-title" aria-describedby="modal-description">
        <div class="modal-heading">
          <div>
            <span class="eyebrow">TU ESPACIO, A TU MEDIDA</span>
            <h2 id="modal-title">${escape(title)}</h2>
          </div>
          <button type="button" class="icon-button" data-close-modal aria-label="Cerrar diálogo">${icon('close')}</button>
        </div>
        <p id="modal-description" class="modal-subtitle">${escape(subtitle)}</p>
        <form id="modal-form">
          ${body}
          <div id="form-error" role="alert"></div>
          <div class="modal-footer">
            <button type="button" class="button secondary" data-close-modal>Cancelar</button>
            <button type="submit" class="button primary">${icon('check')}${escape(submitLabel)}</button>
          </div>
        </form>
      </section>
    </div>`;
  document.body.classList.add('modal-open');
  $('#modal-form').addEventListener('submit', event => {
    event.preventDefault();
    try {
      onSubmit(new FormData(event.target));
    } catch (e) {
      $('#form-error').textContent = e.message;
    }
  });
  requestAnimationFrame(() => {
    const firstField =
      $('#modal-form input:not([type=hidden]):not([type=checkbox]):not([type=radio]), #modal-form textarea, #modal-form select') ||
      $('#modal-form button[type=submit], .modal button');
    firstField?.focus();
  });
}

function closeModal() {
  $('#modal-root').innerHTML = '';
  $('#app').inert = false;
  document.body.classList.remove('modal-open');
  if (pendingSyncRender) {
    pendingSyncRender = false;
    rerenderPreservingScroll();
  }
  if (modalReturnFocus?.isConnected) modalReturnFocus.focus();
}

function profileModal() {
  const pr = data.profile;
  const current = activeTheme();
  openModal(
    'Personalizar mi espacio',
    'Ajusta tu identidad, tema visual y meta diaria de pasos para adaptar PULSO a tu estilo.',
    `<div class="form-row">
      <label class="emoji-field">Avatar<input name="avatar" value="${escape(pr.avatar)}" maxlength="8" required></label>
      <label class="grow">Tu nombre<input name="userName" value="${escape(pr.userName)}" maxlength="60" required></label>
    </div>
    <label>Nombre del espacio<input name="workspaceName" value="${escape(pr.workspaceName)}" maxlength="60" required></label>
    <label>Frase o subtítulo<input name="tagline" value="${escape(pr.tagline)}" maxlength="100" placeholder="Un poco mejor, cada día"></label>
    <label>Meta diaria de pasos<input name="stepGoal" type="number" min="500" max="200000" step="100" value="${pr.stepGoal}" inputmode="numeric" required></label>
    <fieldset class="theme-picker-field">
      <legend>Tema visual</legend>
      <div class="theme-cards">${THEMES.map(t => {
        const meta = THEME_META[t];
        return `<label class="theme-card-option">
          <input type="radio" name="theme" value="${t}" ${current === t ? 'checked' : ''}>
          <span class="theme-card-body">
            <span class="theme-preview theme-preview-${t}" aria-hidden="true"><i></i><i></i><i></i></span>
            <strong>${meta.label}</strong>
            <small>${meta.desc}</small>
          </span>
        </label>`;
      }).join('')}</div>
    </fieldset>`,
    form => {
      const avatar = String(form.get('avatar') || '').trim();
      const userName = String(form.get('userName') || '').trim();
      const workspaceName = String(form.get('workspaceName') || '').trim();
      const tagline = String(form.get('tagline') || '').trim();
      const nextStepGoal = Number(form.get('stepGoal'));
      const theme = String(form.get('theme') || 'dark');
      if (!avatar || !userName || !workspaceName) throw new Error('Completa tu avatar, nombre y nombre del espacio.');
      if (!Number.isInteger(nextStepGoal) || nextStepGoal < 500 || nextStepGoal > 200000) {
        throw new Error('Define una meta diaria entre 500 y 200.000 pasos.');
      }
      if (!THEMES.includes(theme)) throw new Error('Elige un tema válido.');
      data.profile = { workspaceName, tagline, userName, avatar, stepGoal: nextStepGoal };
      data.preferences.theme = theme;
      applyThemeToDOM(theme);
      save();
      closeModal();
      rerenderPreservingScroll();
      toast('Preferencias guardadas.');
    },
    'Guardar perfil',
  );
}

function habitModal(id) {
  const h = id ? data.habits.find(item => item.id === id) : null;
  if (!h && data.habits.length >= 25) {
    toast('Puedes tener hasta 25 hábitos. Edita o elimina uno para añadir otro.', true);
    return;
  }
  const hasStepsHabit = data.habits.some(item => item.type === 'steps');
  const goal = stepGoal();
  openModal(
    h ? 'Editar hábito' : 'Un nuevo hábito',
    h
      ? 'Los cambios de nombre y frecuencia se aplican a todos los meses.'
      : 'Elige algo pequeño que quieras repetir. Cada acción cuenta.',
    `<div class="form-row">
      <label class="emoji-field">Emoji<input name="emoji" value="${escape(h?.emoji || '✨')}" maxlength="20" required></label>
      <label class="grow">Nombre del hábito<input name="name" value="${escape(h?.name || '')}" placeholder="Ej. Ir al gym, Meditar 10 min, Leer 10 páginas…" maxlength="80" required></label>
    </div>
    <label>Categoría<select name="group">${HABIT_GROUPS.map(g => `<option ${h?.group === g ? 'selected' : ''}>${g}</option>`).join('')}</select></label>
    <fieldset class="frequency-field">
      <legend>¿Qué días quieres hacerlo?</legend>
      <div class="frequency-days">${[1, 2, 3, 4, 5, 6, 0]
        .map(
          (d, i) =>
            `<label><input type="checkbox" name="days" value="${d}" ${(h?.days || [1, 2, 3, 4, 5]).includes(d) ? 'checked' : ''}><span>${['Lun', 'Mar', 'Mié', 'Jue', 'Vie', 'Sáb', 'Dom'][i]}</span></label>`,
        )
        .join('')}</div>
    </fieldset>
    ${h?.type === 'steps' ? `<p class="form-hint">Este hábito está conectado al registro de pasos. Su meta actual es ${num(goal)} pasos al día.</p>` : ''}
    ${!h && !hasStepsHabit ? `<label class="checkbox-field"><input type="checkbox" name="stepsLink" value="1"><span>Vincular al registro diario de ${num(goal)} pasos</span></label>` : ''}
    ${h ? `<button type="button" class="danger-link" data-action="delete-habit" data-id="${escape(h.id)}">${icon('trash')}Eliminar este hábito</button>` : ''}`,
    form => {
      const days = form.getAll('days').map(Number);
      const name = String(form.get('name') || '').trim();
      const emoji = String(form.get('emoji') || '').trim();
      const group = String(form.get('group') || '');
      if (!name || !emoji) throw new Error('Escribe un nombre y un emoji.');
      if (!days.length) throw new Error('Elige al menos un día de la semana.');
      if (!HABIT_GROUPS.includes(group)) throw new Error('Elige una categoría válida.');
      const values = { name, emoji, days, group };
      if (h) {
        Object.assign(h, values);
      } else {
        const nextHabit = { id: uid(), ...values };
        if (form.get('stepsLink') === '1' && !data.habits.some(item => item.type === 'steps')) {
          nextHabit.type = 'steps';
        }
        data.habits.push(nextHabit);
      }
      save();
      closeModal();
      rerenderPreservingScroll();
      toast(h ? 'Hábito actualizado.' : 'Un nuevo paso para tu mejor versión.');
    },
    h ? 'Guardar hábito' : 'Crear hábito',
  );
}

function routineModal(id) {
  const item = id ? data.routine.find(r => r.id === id) : null;
  if (!item && data.routine.length >= 40) {
    toast('Puedes tener hasta 40 bloques en tu horario.', true);
    return;
  }
  openModal(
    item ? 'Editar bloque de horario' : 'Nuevo bloque de horario',
    'Organiza tu rutina de lunes a viernes. Los bloques se ordenan automáticamente por hora de inicio.',
    `<div class="form-row">
      <label class="emoji-field">Emoji<input name="emoji" value="${escape(item?.emoji || '✨')}" maxlength="20" required></label>
      <label class="grow">Actividad<input name="title" value="${escape(item?.title || '')}" placeholder="Ej. Estudio profundo, Gym, Desayuno…" maxlength="80" required></label>
    </div>
    <div class="form-row">
      <label class="grow">Inicio<input name="start" type="time" value="${escape(item?.start || '09:00')}" required></label>
      <label class="grow">Fin<input name="end" type="time" value="${escape(item?.end || '10:00')}" required></label>
    </div>
    <label>Tipo de bloque<select name="type">${ROUTINE_TYPES.map(t => `<option ${item?.type === t ? 'selected' : ''}>${t}</option>`).join('')}</select></label>
    <label>Nota breve<input name="note" value="${escape(item?.note || '')}" placeholder="Ej. Sin distracciones ni notificaciones" maxlength="200"></label>`,
    form => {
      const emoji = String(form.get('emoji') || '').trim();
      const title = String(form.get('title') || '').trim();
      const start = String(form.get('start') || '').trim();
      const end = String(form.get('end') || '').trim();
      const type = String(form.get('type') || 'Personal');
      const note = String(form.get('note') || '').trim();
      if (!emoji || !title) throw new Error('Escribe un emoji y un título para el bloque.');
      if (!/^([01]\d|2[0-3]):[0-5]\d$/.test(start) || !/^([01]\d|2[0-3]):[0-5]\d$/.test(end)) {
        throw new Error('Selecciona horas válidas de inicio y fin.');
      }
      if (!ROUTINE_TYPES.includes(type)) throw new Error('Elige un tipo de bloque válido.');
      const duration = computeDurationLabel(start, end);
      const values = { emoji, title, start, end, duration, type, note };
      if (item) Object.assign(item, values);
      else data.routine.push({ id: uid(), ...values });
      data.routine.sort((a, b) => a.start.localeCompare(b.start));
      save();
      closeModal();
      rerenderPreservingScroll();
      toast(item ? 'Bloque actualizado.' : 'Bloque añadido a tu horario.');
    },
    item ? 'Guardar bloque' : 'Añadir bloque',
  );
}

function studyDayModal(dayIndex) {
  const plan = data.studyPlan[dayIndex];
  if (!plan) return;
  openModal(
    `Editar estudio · ${plan.day}`,
    'Personaliza los bloques nocturnos y el enfoque de este día.',
    `<div class="form-row">
      <label class="emoji-field">Emoji<input name="emoji" value="${escape(plan.emoji)}" maxlength="20" required></label>
      <label class="grow">Tema principal<input name="title" value="${escape(plan.title)}" maxlength="80" required></label>
    </div>
    <label>Categoría<select name="category">${Object.entries(CATEGORIES).map(([key, c]) => `<option value="${key}" ${plan.category === key ? 'selected' : ''}>${c.name}</option>`).join('')}</select></label>
    <div class="form-row">
      <label class="grow">Horario bloque 1<input name="block1Time" value="${escape(plan.block1Time)}" maxlength="30" required></label>
      <label class="grow">Minutos bloque 1<input name="block1Minutes" type="number" min="5" max="480" step="5" value="${plan.block1Minutes}" required></label>
    </div>
    <label>Bloque 1<input name="block1" value="${escape(plan.block1)}" maxlength="100" required></label>
    <label>Descanso entre bloques<input name="breakLabel" value="${escape(plan.breakLabel)}" maxlength="60"></label>
    <div class="form-row">
      <label class="grow">Horario bloque 2<input name="block2Time" value="${escape(plan.block2Time)}" maxlength="30" required></label>
      <label class="grow">Minutos bloque 2<input name="block2Minutes" type="number" min="5" max="480" step="5" value="${plan.block2Minutes}" required></label>
    </div>
    <label>Bloque 2<input name="block2" value="${escape(plan.block2)}" maxlength="100" required></label>
    <label>Enfoque y notas<textarea name="detail" rows="3" maxlength="600">${escape(plan.detail)}</textarea></label>`,
    form => {
      const emoji = String(form.get('emoji') || '').trim();
      const title = String(form.get('title') || '').trim();
      const category = String(form.get('category') || '');
      const block1Time = String(form.get('block1Time') || '').trim();
      const block1 = String(form.get('block1') || '').trim();
      const block1Minutes = Number(form.get('block1Minutes'));
      const breakLabel = String(form.get('breakLabel') || '').trim() || 'Descanso';
      const block2Time = String(form.get('block2Time') || '').trim();
      const block2 = String(form.get('block2') || '').trim();
      const block2Minutes = Number(form.get('block2Minutes'));
      const detail = String(form.get('detail') || '').trim();
      if (!emoji || !title || !block1 || !block2) throw new Error('Completa el tema y ambos bloques de estudio.');
      if (!Object.hasOwn(CATEGORIES, category)) throw new Error('Elige una categoría válida.');
      if (!Number.isInteger(block1Minutes) || block1Minutes < 5 || block1Minutes > 480 || !Number.isInteger(block2Minutes) || block2Minutes < 5 || block2Minutes > 480) {
        throw new Error('Los minutos deben estar entre 5 y 480.');
      }
      Object.assign(plan, {
        emoji,
        title,
        category,
        block1Time,
        block1,
        block1Minutes,
        breakLabel,
        block2Time,
        block2,
        block2Minutes,
        detail,
      });
      save();
      closeModal();
      rerenderPreservingScroll();
      toast(`Plan de ${plan.day.toLowerCase()} actualizado.`);
    },
    'Guardar día',
  );
}

function goalModal(id) {
  const g = id ? record().goals.find(item => item.id === id) : null;
  openModal(
    g ? 'Editar objetivo' : 'Una meta para este mes',
    `${MONTHS[ui.month]} ${ui.year} · Puedes avanzar a tu ritmo.`,
    `<label>¿Qué quieres conseguir?<input name="text" value="${escape(g?.text || '')}" placeholder="Ej. Terminar la lectura de un libro 📚" maxlength="180" required></label>`,
    form => {
      const text = String(form.get('text') || '').trim();
      if (!text) throw new Error('Escribe tu objetivo.');
      if (g) g.text = text;
      else record().goals.push({ id: uid(), text, done: false });
      save();
      closeModal();
      rerenderPreservingScroll();
      toast(g ? 'Objetivo actualizado.' : 'Objetivo añadido. Un paso a la vez.');
    },
    g ? 'Guardar objetivo' : 'Añadir objetivo',
  );
}

function stepsModal() {
  const goal = stepGoal();
  const presets = [...new Set([0.25, 0.5, 0.75, 1].map(f => Math.max(100, Math.round((goal * f) / 100) * 100)))];
  openModal(
    'Cada paso suma.',
    `Registra tu movimiento del ${ui.day} de ${MONTHS[ui.month].toLowerCase()} de ${ui.year}.`,
    `<div class="steps-modal-icon">${icon('steps')}</div>
    <label>Pasos reales del día<input name="steps" type="number" min="0" max="200000" step="1" value="${record().steps[ui.day] || 0}" inputmode="numeric" required></label>
    <div class="form-hint">Meta diaria: ${num(goal)} pasos. El hábito se completa automáticamente al llegar a la meta.</div>
    <div class="step-presets">${presets.map(n => `<button type="button" data-preset-steps="${n}">${num(n)}</button>`).join('')}</div>
    <label>Fecha<input name="date" type="date" value="${currentDate()}" required min="${monthKey(ui.year, ui.month)}-01" max="${dateKey(ui.year, ui.month, daysInMonth(ui.year, ui.month))}"></label>`,
    form => {
      const count = Number(form.get('steps'));
      const date = String(form.get('date') || '');
      if (!Number.isInteger(count) || count < 0 || count > 200000) {
        throw new Error('Escribe un número de pasos válido.');
      }
      if (date.slice(0, 7) !== monthKey(ui.year, ui.month)) {
        throw new Error('Elige una fecha del mes activo.');
      }
      const day = Number(date.slice(8));
      record().steps[day] = count;
      ui.day = day;
      save();
      closeModal();
      rerenderPreservingScroll();
      toast(count >= goal ? `¡${num(goal)} pasos! Meta diaria conseguida.` : 'Pasos guardados. Sigue a tu ritmo.');
    },
    'Guardar pasos',
  );
}

function sessionModal(id) {
  const s = id ? record().sessions.find(item => item.id === id) : null;
  const selectedWeekday = weekday(ui.year, ui.month, ui.day);
  const category =
    s?.category || ['exploracion', 'python', 'matematicas', 'python', 'ia', 'exploracion', 'exploracion'][selectedWeekday];

  openModal(
    s ? 'Editar sesión' : 'Hoy aprendiste algo.',
    'Los minutos reales importan. Y lo que te llevas, todavía más.',
    `<div class="form-row">
      <label class="grow">Fecha<input name="date" type="date" value="${s?.date || currentDate()}" min="${monthKey(ui.year, ui.month)}-01" max="${dateKey(ui.year, ui.month, daysInMonth(ui.year, ui.month))}" required></label>
      <label class="grow">Minutos reales<input name="minutes" type="number" min="1" max="1440" step="1" value="${s?.minutes || ''}" placeholder="90" required></label>
    </div>
    <label>Área de aprendizaje<select name="category">${Object.entries(CATEGORIES).map(([key, c]) => `<option value="${key}" ${key === category ? 'selected' : ''}>${c.name}</option>`).join('')}</select></label>
    <label>¿Qué aprendí hoy?<textarea name="learning" rows="4" maxlength="3000" placeholder="Ej. Resumí un capítulo clave y completé 3 ejercicios prácticos…">${escape(s?.learning || '')}</textarea></label>
    <p class="form-hint">El registro mide tu tiempo. Marca también el hábito de estudio si completaste tu bloque.</p>`,
    form => {
      const date = String(form.get('date') || '');
      const m = Number(form.get('minutes'));
      if (date.slice(0, 7) !== monthKey(ui.year, ui.month)) {
        throw new Error('Elige una fecha del mes activo.');
      }
      if (!Number.isInteger(m) || m < 1 || m > 1440) {
        throw new Error('Registra entre 1 y 1.440 minutos.');
      }
      const values = {
        date,
        minutes: m,
        category: String(form.get('category') || ''),
        learning: String(form.get('learning') || '').trim(),
      };
      if (s) Object.assign(s, values);
      else record().sessions.push({ id: uid(), ...values });
      save();
      closeModal();
      rerenderPreservingScroll();
      toast(s ? 'Sesión actualizada.' : `${minutes(m)} más cerca de tu siguiente versión.`);
    },
    s ? 'Guardar sesión' : 'Guardar aprendizaje',
  );
}

function confirmDelete(type, id) {
  const collection =
    type === 'habit'
      ? data.habits
      : type === 'goal'
        ? record().goals
        : type === 'routine'
          ? data.routine
          : record().sessions;
  const item = collection.find(x => x.id === id);
  if (!item) return;

  const titles = {
    habit: '¿Eliminar este hábito?',
    goal: '¿Eliminar este objetivo?',
    routine: '¿Eliminar este bloque de horario?',
    session: '¿Eliminar esta sesión?',
  };
  const descriptions = {
    habit: 'Se eliminarán el hábito y sus checks de todos los meses. Los registros numéricos de pasos se conservan.',
    goal: 'Se eliminará este objetivo del mes activo.',
    routine: 'Este bloque desaparecerá de tu rutina de lunes a viernes.',
    session: 'Se eliminarán los minutos y el aprendizaje de esta sesión.',
  };

  openModal(
    titles[type],
    descriptions[type],
    `<div class="delete-preview">${escape(item.name || item.text || item.title || CATEGORIES[item.category].name)}</div>`,
    () => {
      const index = collection.findIndex(x => x.id === id);
      if (index >= 0) collection.splice(index, 1);
      if (type === 'habit') {
        for (const month of Object.values(data.months)) delete month.checks[id];
      }
      save();
      closeModal();
      rerenderPreservingScroll();
      toast('Registro eliminado.');
    },
    'Eliminar',
  );
}

function exportData() {
  save();
  const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = `pulso-respaldo-${todayISO()}.json`;
  document.body.append(a);
  a.click();
  a.remove();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
  toast('Respaldo exportado. Tu progreso va contigo.');
}

function importData() {
  const input = document.createElement('input');
  input.type = 'file';
  input.accept = '.json,application/json';
  input.addEventListener('change', async () => {
    const file = input.files?.[0];
    if (!file) return;
    try {
      if (file.size > 10 * 1024 * 1024) throw new Error('El archivo es demasiado grande (máximo 10 MB).');
      const incoming = validateData(JSON.parse(await file.text()));
      const monthCount = Object.keys(incoming.months).length;
      openModal(
        'Restaurar tu progreso',
        'El respaldo reemplazará tus datos actuales. Puedes exportarlos antes de continuar.',
        `<div class="import-preview">${icon('shield')}<div><strong>${incoming.habits.length} ${plural(incoming.habits.length, 'hábito', 'hábitos')}</strong><span>${monthCount} ${plural(monthCount, 'mes de registros', 'meses de registros')}</span></div></div><button type="button" class="text-button" data-action="export">Exportar mis datos actuales ${icon('download')}</button>`,
        () => {
          data = incoming;
          ui.year = data.preferences.year;
          ui.month = data.preferences.month;
          ui.semester = Math.floor(ui.month / 6);
          ui.day = Math.min(ui.day, daysInMonth(ui.year, ui.month));
          ui.week = 0;
          applyThemeToDOM(data.preferences.theme);
          save();
          closeModal();
          render();
          toast('Tu progreso está de vuelta.');
        },
        'Restaurar respaldo',
      );
    } catch (e) {
      toast(e instanceof SyntaxError ? 'No se pudo leer el archivo JSON.' : e.message, true);
    }
  });
  input.click();
}

function changeMonth(month, year = ui.year) {
  flushPendingSave();
  ui.year = Math.max(2000, Math.min(2100, year));
  ui.month = month;
  ui.semester = Math.floor(month / 6);
  ui.day = Math.min(ui.day, daysInMonth(ui.year, ui.month));
  ui.week = 0;
  save();
  render();
}

function rerenderPreservingScroll(focusSelector) {
  const matrixScroll = $('.matrix-scroll')?.scrollLeft || 0;
  const weekScroll = $('.week-breakdown')?.scrollTop || 0;
  const windowY = window.scrollY;
  render();
  if ($('.matrix-scroll')) $('.matrix-scroll').scrollLeft = matrixScroll;
  if ($('.week-breakdown')) $('.week-breakdown').scrollTop = weekScroll;
  window.scrollTo({ top: windowY, behavior: 'instant' });
  if (focusSelector) $(focusSelector)?.focus({ preventScroll: true });
}

function setMobileMenu(open) {
  ui.mobileMenu = open;
  rerenderPreservingScroll();
  if (open) {
    requestAnimationFrame(() => $('.sidebar-close')?.focus());
  } else {
    requestAnimationFrame(() => $('.mobile-menu')?.focus());
  }
}

document.addEventListener('click', event => {
  if (event.target.closest('[data-close-modal]')) {
    closeModal();
    return;
  }
  if (event.target.classList.contains('modal-backdrop')) {
    closeModal();
    return;
  }
  const preset = event.target.closest('[data-preset-steps]');
  if (preset) {
    const input = $('.modal input[name="steps"]');
    if (input) input.value = preset.dataset.presetSteps;
    return;
  }
  const b = event.target.closest('[data-action]');
  if (!b) return;
  event.preventDefault();
  const id = b.dataset.id;

  switch (b.dataset.action) {
    case 'navigate':
      flushPendingSave();
      ui.view = b.dataset.view;
      ui.mobileMenu = false;
      render();
      window.scrollTo({ top: 0, behavior: 'instant' });
      break;
    case 'menu':
      setMobileMenu(!ui.mobileMenu);
      break;
    case 'close-menu':
      if (ui.mobileMenu) setMobileMenu(false);
      break;
    case 'theme':
      setTheme(b.dataset.theme);
      break;
    case 'edit-profile':
      ui.mobileMenu = false;
      syncDrawerState();
      profileModal();
      break;
    case 'month':
      changeMonth(Number(b.dataset.month));
      break;
    case 'toggle-semester':
      ui.semester = ui.semester === 0 ? 1 : 0;
      rerenderPreservingScroll('[data-action="toggle-semester"]');
      break;
    case 'year-prev':
      changeMonth(ui.month, ui.year - 1);
      break;
    case 'year-next':
      changeMonth(ui.month, ui.year + 1);
      break;
    case 'today': {
      flushPendingSave();
      const today = todayISO();
      ui.year = Number(today.slice(0, 4));
      ui.month = Number(today.slice(5, 7)) - 1;
      ui.semester = Math.floor(ui.month / 6);
      ui.day = Number(today.slice(8));
      ui.week = 0;
      ui.view = 'dashboard';
      save();
      render();
      break;
    }
    case 'select-day':
      ui.day = Number(b.dataset.day);
      rerenderPreservingScroll(`.day-heading[data-day="${ui.day}"]`);
      break;
    case 'study-day':
      ui.studyDay = Number(b.dataset.day);
      rerenderPreservingScroll(`[data-action="study-day"][data-day="${ui.studyDay}"]`);
      break;
    case 'add-habit':
      habitModal();
      break;
    case 'edit-habit':
      habitModal(id);
      break;
    case 'delete-habit':
      confirmDelete('habit', id);
      break;
    case 'add-routine':
      routineModal();
      break;
    case 'edit-routine':
      routineModal(id);
      break;
    case 'delete-routine':
      confirmDelete('routine', id);
      break;
    case 'edit-study-day':
      studyDayModal(ui.studyDay);
      break;
    case 'add-goal':
      goalModal();
      break;
    case 'edit-goal':
      goalModal(id);
      break;
    case 'delete-goal':
      confirmDelete('goal', id);
      break;
    case 'edit-steps':
      stepsModal();
      break;
    case 'add-session':
      sessionModal();
      break;
    case 'edit-session':
      sessionModal(id);
      break;
    case 'delete-session':
      confirmDelete('session', id);
      break;
    case 'export':
      exportData();
      break;
    case 'import':
      importData();
      break;
    case 'install-pwa':
      if (deferredInstallPrompt) {
        deferredInstallPrompt.prompt();
        deferredInstallPrompt.userChoice.finally(() => {
          deferredInstallPrompt = null;
          rerenderPreservingScroll();
        });
      }
      break;
  }
});

document.addEventListener('change', event => {
  const input = event.target;
  if (input.matches('.habit-check')) {
    const h = data.habits.find(item => item.id === input.dataset.habit);
    const day = Number(input.dataset.day);
    if (!h) return;
    const goal = stepGoal();
    toggleCheck(h, record(), ui.year, ui.month, day, goal);
    save();
    rerenderPreservingScroll(`.habit-check[data-habit="${CSS.escape(h.id)}"][data-day="${day}"]`);
    if (h.type === 'steps') {
      toast(
        isChecked(h, record(), day, goal)
          ? `${num(goal)} pasos registrados. ¡Meta conseguida!`
          : 'Pasos restablecidos a cero.',
      );
    }
  } else if (input.matches('.goal-check')) {
    const goal = record().goals.find(g => g.id === input.dataset.goal);
    if (!goal) return;
    goal.done = input.checked;
    save();
    rerenderPreservingScroll(`.goal-check[data-goal="${CSS.escape(goal.id)}"]`);
    if (goal.done) toast('Una meta conseguida. Disfruta este momento.');
  } else if (input.id === 'week-filter') {
    ui.week = Number(input.value);
    rerenderPreservingScroll('#week-filter');
  } else if (input.id === 'habit-filter') {
    ui.group = input.value;
    rerenderPreservingScroll('#habit-filter');
  }
});

document.addEventListener('input', event => {
  if (event.target.id === 'month-notes') {
    record().notes = event.target.value;
    const counter = $('#notes-count');
    if (counter) counter.textContent = `${num(event.target.value.length)} caracteres`;
    scheduleNotesSave();
  }
});

document.addEventListener('focusout', event => {
  if (event.target.id === 'month-notes') flushPendingSave();
});

document.addEventListener('keydown', event => {
  if (event.key === 'Escape') {
    if ($('#modal-root').children.length) closeModal();
    else if (ui.mobileMenu) setMobileMenu(false);
    return;
  }

  if (event.key === 'Tab') {
    const trapContainer = $('.modal') || (ui.mobileMenu && isMobileViewport() ? $('#primary-sidebar') : null);
    if (!trapContainer) return;
    const focusables = [...trapContainer.querySelectorAll('button, input, textarea, select, a[href]')].filter(
      el => !el.disabled && el.type !== 'hidden' && el.offsetParent !== null,
    );
    if (!focusables.length) return;
    const first = focusables[0];
    const last = focusables.at(-1);
    if (event.shiftKey && document.activeElement === first) {
      event.preventDefault();
      last.focus();
    } else if (!event.shiftKey && document.activeElement === last) {
      event.preventDefault();
      first.focus();
    }
  }
});

window.addEventListener('resize', () => {
  if (ui.mobileMenu && !isMobileViewport()) {
    ui.mobileMenu = false;
    rerenderPreservingScroll();
  } else {
    syncDrawerState();
  }
});

window.addEventListener('beforeunload', flushPendingSave);
document.addEventListener('visibilitychange', () => {
  if (document.visibilityState === 'hidden') flushPendingSave();
});

window.addEventListener('beforeinstallprompt', event => {
  event.preventDefault();
  deferredInstallPrompt = event;
  rerenderPreservingScroll();
});

window.addEventListener('appinstalled', () => {
  deferredInstallPrompt = null;
  toast('PULSO instalado en tu dispositivo.');
  rerenderPreservingScroll();
});

window.addEventListener('storage', event => {
  if (event.key !== STORAGE_KEY || !event.newValue) return;
  try {
    data = validateData(JSON.parse(event.newValue));
    ui.day = Math.min(ui.day, daysInMonth(ui.year, ui.month));
    applyThemeToDOM(data.preferences.theme);
    if ($('#modal-root').children.length) {
      pendingSyncRender = true;
      toast('Progreso actualizado en otra pestaña. Se aplicará al cerrar el diálogo.');
    } else {
      rerenderPreservingScroll();
      toast('Progreso actualizado desde otra pestaña.');
    }
  } catch {
    // Ignore malformed cross-tab data
  }
});

if ('serviceWorker' in navigator && location.protocol !== 'file:') {
  window.addEventListener('load', () => {
    navigator.serviceWorker.register('./sw.js').catch(() => {});
    navigator.storage?.persist?.().catch(() => {});
  });
}

applyThemeToDOM(activeTheme());
render();
if (storageError) {
  toast('No se pudo cargar el respaldo local. Puedes restaurar un archivo JSON.', true);
} else {
  save();
}
