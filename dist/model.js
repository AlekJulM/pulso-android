export const STORAGE_KEY = 'pulso.personal.v1';
export const THEME_KEY = 'pulso.theme';
export const THEMES = ['dark', 'light', 'rose'];
export const MONTHS = [
  'Enero', 'Febrero', 'Marzo', 'Abril', 'Mayo', 'Junio',
  'Julio', 'Agosto', 'Septiembre', 'Octubre', 'Noviembre', 'Diciembre',
];
export const WEEK_COLORS = ['var(--w1)', 'var(--w2)', 'var(--w3)', 'var(--w4)', 'var(--w5)'];
export const HABIT_GROUPS = ['Aprendizaje', 'Movimiento', 'Bienestar', 'Personal'];
export const ROUTINE_TYPES = ['Trabajo', 'Estudio', 'Movimiento', 'Lectura', 'Descanso', 'Personal'];

export const CATEGORIES = {
  python: { name: 'Habilidad principal', color: 'var(--cat-python)', priority: 'Alta' },
  ia: { name: 'Proyectos aplicados', color: 'var(--cat-ia)', priority: 'Alta' },
  ingles: { name: 'Idiomas', color: 'var(--cat-ingles)', priority: 'Alta' },
  matematicas: { name: 'Fundamentos y teoría', color: 'var(--cat-matematicas)', priority: 'Media' },
  exploracion: { name: 'Exploración creativa', color: 'var(--cat-exploracion)', priority: 'Largo plazo' },
};

export const DEFAULT_PROFILE = {
  workspaceName: 'Mi espacio personal',
  tagline: 'Un poco mejor, cada día',
  userName: 'Tu mejor versión',
  avatar: 'P',
  stepGoal: 10000,
};

export const STUDY_PLAN = [
  {
    day: 'Lunes',
    emoji: '🎯',
    title: 'Habilidad principal · práctica',
    category: 'python',
    block1Time: '19:30 – 21:00',
    block1: 'Teoría y práctica guiada',
    block1Minutes: 90,
    breakLabel: '15 min de descanso',
    block2Time: '21:15 – 22:30',
    block2: 'Ejercicios aplicados',
    block2Minutes: 75,
    detail:
      'Dedica el inicio de la semana a tu habilidad más importante: aprende un concepto y ponlo en práctica de inmediato.',
  },
  {
    day: 'Martes',
    emoji: '📐',
    title: 'Fundamentos y teoría',
    category: 'matematicas',
    block1Time: '19:30 – 21:00',
    block1: 'Conceptos base y apuntes',
    block1Minutes: 90,
    breakLabel: '15 min de descanso',
    block2Time: '21:15 – 22:30',
    block2: 'Resolución de problemas',
    block2Minutes: 75,
    detail:
      'Refuerza las bases que sostienen tu progreso a mediano plazo con ejercicios activos y notas propias.',
  },
  {
    day: 'Miércoles',
    emoji: '🚀',
    title: 'Proyecto aplicado',
    category: 'ia',
    block1Time: '19:30 – 21:00',
    block1: 'Construcción de proyecto',
    block1Minutes: 90,
    breakLabel: '15 min de descanso',
    block2Time: '21:15 – 22:30',
    block2: 'Revisión, mejoras y pruebas',
    block2Minutes: 75,
    detail:
      'Lleva lo aprendido a un resultado tangible. Construir, iterar y documentar también cuenta como estudiar.',
  },
  {
    day: 'Jueves',
    emoji: '🗣️',
    title: 'Idiomas y comunicación',
    category: 'ingles',
    block1Time: '19:30 – 21:00',
    block1: 'Comprensión auditiva y lectura',
    block1Minutes: 90,
    breakLabel: '15 min de descanso',
    block2Time: '21:15 – 22:30',
    block2: 'Vocabulario y práctica activa',
    block2Minutes: 75,
    detail:
      'Combina escucha activa, lectura y expresión en voz alta para mejorar fluidez sin saturarte.',
  },
  {
    day: 'Viernes',
    emoji: '🛠️',
    title: 'Exploración creativa',
    category: 'exploracion',
    block1Time: '19:30 – 21:00',
    block1: 'Tema libre o curiosidad',
    block1Minutes: 90,
    breakLabel: '15 min de descanso',
    block2Time: '21:15 – 22:30',
    block2: 'Síntesis y cierre semanal',
    block2Minutes: 75,
    detail:
      'Espacio flexible para explorar nuevas ideas, continuar un proyecto o repasar lo que más te interesó en la semana.',
  },
];

export const ROUTINE = [
  ['07:00', '07:30', 'Desayuno y lectura breve', '30 min', 'Lectura', '📖', 'Empieza la mañana con calma y sin pantallas'],
  ['07:30', '08:00', 'Preparar el día', '30 min', 'Personal', '☀️', 'Define tus 3 prioridades antes de comenzar'],
  ['08:00', '13:00', 'Jornada principal · mañana', '5 h', 'Trabajo', '💻', 'Bloque principal de trabajo o clases con pausas activas'],
  ['13:00', '14:00', 'Almuerzo y descanso', '1 h', 'Descanso', '🍽️', 'Desconexión real para recargar energía'],
  ['14:00', '18:00', 'Jornada principal · tarde', '4 h', 'Trabajo', '💻', 'Cierra tareas clave y aprovecha espacios breves para repaso'],
  ['18:00', '19:00', 'Actividad física', '1 h', 'Movimiento', '🏃', 'Caminar, correr, gimnasio o entrenar a tu ritmo'],
  ['19:00', '19:30', 'Cena y descanso', '30 min', 'Descanso', '🥗', 'Cena ligera antes de tu bloque de aprendizaje'],
  ['19:30', '21:00', 'Enfoque profundo · bloque 1', '1 h 30', 'Estudio', '🎯', 'Concentración sin notificaciones ni interrupciones'],
  ['21:00', '21:15', 'Pausa activa', '15 min', 'Descanso', '☕', 'Estira las piernas, hidrátate y descansa la vista'],
  ['21:15', '22:30', 'Enfoque profundo · bloque 2', '1 h 15', 'Estudio', '🧠', 'Práctica aplicada, ejercicios o proyecto personal'],
  ['22:30', '23:00', 'Lectura y cierre del día', '30 min', 'Lectura', '🌙', 'Desconexión digital y preparación para mañana'],
  ['23:00', '07:00', 'Descanso nocturno', '8 h', 'Descanso', '💤', 'Sueño reparador para sostener tu ritmo'],
];

export const uid = () =>
  globalThis.crypto?.randomUUID?.() || `id-${Date.now()}-${Math.random().toString(36).slice(2)}`;

export function todayISO(date = new Date()) {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}

export const monthKey = (year, month) => `${year}-${String(month + 1).padStart(2, '0')}`;
export const dateKey = (year, month, day) => `${monthKey(year, month)}-${String(day).padStart(2, '0')}`;
export const daysInMonth = (year, month) => new Date(year, month + 1, 0).getDate();
export const weekday = (year, month, day) => new Date(year, month, day).getDay();
export const pct = (done, total) => (total > 0 ? (done / total) * 100 : 0);

const numberFormatter = new Intl.NumberFormat('es-ES', { useGrouping: 'always' });
const percentFormatter = new Intl.NumberFormat('es-ES', { minimumFractionDigits: 1, maximumFractionDigits: 1 });
export const formatNumber = n => numberFormatter.format(n);
export const formatPercent = n => `${percentFormatter.format(n)}%`;
export const formatMinutes = n => `${Math.floor(n / 60)} h ${String(n % 60).padStart(2, '0')} min`;
export const formatShortDuration = n => {
  const h = Math.floor(n / 60);
  const m = n % 60;
  if (!h) return `${m} min`;
  if (!m) return `${h} h`;
  return `${h} h ${String(m).padStart(2, '0')}`;
};

export function computeDurationLabel(start, end) {
  const [sh, sm] = start.split(':').map(Number);
  const [eh, em] = end.split(':').map(Number);
  let diff = eh * 60 + em - (sh * 60 + sm);
  if (diff <= 0) diff += 24 * 60;
  return formatShortDuration(diff);
}

export function createDefaultRoutine() {
  return ROUTINE.map(([start, end, title, duration, type, emoji, note], idx) => ({
    id: `r-${idx + 1}`,
    start,
    end,
    title,
    duration,
    type,
    emoji,
    note,
  }));
}

export function createDefaultStudyPlan() {
  return STUDY_PLAN.map(item => ({ ...item }));
}

export function weeklyStudyGoalMinutes(studyPlan = STUDY_PLAN) {
  return (studyPlan || []).reduce(
    (sum, day) => sum + (Number(day.block1Minutes) || 0) + (Number(day.block2Minutes) || 0),
    0,
  );
}

const weekdays = [1, 2, 3, 4, 5];
const everyday = [0, 1, 2, 3, 4, 5, 6];

export function createInitialData() {
  const today = todayISO();
  return {
    version: 2,
    profile: { ...DEFAULT_PROFILE },
    habits: [
      { id: 'wake', name: 'Despertar a hora fija', emoji: '⏰', days: weekdays, group: 'Bienestar' },
      { id: 'kindle', name: 'Leer 20 minutos', emoji: '📖', days: everyday, group: 'Personal' },
      { id: 'english', name: 'Practicar idiomas · 30 min', emoji: '🗣️', days: weekdays, group: 'Aprendizaje' },
      { id: 'breaks', name: 'Pausas activas cada hora', emoji: '🧍', days: weekdays, group: 'Bienestar' },
      { id: 'run', name: 'Ejercicio · 30 minutos', emoji: '🏃', days: weekdays, group: 'Movimiento' },
      { id: 'steps', name: 'Caminar 10.000 pasos', emoji: '👟', days: everyday, group: 'Movimiento', type: 'steps' },
      { id: 'study1', name: 'Enfoque profundo · bloque 1', emoji: '🎯', days: weekdays, group: 'Aprendizaje' },
      { id: 'study2', name: 'Enfoque profundo · bloque 2', emoji: '🧠', days: weekdays, group: 'Aprendizaje' },
      { id: 'water', name: 'Hidratación diaria', emoji: '💧', days: everyday, group: 'Bienestar' },
      { id: 'macros', name: 'Alimentación consciente', emoji: '🥗', days: everyday, group: 'Bienestar' },
      { id: 'social', name: 'Estudio sin distracciones', emoji: '📵', days: weekdays, group: 'Personal' },
      { id: 'sleep', name: 'Dormir 7–8 horas', emoji: '🌙', days: everyday, group: 'Bienestar' },
      { id: 'gratitude', name: 'Diario o reflexión breve', emoji: '✨', days: everyday, group: 'Personal' },
    ].map(h => ({ ...h, days: [...h.days] })),
    routine: createDefaultRoutine(),
    studyPlan: createDefaultStudyPlan(),
    months: {},
    preferences: { year: Number(today.slice(0, 4)), month: Number(today.slice(5, 7)) - 1, theme: 'dark' },
  };
}

export function defaultMonth() {
  return {
    checks: {},
    steps: {},
    sessions: [],
    notes: '',
    goals: [
      { id: uid(), text: 'Terminar la lectura de un libro 📚', done: false },
      { id: uid(), text: 'Organizar mis finanzas y plan del mes', done: false },
      { id: uid(), text: 'Completar un proyecto personal clave ✨', done: false },
      { id: uid(), text: 'Sostener al menos 80 % de constancia semanal', done: false },
    ],
  };
}

export function getMonth(data, year, month) {
  const key = monthKey(year, month);
  if (!data.months[key]) data.months[key] = defaultMonth();
  return data.months[key];
}

export const isScheduled = (habit, year, month, day) => habit.days.includes(weekday(year, month, day));

export function isChecked(habit, record, day, stepGoal = DEFAULT_PROFILE.stepGoal) {
  return habit.type === 'steps'
    ? (record.steps[day] || 0) >= stepGoal
    : (record.checks[habit.id] || []).includes(day);
}

export function toggleCheck(habit, record, year, month, day, stepGoal = DEFAULT_PROFILE.stepGoal) {
  if (!isScheduled(habit, year, month, day)) return;
  if (habit.type === 'steps') {
    record.steps[day] = isChecked(habit, record, day, stepGoal) ? 0 : stepGoal;
  } else {
    const values = new Set(record.checks[habit.id] || []);
    if (values.has(day)) values.delete(day);
    else values.add(day);
    record.checks[habit.id] = [...values].sort((a, b) => a - b);
  }
}

export function monthStats(data, year, month, selectedWeek = 0) {
  const record = data.months[monthKey(year, month)] || { checks: {}, steps: {}, sessions: [] };
  const stepGoal = data.profile?.stepGoal || DEFAULT_PROFILE.stepGoal;
  const count = daysInMonth(year, month);
  const days = Array.from({ length: count }, (_, i) => i + 1).filter(
    day => !selectedWeek || Math.ceil(day / 7) === selectedWeek,
  );
  const habits = data.habits.map(habit => {
    const planned = days.filter(day => isScheduled(habit, year, month, day));
    const done = planned.filter(day => isChecked(habit, record, day, stepGoal)).length;
    return { ...habit, done, total: planned.length, percent: pct(done, planned.length) };
  });
  const daily = days.map(day => {
    const planned = data.habits.filter(h => isScheduled(h, year, month, day));
    const done = planned.filter(h => isChecked(h, record, day, stepGoal)).length;
    return { day, done, total: planned.length, percent: pct(done, planned.length) };
  });
  const done = habits.reduce((sum, h) => sum + h.done, 0);
  const total = habits.reduce((sum, h) => sum + h.total, 0);
  const sessions = (record.sessions || []).filter(
    s => !selectedWeek || Math.ceil(Number(s.date.slice(8)) / 7) === selectedWeek,
  );
  return {
    habits,
    daily,
    done,
    total,
    incomplete: total - done,
    percent: pct(done, total),
    minutes: sessions.reduce((sum, s) => sum + s.minutes, 0),
  };
}

export function streak(data, today = todayISO()) {
  const stepGoal = data.profile?.stepGoal || DEFAULT_PROFILE.stepGoal;
  const cursor = new Date(`${today}T12:00:00`);
  function hasActivity(date) {
    const y = date.getFullYear();
    const m = date.getMonth();
    const day = date.getDate();
    const record = data.months[monthKey(y, m)];
    return !!record && data.habits.some(h => isScheduled(h, y, m, day) && isChecked(h, record, day, stepGoal));
  }
  if (!hasActivity(cursor)) cursor.setDate(cursor.getDate() - 1);
  let result = 0;
  while (hasActivity(cursor) && result < 36500) {
    result++;
    cursor.setDate(cursor.getDate() - 1);
  }
  return result;
}

export function totalXP(data) {
  return Object.keys(data.months).reduce((sum, key) => {
    const [y, m] = key.split('-').map(Number);
    const stats = monthStats(data, y, m - 1);
    return sum + stats.done * 10 + Math.floor(stats.minutes / 15) * 5;
  }, 0);
}

export function validateData(value) {
  const check = (valid, message) => {
    if (!valid) throw new Error(message);
  };
  check(
    value &&
      (value.version === 1 || value.version === 2) &&
      Array.isArray(value.habits) &&
      value.habits.length <= 25,
    'Archivo de PULSO no válido.',
  );
  check(
    value.months && typeof value.months === 'object' && !Array.isArray(value.months),
    'Los registros no son válidos.',
  );

  const monthEntries = Object.entries(value.months);
  check(monthEntries.length <= 1200, 'Demasiados meses en el archivo de respaldo.');

  const ids = new Set();
  const validId = id =>
    typeof id === 'string' &&
    /^[a-zA-Z0-9_-]{1,100}$/.test(id) &&
    !['__proto__', 'constructor', 'prototype'].includes(id);
  const validTime = t => typeof t === 'string' && /^([01]\d|2[0-3]):[0-5]\d$/.test(t);

  let stepsHabits = 0;
  for (const h of value.habits) {
    check(
      h &&
        validId(h.id) &&
        !ids.has(h.id) &&
        typeof h.name === 'string' &&
        h.name.trim().length > 0 &&
        h.name.length <= 80 &&
        typeof h.emoji === 'string' &&
        h.emoji.trim().length > 0 &&
        h.emoji.length <= 20 &&
        HABIT_GROUPS.includes(h.group),
      'Hay un hábito no válido.',
    );
    check(
      Array.isArray(h.days) &&
        h.days.length > 0 &&
        h.days.every(d => Number.isInteger(d) && d >= 0 && d <= 6) &&
        new Set(h.days).size === h.days.length,
      'La frecuencia no es válida.',
    );
    check(!h.type || h.type === 'steps', 'Tipo de hábito no válido.');
    if (h.type === 'steps') stepsHabits++;
    check(stepsHabits <= 1, 'Solo puede existir un hábito vinculado a pasos.');
    ids.add(h.id);
  }

  for (const [key, record] of monthEntries) {
    check(
      /^\d{4}-(0[1-9]|1[0-2])$/.test(key) && record && typeof record === 'object' && !Array.isArray(record),
      'El mes no es válido.',
    );
    const [y, m] = key.split('-').map(Number);
    check(y >= 2000 && y <= 2100, 'El año del registro está fuera del rango permitido (2000–2100).');
    const maxDay = daysInMonth(y, m - 1);
    check(
      record.checks &&
        typeof record.checks === 'object' &&
        !Array.isArray(record.checks) &&
        record.steps &&
        typeof record.steps === 'object' &&
        !Array.isArray(record.steps) &&
        Array.isArray(record.sessions) &&
        record.sessions.length <= 2000 &&
        Array.isArray(record.goals) &&
        record.goals.length <= 200 &&
        typeof record.notes === 'string' &&
        record.notes.length <= 30000,
      'Registro mensual incompleto.',
    );
    for (const [habitId, days] of Object.entries(record.checks)) {
      check(
        validId(habitId) &&
          ids.has(habitId) &&
          Array.isArray(days) &&
          days.every(d => Number.isInteger(d) && d >= 1 && d <= maxDay) &&
          new Set(days).size === days.length,
        'Casillas no válidas.',
      );
    }
    for (const [day, n] of Object.entries(record.steps)) {
      check(
        /^[1-9]\d?$/.test(day) &&
          Number(day) >= 1 &&
          Number(day) <= maxDay &&
          Number.isInteger(n) &&
          n >= 0 &&
          n <= 200000,
        'Pasos no válidos.',
      );
    }
    const sessionIds = new Set();
    for (const s of record.sessions) {
      check(
        s &&
          validId(s.id) &&
          !sessionIds.has(s.id) &&
          typeof s.date === 'string' &&
          s.date.slice(0, 7) === key &&
          /^\d{4}-\d{2}-\d{2}$/.test(s.date) &&
          Number(s.date.slice(8)) >= 1 &&
          Number(s.date.slice(8)) <= maxDay &&
          Object.hasOwn(CATEGORIES, s.category) &&
          Number.isInteger(s.minutes) &&
          s.minutes > 0 &&
          s.minutes <= 1440 &&
          typeof s.learning === 'string' &&
          s.learning.length <= 3000,
        'Sesión de estudio no válida.',
      );
      sessionIds.add(s.id);
    }
    const goalIds = new Set();
    for (const g of record.goals) {
      check(
        g &&
          validId(g.id) &&
          !goalIds.has(g.id) &&
          typeof g.text === 'string' &&
          g.text.trim().length > 0 &&
          g.text.length <= 180 &&
          typeof g.done === 'boolean',
        'Objetivo no válido.',
      );
      goalIds.add(g.id);
    }
  }

  const p = value.preferences;
  check(
    p &&
      Number.isInteger(p.year) &&
      p.year >= 2000 &&
      p.year <= 2100 &&
      Number.isInteger(p.month) &&
      p.month >= 0 &&
      p.month <= 11,
    'Preferencias no válidas.',
  );
  if (p.theme !== undefined) {
    check(THEMES.includes(p.theme), 'Tema visual no válido.');
  }

  // Validate optional v2 sections if present; migrate v1 transparently to v2
  let profile = { ...DEFAULT_PROFILE };
  if (value.profile !== undefined) {
    const pr = value.profile;
    check(
      pr &&
        typeof pr === 'object' &&
        !Array.isArray(pr) &&
        typeof pr.workspaceName === 'string' &&
        pr.workspaceName.trim().length > 0 &&
        pr.workspaceName.length <= 60 &&
        typeof pr.tagline === 'string' &&
        pr.tagline.length <= 100 &&
        typeof pr.userName === 'string' &&
        pr.userName.trim().length > 0 &&
        pr.userName.length <= 60 &&
        typeof pr.avatar === 'string' &&
        pr.avatar.trim().length > 0 &&
        pr.avatar.length <= 8 &&
        Number.isInteger(pr.stepGoal) &&
        pr.stepGoal >= 500 &&
        pr.stepGoal <= 200000,
      'Perfil no válido.',
    );
    profile = {
      workspaceName: pr.workspaceName,
      tagline: pr.tagline,
      userName: pr.userName,
      avatar: pr.avatar,
      stepGoal: pr.stepGoal,
    };
  }

  let routine = createDefaultRoutine();
  if (value.routine !== undefined) {
    check(Array.isArray(value.routine) && value.routine.length <= 40, 'Horario no válido.');
    const routineIds = new Set();
    for (const r of value.routine) {
      check(
        r &&
          validId(r.id) &&
          !routineIds.has(r.id) &&
          validTime(r.start) &&
          validTime(r.end) &&
          typeof r.title === 'string' &&
          r.title.trim().length > 0 &&
          r.title.length <= 80 &&
          typeof r.duration === 'string' &&
          r.duration.trim().length > 0 &&
          r.duration.length <= 30 &&
          ROUTINE_TYPES.includes(r.type) &&
          typeof r.emoji === 'string' &&
          r.emoji.trim().length > 0 &&
          r.emoji.length <= 20 &&
          typeof r.note === 'string' &&
          r.note.length <= 200,
        'Bloque de horario no válido.',
      );
      routineIds.add(r.id);
    }
    routine = value.routine;
  }

  let studyPlan = createDefaultStudyPlan();
  if (value.studyPlan !== undefined) {
    check(Array.isArray(value.studyPlan) && value.studyPlan.length === 5, 'Plan de estudio no válido.');
    for (const sp of value.studyPlan) {
      check(
        sp &&
          typeof sp.day === 'string' &&
          sp.day.trim().length > 0 &&
          sp.day.length <= 20 &&
          typeof sp.emoji === 'string' &&
          sp.emoji.trim().length > 0 &&
          sp.emoji.length <= 20 &&
          typeof sp.title === 'string' &&
          sp.title.trim().length > 0 &&
          sp.title.length <= 80 &&
          Object.hasOwn(CATEGORIES, sp.category) &&
          typeof sp.block1Time === 'string' &&
          sp.block1Time.length <= 30 &&
          typeof sp.block1 === 'string' &&
          sp.block1.trim().length > 0 &&
          sp.block1.length <= 100 &&
          Number.isInteger(sp.block1Minutes) &&
          sp.block1Minutes >= 5 &&
          sp.block1Minutes <= 480 &&
          typeof sp.breakLabel === 'string' &&
          sp.breakLabel.length <= 60 &&
          typeof sp.block2Time === 'string' &&
          sp.block2Time.length <= 30 &&
          typeof sp.block2 === 'string' &&
          sp.block2.trim().length > 0 &&
          sp.block2.length <= 100 &&
          Number.isInteger(sp.block2Minutes) &&
          sp.block2Minutes >= 5 &&
          sp.block2Minutes <= 480 &&
          typeof sp.detail === 'string' &&
          sp.detail.length <= 600,
        'Día del plan de estudio no válido.',
      );
    }
    studyPlan = value.studyPlan;
  }

  if (value.version === 1) {
    for (const h of value.habits) {
      if (h.id === 'english' && h.emoji === '🇬🇧') h.emoji = '🗣️';
    }
  }

  return {
    version: 2,
    profile,
    habits: value.habits,
    routine,
    studyPlan,
    months: value.months,
    preferences: { year: p.year, month: p.month, theme: p.theme || 'dark' },
  };
}
